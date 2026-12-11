package com.rickyboy.appsweep

import android.app.Activity
import android.content.Context
import android.os.Build
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/**
 * App Closer Pro: a one-off Google Play purchase.
 *
 * Free: one Close All every [FREE_EVERY_DAYS] days (Ricky, 10 Dec; reinstalling only gains that one),
 * and [FREE_CACHE_CLEANS] Clear Cache cleans in total. In between, apps are closed one at a time.
 * Pro: unlimited Close All and Clear Cache, plus the extras still to come.
 */
object Unlock {
    /** One free Close All every this many days. Change this one number to change the gap. */
    const val FREE_EVERY_DAYS = 3
    /** TV (Ricky, 11 Dec): this many free Close All runs in total, then it's Pro only. */
    const val TV_FREE_CLEANS = 3
    private const val DAY_MS = 24L * 60 * 60 * 1000
    const val FREE_CACHE_CLEANS = 5
    /** The in-app product ID. Create a one-time product with exactly this ID in Play Console. */
    const val PRODUCT_ID = "app_closer_pro"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("unlock", Context.MODE_PRIVATE)

    // ---------- Free cleans + lifetime totals ----------

    /** Test builds (GitHub) start unlocked; tap the title 7 times to lock them and try the paywall. */
    fun isUnlocked(ctx: Context): Boolean =
        prefs(ctx).getBoolean("bought", false) || prefs(ctx).getBoolean("owner", BuildConfig.TEST_BUILD)

    /** When the last free Close All started (0 = never). */
    private fun lastFreeClean(ctx: Context): Long = prefs(ctx).getLong("last_free_clean", 0L)

    /** When the next free Close All is ready (0 = ready now). */
    fun nextFreeCleanAt(ctx: Context): Long {
        val last = lastFreeClean(ctx)
        if (last == 0L) return 0L
        val next = last + FREE_EVERY_DAYS * DAY_MS
        return if (System.currentTimeMillis() >= next) 0L else next
    }

    fun freeCleanReady(ctx: Context): Boolean = nextFreeCleanAt(ctx) == 0L
    fun canClean(ctx: Context): Boolean = isUnlocked(ctx) ||
        (if (tvPlan(ctx)) tvFreeCleansLeft(ctx) > 0 else freeCleanReady(ctx))

    /** TVs get [TV_FREE_CLEANS] free Close All runs in total instead of one every few days. */
    fun tvPlan(ctx: Context): Boolean =
        ctx.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    fun tvFreeCleansLeft(ctx: Context): Int =
        (TV_FREE_CLEANS - prefs(ctx).getInt("tv_cleans_used", 0)).coerceAtLeast(0)

    fun cacheCleansUsed(ctx: Context): Int = prefs(ctx).getInt("cache_cleans_used", 0)
    fun freeCacheCleansLeft(ctx: Context): Int = (FREE_CACHE_CLEANS - cacheCleansUsed(ctx)).coerceAtLeast(0)
    fun canClearCache(ctx: Context): Boolean = isUnlocked(ctx) || freeCacheCleansLeft(ctx) > 0

    /** Call when a Clear Cache (every launched app) starts. */
    fun useCacheClean(ctx: Context) {
        if (isUnlocked(ctx)) return
        prefs(ctx).edit().putInt("cache_cleans_used", cacheCleansUsed(ctx) + 1).apply()
    }

    /** Call when a Close All clean starts. */
    fun useClean(ctx: Context) {
        if (isUnlocked(ctx)) return
        if (tvPlan(ctx)) prefs(ctx).edit().putInt("tv_cleans_used", prefs(ctx).getInt("tv_cleans_used", 0) + 1).apply()
        else prefs(ctx).edit().putLong("last_free_clean", System.currentTimeMillis()).apply()
    }

    fun addTotals(ctx: Context, appsClosed: Int, cacheBytes: Long) {
        val p = prefs(ctx)
        p.edit()
            .putInt("total_closed", p.getInt("total_closed", 0) + appsClosed.coerceAtLeast(0))
            .putLong("total_cache", p.getLong("total_cache", 0) + cacheBytes.coerceAtLeast(0))
            .apply()
    }

    fun totalClosed(ctx: Context): Int = prefs(ctx).getInt("total_closed", 0)
    fun totalCache(ctx: Context): Long = prefs(ctx).getLong("total_cache", 0)

    // ---------- Owner unlock (copies not installed from the Play Store only) ----------

