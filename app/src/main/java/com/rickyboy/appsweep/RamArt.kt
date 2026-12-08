package com.rickyboy.appsweep

/** Measurements of the artwork (pixels of each picture). Made from Ricky's iron ram pictures. */
object RamArt {
    // RAM ram (left dial, iron ram 1): 600 x 527. ram_tmap marks its horn: red = 1 + 253 x position
    // along the horn (0 by the headband, 1 at the bottom by the small tusk).
    const val RAM_W = 600
    const val RAM_H = 527
    const val SCALE_START = 0f
    const val SCALE_END = 1f

    /** Where the "51% USED" and "49% FREE" badges sit on the horn (left, top, right, bottom). */
    val USED_BADGE = floatArrayOf(52f, 64f, 152f, 150f)
    val FREE_BADGE = floatArrayOf(29f, 270f, 131f, 364f)

    /** Both top dials share this canvas so the two heads come out the same size. */
    const val DIAL_W = 600
    const val DIAL_H = 720
    // Where the RAM ram sits inside its dial (bottom, facing the other ram)
    const val RAM_OX = 15f
    const val RAM_OY = 219f
    const val RAM_SCALE = 0.95f

    // Closing ram (right dial, iron ram 3, laid out on the 600 x 720 canvas)
    const val CLEAN_W = 600
    const val CLEAN_H = 720
    const val CLEAN_BURST_X = 240f   // where the apps burst out of its head
    const val CLEAN_BURST_Y = 253f

    // Phones: one combined ram. The apps burst (clean_burst) comes out of the top of iron ram 1's
    // head: its burst point lands here on the dial canvas, scaled down to fit.
    const val BURST_ON_RAM_X = RAM_OX + 415f * RAM_SCALE
    const val BURST_ON_RAM_Y = RAM_OY + 75f * RAM_SCALE
    const val BURST_ON_RAM_SCALE = 0.72f
}