    fun installedFromPlay(ctx: Context): Boolean = try {
        val installer = if (Build.VERSION.SDK_INT >= 30) {
            ctx.packageManager.getInstallSourceInfo(ctx.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            ctx.packageManager.getInstallerPackageName(ctx.packageName)
        }
        installer == "com.android.vending"
    } catch (_: Exception) {
        false
    }

    /** Returns the new state, or null if not allowed (Play Store copies). */
    fun toggleOwnerUnlock(ctx: Context): Boolean? {
        if (installedFromPlay(ctx)) return null
        val now = !prefs(ctx).getBoolean("owner", BuildConfig.TEST_BUILD)
        prefs(ctx).edit().putBoolean("owner", now).apply()
        return now
    }

    // ---------- Google Play Billing ----------

    private var client: BillingClient? = null
    private var details: ProductDetails? = null
    /** Called on the main thread when the purchase goes through (or a past purchase is found). */
    var onUnlocked: (() -> Unit)? = null

    /**
     * The offer to sell: the cheapest one Play gives us. If Ricky sets a launch discount on the
     * product in Play Console, that's the discounted offer (Billing 8: several offers per product).
     */
    private fun bestOffer(): ProductDetails.OneTimePurchaseOfferDetails? =
        details?.oneTimePurchaseOfferDetailsList?.minByOrNull { it.priceAmountMicros }
            ?: details?.oneTimePurchaseOfferDetails

    /** The price as Play shows it, e.g. "£2.99", once known. */
    fun price(): String? = bestOffer()?.formattedPrice

    /** The normal price while a launch discount is on (e.g. "£3.99"), otherwise null. */
    fun fullPrice(): String? {
        val o = bestOffer() ?: return null
        val full = o.fullPriceMicros ?: return null
        if (full <= o.priceAmountMicros) return null
        return try {
            java.text.NumberFormat.getCurrencyInstance().apply {
                currency = java.util.Currency.getInstance(o.priceCurrencyCode)
            }.format(full / 1_000_000.0)
        } catch (_: Exception) { null }
    }

    private fun handle(ctx: Context, purchases: List<Purchase>?) {
        val mine = purchases.orEmpty().filter {
            PRODUCT_ID in it.products && it.purchaseState == Purchase.PurchaseState.PURCHASED
        }
        if (mine.isEmpty()) return
        val was = isUnlocked(ctx)
        prefs(ctx).edit().putBoolean("bought", true).apply()
        mine.filter { !it.isAcknowledged }.forEach { p ->
            // Unacknowledged purchases are refunded by Google after 3 days
            client?.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()
            ) { }
        }
        if (!was) android.os.Handler(android.os.Looper.getMainLooper()).post { onUnlocked?.invoke() }
    }

    /** Connects to Play, restores any past purchase and fetches the price. Safe to call often. */
    fun connect(ctx: Context, then: (() -> Unit)? = null) {
        val app = ctx.applicationContext
        val c = client ?: BillingClient.newBuilder(app)
            .setListener { result, purchases ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) handle(app, purchases)
            }
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .build()
            .also { client = it }
        if (c.isReady) {
            refresh(app, then)
            return
        }
        try {
            c.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) refresh(app, then)
                    else then?.let { android.os.Handler(android.os.Looper.getMainLooper()).post(it) }
                }

                override fun onBillingServiceDisconnected() {}
            })
        } catch (_: Exception) {
            then?.invoke()
        }
    }

    private fun refresh(ctx: Context, then: (() -> Unit)?) {
        val c = client ?: return
        c.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) handle(ctx, purchases)
        }
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PRODUCT_ID)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        c.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build()
        ) { _, result ->
            details = result.productDetailsList.firstOrNull()
            then?.let { android.os.Handler(android.os.Looper.getMainLooper()).post(it) }
        }
    }

    /** Opens Google Play's purchase sheet. Returns an error message if it can't. */
    fun buy(activity: Activity): String? {
        val c = client
        val d = details
        if (c == null || !c.isReady || d == null) {
            return if (installedFromPlay(activity)) activity.getString(R.string.play_not_responding)
            else activity.getString(R.string.buy_needs_play)
        }
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d)
                    .apply { bestOffer()?.offerToken?.let { setOfferToken(it) } }   // the launch price, if any
                    .build())
            )
            .build()
        val r = c.launchBillingFlow(activity, params)
        return if (r.responseCode == BillingClient.BillingResponseCode.OK ||
            r.responseCode == BillingClient.BillingResponseCode.USER_CANCELED
        ) null else activity.getString(R.string.couldnt_open_play, r.debugMessage.ifBlank { "code ${r.responseCode}" })
    }
}
