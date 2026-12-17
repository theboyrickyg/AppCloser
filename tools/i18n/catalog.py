# App Closer's words in 6 languages (Indonesian lives in catalog_id.py). Edit here, then run:  python3 tools/i18n/make_strings.py
# Each entry: key, English, Spanish, German, French, Portuguese (Brazil). Indonesian: catalog_id.py (same keys).
# %1$s / %1$d are filled in by the app. [x] [pin] [cache] [lock] etc. are the app's little icons.
# "##" starts a blue heading in the guide. {Pro} is drawn in gold. Keep these markers in every language.
NB = "\u00A0"
S = {}
P = {}   # plurals: key -> {lang: (one, other)}
def T(k, en, es, de, fr, pt): S[k] = dict(en=en, es=es, de=de, fr=fr, pt=pt)
def PL(k, en, es, de, fr, pt): P[k] = dict(en=en, es=es, de=de, fr=fr, pt=pt)

# ---------- names that appear in Settings and the app ----------
T("app_name", "App Closer", "App Closer", "App Closer", "App Closer", "App Closer")
T("quick_sweep", "Quick Close", "Cierre rápido", "Schnell schließen", "Fermeture rapide", "Fechar rápido")
T("quick_sweep_long",
  "Close your launched apps",
  "Cerrar tus apps abiertas",
  "Deine gestarteten Apps schließen",
  "Fermer vos applis lancées",
  "Fechar seus apps abertos")
T("sweep_button",
  "APP CLOSER",
  "APP CLOSER",
  "APP CLOSER",
  "APP CLOSER",
  "APP CLOSER")
T("accessibility_summary",
  "Closes your launched apps for you when you press the App Closer button",
  "Cierra tus apps abiertas por ti cuando pulsas el botón App Closer",
  "Schließt deine gestarteten Apps für dich, wenn du auf die App Closer-Taste tippst",
  "Ferme vos applis lancées pour vous quand vous appuyez sur le bouton App Closer",
  "Fecha seus apps abertos para você quando você toca no botão App Closer")
T("accessibility_description",
  "Android doesn't let apps close other apps directly. With this switch on, App Closer opens each app's Settings page and presses Force stop (or Clear cache, if you ask) for you, exactly as you would yourself. It only looks at the screen while it's closing apps, and doesn't read, collect or send anything else.",
  "Android no permite que una app cierre otras directamente. Con este interruptor activado, App Closer abre la página de Ajustes de cada app y pulsa Forzar detención (o Borrar caché, si lo pides) por ti, igual que lo harías tú. Solo mira la pantalla mientras cierra apps y no lee, recopila ni envía nada más.",
  "Android erlaubt Apps nicht, andere Apps direkt zu schließen. Ist dieser Schalter an, öffnet App Closer die Einstellungsseite jeder App und tippt für dich auf Stoppen erzwingen (oder auf Wunsch Cache leeren), genau wie du es selbst tun würdest. Es schaut nur auf den Bildschirm, während es Apps schließt, und liest, sammelt oder sendet sonst nichts.",
  "Android ne permet pas à une appli d'en fermer d'autres directement. Quand cet interrupteur est activé, App Closer ouvre la page Paramètres de chaque appli et appuie sur Forcer l'arrêt (ou Vider le cache, si vous le demandez) à votre place, exactement comme vous le feriez. Il ne regarde l'écran que pendant la fermeture des applis, et ne lit, ne collecte ni n'envoie rien d'autre.",
  "O Android não deixa um app fechar outros diretamente. Com esta chave ativada, o App Closer abre a página de Configurações de cada app e toca em Forçar parada (ou Limpar cache, se você pedir) por você, exatamente como você faria. Ele só olha a tela enquanto fecha apps e não lê, coleta nem envia mais nada.")

# ---------- main screen ----------
T("close_all_clean",
  "APP CLOSER",
  "APP CLOSER",
  "APP CLOSER",
  "APP CLOSER",
  "APP CLOSER")
T("clear_cache_caps", "CLEAR CACHE", "BORRAR CACHÉ", "CACHE LEEREN", "VIDER LE CACHE", "LIMPAR CACHE")
T("previous_clean_results", "PREVIOUS CLEAN RESULTS", "RESULTADOS ANTERIORES", "FRÜHERE ERGEBNISSE", "RÉSULTATS PRÉCÉDENTS", "RESULTADOS ANTERIORES")
T("make_closing_automatic", "Make closing automatic", "Cerrar automáticamente", "Schließen automatisieren", "Fermer automatiquement", "Fechar automaticamente")
T("my_apps", "My Apps", "Mis Apps", "Meine Apps", "Mes Applis", "Meus Apps")
T("built_in_apps", "Built-In Apps", "Apps del Sistema", "System-Apps", "Applis Intégrées", "Apps do Sistema")
T("built_in_short", "Built-In", "Sistema", "System", "Intégrées", "Sistema")
T("built_in_apps_desc", "Built-in apps, like Chrome and YouTube", "Apps del sistema, como Chrome y YouTube", "System-Apps wie Chrome und YouTube", "Applis intégrées, comme Chrome et YouTube", "Apps do sistema, como Chrome e YouTube")
T("launched_apps", "Launched Apps", "Apps Abiertas", "Gestartete Apps", "Applis Lancées", "Apps Abertos")
T("launched_apps_dash", "Launched apps: –", "Apps abiertas: –", "Gestartete Apps: –", "Applis lancées\u00A0: –", "Apps abertos: –")
T("never_close_caps", "NEVER CLOSE", "NO CERRAR", "NIE SCHLIESSEN", "NE JAMAIS FERMER", "NUNCA FECHAR")
T("pinned_apps", "Pinned Apps", "Apps Fijadas", "Angepinnte Apps", "Applis Épinglées", "Apps Fixados")
T("pinned_apps_empty", "No apps are pinned yet. Tap the pin [pin] next to an app in the list to keep it open: App Closer will never close it.", "Aún no hay apps fijadas. Toca la chincheta [pin] junto a una app de la lista para dejarla abierta: App Closer nunca la cerrará.", "Noch keine Apps angepinnt. Tippe in der Liste auf die Nadel [pin] neben einer App, damit sie offen bleibt: App Closer schließt sie dann nie.", "Aucune appli épinglée pour l'instant. Appuyez sur l'épingle [pin] à côté d'une appli de la liste pour la garder ouverte\u00A0: App Closer ne la fermera jamais.", "Nenhum app fixado ainda. Toque no alfinete [pin] ao lado de um app da lista para mantê-lo aberto: o App Closer nunca vai fechá-lo.")
T("pinned_apps_skips", "App Closer never closes these apps. Tap a yellow pin to unpin an app.", "App Closer nunca cierra estas apps. Toca una chincheta amarilla para quitarla.", "App Closer schließt diese Apps nie. Tippe auf eine gelbe Nadel, um eine App zu lösen.", "App Closer ne ferme jamais ces applis. Appuyez sur une épingle jaune pour désépingler une appli.", "O App Closer nunca fecha estes apps. Toque em um alfinete amarelo para desafixar um app.")
T("unpin_desc", "Unpin %1$s", "Quitar %1$s de fijadas", "%1$s lösen", "Désépingler %1$s", "Desafixar %1$s")
T("unpin_sure", "Unpin %1$s? App Closer will be able to close it again.", "¿Quitar %1$s de fijadas? App Closer podrá volver a cerrarla.", "%1$s lösen? App Closer darf sie dann wieder schließen.", "Désépingler %1$s\u00A0? App Closer pourra à nouveau la fermer.", "Desafixar %1$s? O App Closer vai poder fechá-lo de novo.")
T("are_you_sure", "Are you sure?", "¿Seguro?", "Bist du sicher?", "Vous êtes sûr\u00A0?", "Tem certeza?")
T("btn_yes", "Yes", "Sí", "Ja", "Oui", "Sim")
T("btn_no", "No", "No", "Nein", "Non", "Não")
T("search_apps_hint", "Search apps (commas for more than one)", "Buscar apps (comas para varias)", "Apps suchen (Kommas für mehrere)", "Chercher (virgules pour plusieurs)", "Buscar apps (vírgulas para vários)")
T("search_clear", "Clear search", "Borrar búsqueda", "Suche löschen", "Effacer la recherche", "Limpar busca")
T("search_no_match", "No launched apps match your search.", "Ninguna app abierta coincide con tu búsqueda.", "Keine gestartete App passt zu deiner Suche.", "Aucune appli lancée ne correspond à votre recherche.", "Nenhum app aberto corresponde à sua busca.")
T("autostart_link", "Annoyed by auto-starting apps?", "¿Apps que se abren solas?", "Apps, die sich selbst starten?", "Des applis qui se relancent seules\u00A0?", "Apps que abrem sozinhos?")
T("initial_setup", "Initial Setup", "Configuración inicial", "Ersteinrichtung", "Configuration initiale", "Configuração inicial")
T("help_button", "? Help", "? Ayuda", "? Hilfe", "? Aide", "? Ajuda")
T("help", "Help", "Ayuda", "Hilfe", "Aide", "Ajuda")
T("user_guide", "User guide", "Guía de uso", "Anleitung", "Guide d'utilisation", "Guia de uso")
T("language", "Language", "Idioma", "Sprache", "Langue", "Idioma")
T("close_app_closer_desc", "Close App Closer", "Cerrar App Closer", "App Closer schließen", "Fermer App Closer", "Fechar o App Closer")
T("ram_usage", "RAM USAGE", "USO DE RAM", "RAM-NUTZUNG", "UTILISATION RAM", "USO DE RAM")
T("autostart_fix", "Fix it", "Arreglarlo", "Beheben", "Corriger", "Resolver")
T("gb_available", "%1$s AVAILABLE", "%1$s LIBRES", "%1$s FREI", "%1$s DISPONIBLES", "%1$s LIVRES")
T("used_badge", "USED", "USADO", "BELEGT", "UTILISÉ", "USADO")
T("free_badge", "FREE", "LIBRE", "FREI", "LIBRE", "LIVRE")
T("one_switch_on", "Built-In Apps or My Apps must stay on, so you can see your launched apps", "Apps del Sistema o Mis Apps debe quedar activado para ver tus apps abiertas", "System-Apps oder Meine Apps muss an bleiben, damit du deine gestarteten Apps siehst", "Applis Intégrées ou Mes Applis doit rester activé pour voir vos applis lancées", "Apps do Sistema ou Meus Apps precisa ficar ligado para você ver seus apps abertos")
T("empty_switches_off", "Both switches are off. Switch on My apps or Built-in apps to see launched apps.",
  "Los dos interruptores están apagados. Activa Mis apps o Apps del sistema para ver las apps abiertas.",
  "Beide Schalter sind aus. Schalte Meine Apps oder System-Apps ein, um gestartete Apps zu sehen.",
  "Les deux interrupteurs sont désactivés. Activez Mes applis ou Applis intégrées pour voir les applis lancées.",
  "As duas chaves estão desligadas. Ative Meus apps ou Apps do sistema para ver os apps abertos.")
T("empty_none", "No launched apps right now. All clean!", "No hay apps abiertas ahora mismo. ¡Todo limpio!", "Gerade keine gestarteten Apps. Alles sauber!", "Aucune appli lancée pour l'instant. Tout est propre\u00A0!", "Nenhum app aberto agora. Tudo limpo!")
T("empty_all_protected", "Every app here is on your Never close list.", "Todas estas apps están en tu lista No cerrar.", "Alle Apps hier stehen auf deiner Nie-schließen-Liste.", "Toutes ces applis sont dans votre liste Ne jamais fermer.", "Todos estes apps estão na sua lista Nunca fechar.")

# ---------- exit ----------
T("exit_title", "Close App Closer?", "¿Cerrar App Closer?", "App Closer schließen?", "Fermer App Closer\u00A0?", "Fechar o App Closer?")
T("exit_msg", "Are you sure you want to close App Closer?", "¿Seguro que quieres cerrar App Closer?", "Möchtest du App Closer wirklich schließen?", "Voulez-vous vraiment fermer App Closer\u00A0?", "Tem certeza de que quer fechar o App Closer?")

# ---------- common buttons ----------
T("btn_close", "Close", "Cerrar", "Schließen", "Fermer", "Fechar")
T("btn_cancel", "Cancel", "Cancelar", "Abbrechen", "Annuler", "Cancelar")
T("btn_ok", "OK", "Aceptar", "OK", "OK", "OK")
T("btn_done", "Done", "Listo", "Fertig", "Terminé", "Pronto")
T("btn_not_now", "Not now", "Ahora no", "Nicht jetzt", "Plus tard", "Agora não")
T("btn_got_it", "Got it", "Entendido", "Verstanden", "Compris", "Entendi")
T("btn_try_again", "Try again", "Reintentar", "Nochmal versuchen", "Réessayer", "Tentar de novo")
T("btn_remove", "Remove", "Quitar", "Entfernen", "Retirer", "Remover")
T("btn_copy_report", "Copy report", "Copiar informe", "Bericht kopieren", "Copier le rapport", "Copiar relatório")
T("report_copied", "Report copied", "Informe copiado", "Bericht kopiert", "Rapport copié", "Relatório copiado")
T("open_accessibility", "Open Accessibility", "Abrir Accesibilidad", "Bedienungshilfen öffnen", "Ouvrir Accessibilité", "Abrir Acessibilidade")
T("open_app_info", "Open App info", "Abrir Información de la app", "App-Info öffnen", "Ouvrir Infos sur l'appli", "Abrir Informações do app")
T("app_info", "App info", "Información de la app", "App-Info", "Infos sur l'appli", "Informações do app")
T("open_app", "Open app", "Abrir app", "App öffnen", "Ouvrir l'appli", "Abrir app")

# ---------- Accessibility disclosure (Play's prominent disclosure) ----------
T("a11y_title", "App Closer uses Accessibility", "App Closer usa Accesibilidad", "App Closer nutzt Bedienungshilfen", "App Closer utilise l'Accessibilité", "O App Closer usa Acessibilidade")
T("a11y_body",
  "Android doesn't let one app close another directly, so App Closer uses Android's Accessibility service to do it for you.\n\nWHAT IT DOES\nOnly when you tap the App Closer button, an app's ✕ or broom, or Stop it auto-starting, App Closer opens that app's page in your device's Settings and presses Force stop, Clear cache, or the battery Restricted option for you, then goes back. It never acts on its own.\n\nWHAT IT READS\nWhile it's doing that, it reads the words and buttons on those Settings pages, so it can find the right button.\n\nWHAT IT DOESN'T DO\nIt doesn't read your messages, passwords or anything in your other apps. Nothing it reads is saved, collected or shared with anyone.\n\nYou can switch it off at any time in Settings › Accessibility.",
  "Android no permite que una app cierre otra directamente, así que App Closer usa el servicio de Accesibilidad de Android para hacerlo por ti.\n\nQUÉ HACE\nSolo cuando tocas el botón App Closer, la ✕ o la escoba de una app, o Evitar que se inicie solo, App Closer abre la página de esa app en los Ajustes del dispositivo y pulsa Forzar detención, Borrar caché o la opción de batería Restringido por ti, y luego vuelve. Nunca actúa por su cuenta.\n\nQUÉ LEE\nMientras lo hace, lee las palabras y los botones de esas páginas de Ajustes para encontrar el botón correcto.\n\nQUÉ NO HACE\nNo lee tus mensajes, contraseñas ni nada de tus otras apps. Nada de lo que lee se guarda, se recopila ni se comparte con nadie.\n\nPuedes desactivarlo cuando quieras en Ajustes › Accesibilidad.",
  "Android erlaubt einer App nicht, eine andere direkt zu schließen. Deshalb nutzt App Closer den Bedienungshilfen-Dienst von Android, um das für dich zu tun.\n\nWAS ES TUT\nNur wenn du auf die App Closer-Taste, das ✕ oder den Besen einer App oder Autostart stoppen tippst, öffnet App Closer die Seite dieser App in den Einstellungen deines Geräts, tippt für dich auf Stoppen erzwingen, Cache leeren oder die Akku-Option Eingeschränkt und geht dann zurück. Es handelt nie von selbst.\n\nWAS ES LIEST\nDabei liest es die Wörter und Schaltflächen auf diesen Einstellungsseiten, um die richtige Schaltfläche zu finden.\n\nWAS ES NICHT TUT\nEs liest weder deine Nachrichten noch Passwörter oder irgendetwas in deinen anderen Apps. Nichts davon wird gespeichert, gesammelt oder mit jemandem geteilt.\n\nDu kannst es jederzeit unter Einstellungen › Bedienungshilfen ausschalten.",
  "Android ne permet pas à une appli d'en fermer une autre directement. App Closer utilise donc le service d'Accessibilité d'Android pour le faire à votre place.\n\nCE QU'IL FAIT\nUniquement quand vous appuyez sur le bouton App Closer, sur le ✕ ou le balai d'une appli, ou sur Empêcher le démarrage auto, App Closer ouvre la page de cette appli dans les Paramètres de l'appareil, appuie pour vous sur Forcer l'arrêt, Vider le cache ou l'option de batterie Restreinte, puis revient. Il n'agit jamais de lui-même.\n\nCE QU'IL LIT\nPendant ce temps, il lit les mots et les boutons de ces pages des Paramètres pour trouver le bon bouton.\n\nCE QU'IL NE FAIT PAS\nIl ne lit pas vos messages, vos mots de passe ni rien dans vos autres applis. Rien de ce qu'il lit n'est enregistré, collecté ni partagé avec qui que ce soit.\n\nVous pouvez le désactiver à tout moment dans Paramètres › Accessibilité.",
  "O Android não deixa um app fechar outro diretamente, então o App Closer usa o serviço de Acessibilidade do Android para fazer isso por você.\n\nO QUE ELE FAZ\nSó quando você toca no botão App Closer, no ✕ ou na vassoura de um app, ou em Impedir início automático, o App Closer abre a página desse app nas Configurações do dispositivo, toca em Forçar parada, Limpar cache ou na opção de bateria Restrito por você e depois volta. Ele nunca age sozinho.\n\nO QUE ELE LÊ\nEnquanto faz isso, ele lê as palavras e os botões dessas páginas de Configurações para encontrar o botão certo.\n\nO QUE ELE NÃO FAZ\nEle não lê suas mensagens, senhas nem nada nos seus outros apps. Nada do que ele lê é salvo, coletado ou compartilhado com ninguém.\n\nVocê pode desativá-lo quando quiser em Configurações › Acessibilidade.")
T("btn_agree", "Agree", "Acepto", "Zustimmen", "J'accepte", "Concordo")
T("btn_no_thanks", "No thanks", "No, gracias", "Nein danke", "Non merci", "Não, obrigado")
T("switch_off_on", "App Closer isn't running. Select App Closer, switch it OFF, then ON again.", "App Closer no está funcionando. Elige App Closer, DESACTÍVALO y vuelve a ACTIVARLO.", "App Closer läuft nicht. Wähle App Closer, schalte es AUS und wieder EIN.", "App Closer ne fonctionne pas. Choisissez App Closer, DÉSACTIVEZ-le puis RÉACTIVEZ-le.", "O App Closer não está funcionando. Escolha App Closer, DESLIGUE e LIGUE de novo.")
T("tv_switch_toast", "Scroll down, select App Closer, switch it ON, then press Back.", "Baja, elige App Closer, ACTÍVALO y pulsa Atrás.", "Scrolle nach unten, wähle App Closer, schalte es EIN und drücke Zurück.", "Descendez, choisissez App Closer, ACTIVEZ-le puis appuyez sur Retour.", "Role para baixo, escolha App Closer, LIGUE e aperte Voltar.")
T("starting_up", "App Closer is starting up. Try again in a moment.", "App Closer se está iniciando. Inténtalo de nuevo en un momento.", "App Closer startet gerade. Versuch es gleich nochmal.", "App Closer démarre. Réessayez dans un instant.", "O App Closer está iniciando. Tente de novo em instantes.")
T("tap_switch_on", "Tap App Closer, then switch it on", "Toca App Closer y actívalo", "Tippe auf App Closer und schalte es ein", "Appuyez sur App Closer, puis activez-le", "Toque em App Closer e ative")

# ---------- setup steps (copies not from the Play Store) ----------
T("step_of_3", "Step %1$d of 3", "Paso %1$d de 3", "Schritt %1$d von 3", "Étape %1$d sur 3", "Passo %1$d de 3")
T("setup1_a", "On the next screen, find App Closer. It will look greyed out, like this:", "En la siguiente pantalla, busca App Closer. Aparecerá en gris, así:", "Suche auf dem nächsten Bildschirm App Closer. Es ist ausgegraut, so wie hier:", "Sur l'écran suivant, trouvez App Closer. Il apparaîtra grisé, comme ceci\u00A0:", "Na próxima tela, encontre o App Closer. Ele vai aparecer em cinza, assim:")
T("setup1_b", "Tap it anyway. A \"Restricted setting\" message will pop up: tap OK, then press Back to come back here.", "Tócalo de todos modos. Saldrá un mensaje de \"Ajuste restringido\": toca Aceptar y pulsa Atrás para volver aquí.", "Tippe trotzdem darauf. Eine Meldung \"Eingeschränkte Einstellung\" erscheint: tippe auf OK und dann auf Zurück, um hierher zurückzukommen.", "Appuyez quand même dessus. Un message «\u00A0Paramètre restreint\u00A0» s'affiche\u00A0: appuyez sur OK, puis sur Retour pour revenir ici.", "Toque nele mesmo assim. Vai aparecer uma mensagem de \"Configuração restrita\": toque em OK e depois em Voltar para voltar aqui.")
T("restricted_setting", "Restricted setting", "Ajuste restringido", "Eingeschränkte Einstellung", "Paramètre restreint", "Configuração restrita")
T("setup2", "The next screen is App Closer's App info page.\n\n1. Tap the 3 dots \u22ee in the top right corner.\n2. Tap \"Allow restricted settings\".\n3. Enter your PIN if asked.\n4. Press Back to come back here.",
  "La siguiente pantalla es la página de Información de la app de App Closer.\n\n1. Toca los 3 puntos \u22ee de la esquina superior derecha.\n2. Toca \"Permitir ajustes restringidos\".\n3. Introduce tu PIN si te lo pide.\n4. Pulsa Atrás para volver aquí.",
  "Der nächste Bildschirm ist die App-Info von App Closer.\n\n1. Tippe oben rechts auf die 3 Punkte \u22ee.\n2. Tippe auf \"Eingeschränkte Einstellungen zulassen\".\n3. Gib deine PIN ein, falls gefragt.\n4. Tippe auf Zurück, um hierher zurückzukommen.",
  "L'écran suivant est la page Infos sur l'appli d'App Closer.\n\n1. Appuyez sur les 3 points \u22ee en haut à droite.\n2. Appuyez sur «\u00A0Autoriser les paramètres restreints\u00A0».\n3. Saisissez votre code si demandé.\n4. Appuyez sur Retour pour revenir ici.",
  "A próxima tela é a página Informações do app do App Closer.\n\n1. Toque nos 3 pontos \u22ee no canto superior direito.\n2. Toque em \"Permitir configurações restritas\".\n3. Digite seu PIN se pedir.\n4. Toque em Voltar para voltar aqui.")
T("setup3", "Last step! Tap App Closer (it isn't greyed out any more), switch it on and tap Allow.\n\nApp Closer will come straight back when it's done.",
  "¡Último paso! Toca App Closer (ya no está en gris), actívalo y toca Permitir.\n\nApp Closer volverá solo cuando termine.",
  "Letzter Schritt! Tippe auf App Closer (es ist nicht mehr ausgegraut), schalte es ein und tippe auf Zulassen.\n\nApp Closer kommt danach von selbst zurück.",
  "Dernière étape\u00A0! Appuyez sur App Closer (il n'est plus grisé), activez-le et appuyez sur Autoriser.\n\nApp Closer reviendra tout seul une fois terminé.",
  "Último passo! Toque em App Closer (ele não está mais em cinza), ative e toque em Permitir.\n\nO App Closer volta sozinho quando terminar.")
T("all_set_title", "All set \u2713", "Todo listo \u2713", "Alles bereit \u2713", "Tout est prêt \u2713", "Tudo pronto \u2713")
T("all_set_msg",
  "App Closer can now close apps for you. Press the App Closer button whenever you like.",
  "App Closer ya puede cerrar apps por ti. Pulsa el botón App Closer cuando quieras.",
  "App Closer kann jetzt Apps für dich schließen. Tippe jederzeit auf die App Closer-Taste.",
  "App Closer peut maintenant fermer les applis pour vous. Appuyez sur le bouton App Closer quand vous voulez.",
  "O App Closer já pode fechar apps por você. Toque no botão App Closer quando quiser.")
T("not_on_title", "Not switched on yet", "Aún no está activado", "Noch nicht eingeschaltet", "Pas encore activé", "Ainda não está ativado")
T("not_on_greyed", "If App Closer is still greyed out, do step 2 again: it allows restricted settings.", "Si App Closer sigue en gris, repite el paso 2: permite los ajustes restringidos.", "Wenn App Closer noch ausgegraut ist, mach Schritt 2 nochmal: Er erlaubt eingeschränkte Einstellungen.", "Si App Closer est encore grisé, refaites l'étape 2\u00A0: elle autorise les paramètres restreints.", "Se o App Closer ainda estiver em cinza, faça o passo 2 de novo: ele permite configurações restritas.")
T("go_to_step2", "Go to step 2", "Ir al paso 2", "Zu Schritt 2", "Aller à l'étape 2", "Ir para o passo 2")
T("not_on_msg", "Tap App Closer, switch it on and tap Allow.", "Toca App Closer, actívalo y toca Permitir.", "Tippe auf App Closer, schalte es ein und tippe auf Zulassen.", "Appuyez sur App Closer, activez-le et appuyez sur Autoriser.", "Toque em App Closer, ative e toque em Permitir.")
T("select_accessibility_tv", "Select Accessibility, then App Closer at the bottom", "Selecciona Accesibilidad y luego App Closer, al final", "Wähle Bedienungshilfen und dann ganz unten App Closer", "Sélectionnez Accessibilité, puis App Closer en bas", "Selecione Acessibilidade e depois App Closer, no final")
T("tap_accessibility", "Tap Accessibility, then App Closer", "Toca Accesibilidad y luego App Closer", "Tippe auf Bedienungshilfen und dann auf App Closer", "Appuyez sur Accessibilité, puis sur App Closer", "Toque em Acessibilidade e depois em App Closer")

# ---------- launched apps pop-up and Never close ----------
T("popup_hint_pro", "[x] clears cache and closes \u00b7 [pin] pins it (Never close)", "[x] borra la caché y cierra \u00b7 [pin] la fija (No cerrar)", "[x] leert den Cache und schließt \u00b7 [pin] pinnt sie an (Nie schließen)", "[x] vide le cache et ferme \u00b7 [pin] l'épingle (Ne jamais fermer)", "[x] limpa o cache e fecha \u00b7 [pin] fixa (Nunca fechar)")
T("popup_hint_free", "[cache] clears cache, then [x] closes \u00b7 [pin] pins it (Never close)", "[cache] borra la caché, luego [x] cierra \u00b7 [pin] la fija (No cerrar)", "[cache] leert den Cache, dann [x] schließt \u00b7 [pin] pinnt sie an (Nie schließen)", "[cache] vide le cache, puis [x] ferme \u00b7 [pin] l'épingle (Ne jamais fermer)", "[cache] limpa o cache, depois [x] fecha \u00b7 [pin] fixa (Nunca fechar)")
T("never_close_list", "Never close list", "Lista No cerrar", "Nie-schließen-Liste", "Liste Ne jamais fermer", "Lista Nunca fechar")
T("never_close_empty",
  "App Closer never closes the apps on this list. To add one, tap the pin next to it in the launched apps list.",
  "App Closer nunca cierra las apps de esta lista. Para añadir una, toca la chincheta junto a ella en la lista de apps abiertas.",
  "App Closer schließt die Apps auf dieser Liste nie. Tippe zum Hinzufügen auf die Pinnnadel neben der App in der Liste.",
  "App Closer ne ferme jamais les applis de cette liste. Pour en ajouter une, appuyez sur l'épingle à côté d'elle dans la liste des applis lancées.",
  "O App Closer nunca fecha os apps desta lista. Para adicionar um, toque no alfinete ao lado dele na lista de apps abertos.")
T("never_close_skips",
  "App Closer skips these apps.",
  "App Closer se salta estas apps.",
  "App Closer überspringt diese Apps.",
  "App Closer ignore ces applis.",
  "O App Closer pula estes apps.")
T("remove_from_never_desc", "Remove %1$s from Never close", "Quitar %1$s de No cerrar", "%1$s von Nie schließen entfernen", "Retirer %1$s de Ne jamais fermer", "Remover %1$s de Nunca fechar")
T("remove_from_never", "Remove from Never close", "Quitar de No cerrar", "Von Nie schließen entfernen", "Retirer de Ne jamais fermer", "Remover de Nunca fechar")
T("never_close_it", "Never close it", "No cerrarla nunca", "Nie schließen", "Ne jamais la fermer", "Nunca fechar")
T("clear_its_cache", "Clear its cache", "Borrar su caché", "Cache leeren", "Vider son cache", "Limpar o cache")
T("stop_autostart", "Stop it auto-starting", "Evitar que se inicie solo", "Autostart stoppen", "Empêcher le démarrage auto", "Impedir início automático")
T("stop_autostart_not_allowed", "Stop it auto-starting (not allowed for this app)", "Evitar que se inicie solo (no permitido en esta app)", "Autostart stoppen (für diese App nicht erlaubt)", "Empêcher le démarrage auto (impossible pour cette appli)", "Impedir início automático (não permitido neste app)")
T("phone_doesnt_allow", "Your device doesn't allow this for %1$s", "Tu dispositivo no lo permite para %1$s", "Dein Gerät erlaubt das für %1$s nicht", "Votre appareil ne le permet pas pour %1$s", "Seu dispositivo não permite isso para %1$s")
T("app_builtin_title", "%1$s \u00b7 built-in app", "%1$s \u00b7 app del sistema", "%1$s \u00b7 System-App", "%1$s \u00b7 appli intégrée", "%1$s \u00b7 app do sistema")
T("on_never_close", "%1$s is on your Never close list", "%1$s está en tu lista No cerrar", "%1$s steht auf deiner Nie-schließen-Liste", "%1$s est dans votre liste Ne jamais fermer", "%1$s está na sua lista Nunca fechar")
T("will_never_close",
  "App Closer will never close %1$s",
  "App Closer nunca cerrará %1$s",
  "App Closer schließt %1$s nie",
  "App Closer ne fermera jamais %1$s",
  "O App Closer nunca vai fechar %1$s")
T("removed_never", "%1$s removed from Never close", "%1$s quitada de No cerrar", "%1$s von Nie schließen entfernt", "%1$s retirée de Ne jamais fermer", "%1$s removido de Nunca fechar")

# ---------- rows ----------
T("row_never",
  "Never close · App Closer skips it",
  "No cerrar · App Closer la salta",
  "Nie schließen · App Closer überspringt sie",
  "Ne jamais fermer · App Closer l'ignore",
  "Nunca fechar · o App Closer pula")
T("row_builtin", "Built-in app", "App del sistema", "System-App", "Appli intégrée", "App do sistema")
T("row_launched", "Launched", "Abierta", "Gestartet", "Lancée", "Aberto")
T("cd_pinned", "%1$s is pinned to Never close. Tap to unpin.", "%1$s está fijada en No cerrar. Toca para soltarla.", "%1$s ist bei Nie schließen angepinnt. Tippe zum Lösen.", "%1$s est épinglée dans Ne jamais fermer. Appuyez pour la détacher.", "%1$s está fixado em Nunca fechar. Toque para soltar.")
T("cd_pin", "Pin %1$s to Never close", "Fijar %1$s en No cerrar", "%1$s bei Nie schließen anpinnen", "Épingler %1$s dans Ne jamais fermer", "Fixar %1$s em Nunca fechar")
T("cd_cache_cleared", "Cache of %1$s is cleared", "La caché de %1$s está borrada", "Cache von %1$s ist geleert", "Le cache de %1$s est vidé", "O cache de %1$s foi limpo")
T("cd_clear_cache", "Clear the cache of %1$s", "Borrar la caché de %1$s", "Cache von %1$s leeren", "Vider le cache de %1$s", "Limpar o cache de %1$s")
T("cd_on_never", "%1$s is on Never close", "%1$s está en No cerrar", "%1$s steht auf Nie schließen", "%1$s est dans Ne jamais fermer", "%1$s está em Nunca fechar")
T("cd_close", "Close %1$s", "Cerrar %1$s", "%1$s schließen", "Fermer %1$s", "Fechar %1$s")

# ---------- closing ----------
T("no_apps_to_close", "No launched apps to close. All clean!", "No hay apps abiertas que cerrar. ¡Todo limpio!", "Keine gestarteten Apps zum Schließen. Alles sauber!", "Aucune appli lancée à fermer. Tout est propre\u00A0!", "Nenhum app aberto para fechar. Tudo limpo!")
T("no_apps_to_close_short", "No launched apps to close.", "No hay apps abiertas que cerrar.", "Keine gestarteten Apps zum Schließen.", "Aucune appli lancée à fermer.", "Nenhum app aberto para fechar.")
T("no_apps_to_clear", "No launched apps to clear", "No hay apps abiertas que limpiar", "Keine gestarteten Apps zum Leeren", "Aucune appli lancée à vider", "Nenhum app aberto para limpar")
T("progress_clearing", "[ CLEARING CACHE\u2026 ]", "[ BORRANDO CACHÉ\u2026 ]", "[ CACHE WIRD GELEERT\u2026 ]", "[ VIDAGE DU CACHE\u2026 ]", "[ LIMPANDO CACHE\u2026 ]")
T("progress_closing", "[ CLOSING\u2026 ]", "[ CERRANDO\u2026 ]", "[ WIRD GESCHLOSSEN\u2026 ]", "[ FERMETURE\u2026 ]", "[ FECHANDO\u2026 ]")
T("freed_amount", "%1$s freed", "%1$s liberados", "%1$s frei geworden", "%1$s libérés", "%1$s liberados")
T("nothing_stored", "nothing much was stored", "no había casi nada guardado", "es war kaum etwas gespeichert", "il n'y avait presque rien", "quase nada estava guardado")
T("nothing_stored_cap", "Nothing much was stored", "No había casi nada guardado", "Es war kaum etwas gespeichert", "Il n'y avait presque rien", "Quase nada estava guardado")
T("cache_cleared_tap_x", "%1$s: cache cleared, %2$s. Now tap \u2715 to close it.", "%1$s: caché borrada, %2$s. Ahora toca \u2715 para cerrarla.", "%1$s: Cache geleert, %2$s. Tippe jetzt auf \u2715, um die App zu schließen.", "%1$s\u00A0: cache vidé, %2$s. Appuyez maintenant sur \u2715 pour la fermer.", "%1$s: cache limpo, %2$s. Agora toque em \u2715 para fechar.")
T("cache_cleared", "Cache cleared", "Caché borrada", "Cache geleert", "Cache vidé", "Cache limpo")
T("freed_excl", "%1$s freed!", "¡%1$s liberados!", "%1$s frei geworden!", "%1$s libérés\u00A0!", "%1$s liberados!")
T("all_clean", "All clean", "Todo limpio", "Alles sauber", "Tout est propre", "Tudo limpo")
T("all_clean_check", "All clean \u2713", "Todo limpio \u2713", "Alles sauber \u2713", "Tout est propre \u2713", "Tudo limpo \u2713")
T("nothing_needed", "Nothing needed closing", "No hacía falta cerrar nada", "Es musste nichts geschlossen werden", "Rien à fermer", "Nada precisava ser fechado")
T("before_available", "Before: %1$s available", "Antes: %1$s libres", "Vorher: %1$s frei", "Avant\u00A0: %1$s disponibles", "Antes: %1$s livres")
T("now_available", "Now: %1$s available", "Ahora: %1$s libres", "Jetzt: %1$s frei", "Maintenant\u00A0: %1$s disponibles", "Agora: %1$s livres")
T("cache_cleared_freed", "Cache cleared \u00b7 %1$s freed", "Caché borrada \u00b7 %1$s liberados", "Cache geleert \u00b7 %1$s frei geworden", "Cache vidé \u00b7 %1$s libérés", "Cache limpo \u00b7 %1$s liberados")
T("tweak_title", "App Closer needs a tweak for this device", "App Closer necesita un ajuste para este dispositivo", "App Closer braucht eine Anpassung für dieses Gerät", "App Closer a besoin d'un réglage pour cet appareil", "O App Closer precisa de um ajuste para este aparelho")
T("tweak_msg", "It couldn't find or press the Force stop button on this device's Settings screens. Copy this report and send it to the developer so it can be fixed:", "No pudo encontrar o pulsar el botón Forzar detención en los Ajustes de este dispositivo. Copia este informe y envíaselo al desarrollador para que lo arregle:", "Es konnte die Schaltfläche Stoppen erzwingen in den Einstellungen dieses Geräts nicht finden oder drücken. Kopiere diesen Bericht und schick ihn dem Entwickler, damit es behoben werden kann:", "Il n'a pas pu trouver ou appuyer sur le bouton Forcer l'arrêt dans les Paramètres de cet appareil. Copiez ce rapport et envoyez-le au développeur pour qu'il soit corrigé\u00A0:", "Ele não conseguiu encontrar ou tocar no botão Forçar parada nas Configurações deste aparelho. Copie este relatório e envie ao desenvolvedor para que seja corrigido:")
T("press_force_stop", "Press Force stop, then OK, then come back", "Pulsa Forzar detención, luego Aceptar y vuelve", "Tippe auf Stoppen erzwingen, dann OK, dann komm zurück", "Appuyez sur Forcer l'arrêt, puis OK, puis revenez", "Toque em Forçar parada, depois OK, e volte")
T("cache_first_title", "Clear the cache first", "Primero borra la caché", "Erst den Cache leeren", "Videz d'abord le cache", "Limpe o cache primeiro")
T("cache_first_msg", "In the free version, every app takes two taps:\n\n1. Tap [cache] to clear the cache of %1$s.\n2. Then tap [x] to close it.\n\nWith [lock]\u00A0{Pro}, [closeall] closes and cleans all apps with one tap, as often as you like.", "En la versión gratis, cada app necesita dos toques:\n\n1. Toca [cache] para borrar la caché de %1$s.\n2. Luego toca [x] para cerrarla.\n\nCon [lock]\u00A0{Pro}, [closeall] cierra y limpia todas las apps con un toque, todas las veces que quieras.", "In der Gratis-Version braucht jede App zwei Tipps:\n\n1. Tippe auf [cache], um den Cache von %1$s zu leeren.\n2. Tippe dann auf [x], um sie zu schließen.\n\nMit [lock]\u00A0{Pro} schließt und säubert [closeall] alle Apps mit einem Tipp, so oft du willst.", "Dans la version gratuite, chaque appli demande deux appuis\u00A0:\n\n1. Appuyez sur [cache] pour vider le cache de %1$s.\n2. Puis appuyez sur [x] pour la fermer.\n\nAvec [lock]\u00A0{Pro}, [closeall] ferme et nettoie toutes les applis en un appui, autant que vous voulez.", "Na versão grátis, cada app precisa de dois toques:\n\n1. Toque em [cache] para limpar o cache de %1$s.\n2. Depois toque em [x] para fechá-lo.\n\nCom [lock]\u00A0{Pro}, o [closeall] fecha e limpa todos os apps com um toque, quantas vezes quiser.")
T("btn_clear_cache_now", "Clear cache now", "Borrar caché ahora", "Cache jetzt leeren", "Vider le cache", "Limpar cache agora")
T("select_clear_cache", "Select Clear cache, then OK, then come back", "Selecciona Borrar caché, luego Aceptar y vuelve", "Wähle Cache leeren, dann OK, dann komm zurück", "Sélectionnez Vider le cache, puis OK, puis revenez", "Selecione Limpar cache, depois OK, e volte")
T("last_free_cache", "That was your last free cache clean", "Esa era tu última limpieza de caché gratis", "Das war deine letzte kostenlose Cache-Leerung", "C'était votre dernier vidage de cache gratuit", "Essa foi sua última limpeza de cache grátis")
T("free_cache_n", "Free cache clean %1$d of %2$d", "Limpieza de caché gratis %1$d de %2$d", "Kostenlose Cache-Leerung %1$d von %2$d", "Vidage de cache gratuit %1$d sur %2$d", "Limpeza de cache grátis %1$d de %2$d")
T("stop_caps", "STOP", "PARAR", "STOPP", "ARRÊTER", "PARAR")
T("finishing", "FINISHING\u2026", "TERMINANDO\u2026", "WIRD BEENDET\u2026", "FINALISATION\u2026", "FINALIZANDO\u2026")
T("closing_n_of", "Closing %1$d of %2$d: %3$s", "Cerrando %1$d de %2$d: %3$s", "Schließe %1$d von %2$d: %3$s", "Fermeture %1$d sur %2$d\u00A0: %3$s", "Fechando %1$d de %2$d: %3$s")
T("tv_guided_toast", "%1$s (%2$d of %3$d): press Force stop, OK, then Back", "%1$s (%2$d de %3$d): pulsa Forzar detención, Aceptar y luego Atrás", "%1$s (%2$d von %3$d): Stoppen erzwingen, OK, dann Zurück", "%1$s (%2$d sur %3$d)\u00A0: Forcer l'arrêt, OK, puis Retour", "%1$s (%2$d de %3$d): toque em Forçar parada, OK e depois Voltar")
T("next_app", "Next: %1$s  \u00b7  press STOP to finish now", "Siguiente: %1$s  \u00b7  pulsa PARAR para terminar ya", "Weiter: %1$s  \u00b7  STOPP beendet sofort", "Suivante\u00A0: %1$s  \u00b7  ARRÊTER pour finir maintenant", "Próximo: %1$s  \u00b7  toque em PARAR para terminar agora")
T("verb_closing", "Closing", "Cerrando", "Schließe", "Fermeture", "Fechando")
T("verb_clearing", "Clearing cache", "Borrando caché", "Leere Cache", "Vidage du cache", "Limpando cache")
T("verb_stopping", "Stopping auto-start", "Evitando el inicio automático", "Stoppe Autostart", "Arrêt du démarrage auto", "Impedindo início automático")
T("closing_ellipsis", "Closing\u2026", "Cerrando\u2026", "Schließe\u2026", "Fermeture\u2026", "Fechando\u2026")
T("progress_tv", "%1$s: %2$s (%3$d of %4$d)", "%1$s: %2$s (%3$d de %4$d)", "%1$s: %2$s (%3$d von %4$d)", "%1$s\u00A0: %2$s (%3$d sur %4$d)", "%1$s: %2$s (%3$d de %4$d)")
T("progress_phone", "%1$s %2$d of %3$d", "%1$s %2$d de %3$d", "%1$s %2$d von %3$d", "%1$s %2$d sur %3$d", "%1$s %2$d de %3$d")
T("apps_left", "Apps left to clean: %1$d", "Apps por limpiar: %1$d", "Noch zu reinigen: %1$d", "Applis restantes\u00A0: %1$d", "Apps restantes: %1$d")
T("dont_touch", "Please don't touch the screen until it's finished", "No toques la pantalla hasta que termine", "Bitte berühre den Bildschirm nicht, bis es fertig ist", "Ne touchez pas l'écran avant la fin", "Não toque na tela até terminar")
T("quick_close_caps", "QUICK CLOSE", "CIERRE RÁPIDO", "SCHNELL SCHLIESSEN", "FERMETURE RAPIDE", "FECHAR RÁPIDO")

# ---------- TV ----------
T("setup_needed_title", "Initial Setup needed", "Falta la configuración inicial", "Ersteinrichtung nötig", "Configuration initiale requise", "Configuração inicial necessária")
T("setup_needed_msg", "Please complete Initial Setup first. It's a one-time step that lets App Closer close apps for you.", "Completa primero la configuración inicial. Es un paso único que permite a App Closer cerrar apps por ti.", "Bitte schließe zuerst die Ersteinrichtung ab. Sie ist einmalig und erlaubt App Closer, Apps für dich zu schließen.", "Terminez d'abord la configuration initiale. C'est une étape unique qui permet à App Closer de fermer les applis pour vous.", "Conclua primeiro a configuração inicial. É uma etapa única que permite ao App Closer fechar apps por você.")
T("start_setup", "Start Initial Setup", "Empezar configuración", "Einrichtung starten", "Lancer la configuration", "Iniciar configuração")
T("tv_setup_title", "Initial setup", "Configuración inicial", "Ersteinrichtung", "Configuration initiale", "Configuração inicial")
T("tv_setup_msg", "App Closer can press Force stop and OK on each app for you, and go back by itself.\n\nSwitch it on once:\n1. Select \"Open Accessibility\" below.\n2. Scroll to the bottom of the list and select App Closer.\n3. Switch it on and choose OK.\n4. Press Back on the remote to return here.\n\nYou can switch it off again in the same place.",
  "App Closer puede pulsar Forzar detención y Aceptar en cada app por ti, y volver solo.\n\nActívalo una vez:\n1. Selecciona \"Abrir Accesibilidad\" abajo.\n2. Baja hasta el final de la lista y selecciona App Closer.\n3. Actívalo y elige Aceptar.\n4. Pulsa Atrás en el mando para volver aquí.\n\nPuedes desactivarlo en el mismo sitio.",
  "App Closer kann bei jeder App für dich auf Stoppen erzwingen und OK drücken und von selbst zurückgehen.\n\nSchalte es einmal ein:\n1. Wähle unten \"Bedienungshilfen öffnen\".\n2. Scrolle ans Ende der Liste und wähle App Closer.\n3. Schalte es ein und wähle OK.\n4. Drücke auf der Fernbedienung Zurück, um hierher zurückzukehren.\n\nAm selben Ort kannst du es wieder ausschalten.",
  "App Closer peut appuyer sur Forcer l'arrêt et OK pour chaque appli, et revenir tout seul.\n\nActivez-le une fois\u00A0:\n1. Sélectionnez «\u00A0Ouvrir Accessibilité\u00A0» ci-dessous.\n2. Faites défiler jusqu'en bas de la liste et sélectionnez App Closer.\n3. Activez-le et choisissez OK.\n4. Appuyez sur Retour sur la télécommande pour revenir ici.\n\nVous pouvez le désactiver au même endroit.",
  "O App Closer pode tocar em Forçar parada e OK em cada app por você e voltar sozinho.\n\nAtive uma vez:\n1. Selecione \"Abrir Acessibilidade\" abaixo.\n2. Role até o fim da lista e selecione App Closer.\n3. Ative e escolha OK.\n4. Aperte Voltar no controle para voltar aqui.\n\nVocê pode desativar no mesmo lugar.")

# ---------- user guide ----------
T("help_title", "How App Closer works", "Cómo funciona App Closer", "So funktioniert App Closer", "Comment fonctionne App Closer", "Como o App Closer funciona")
T("help_body",
  "##LAUNCHED APPS\nThese are apps you've opened. They can keep running in the background, even when you can't see them. Scroll down to see them all. To find an app fast, type its name in the search bar. Find more than one with commas, like: chrome, maps. Tap an app to see more things you can do.\n\n##[closeall]\nPress this big button to tidy up. It clears out each app's junk files (called the cache) and closes the app. Pinned apps are left alone. Don't touch the screen until it's finished. Then it shows you how much memory and space you freed.\n\n##PREVIOUS CLEAN RESULTS\nTap [history] to see your last 3 clean-ups: when you did them, how many apps were closed, and how much space you freed.\n\n##CLEAR CACHE AND CLOSE\nEvery app in the list has its own buttons. [cache] clears its junk files. [x] closes it.\n\n##NEVER CLOSE\nTap the pin [pin] next to an app you want to keep open. App Closer will never close it. Tap the pin again if you change your mind. Tap Pinned Apps, above the list, to see all your pinned apps and tap a yellow pin to unpin one.\n\n%2$s\n\n##OTHER\n[lang] picks your language. [help] opens this guide. [exit] closes App Closer.\nOn TV, [files] opens Downloads so you can delete files you don't need.\n\n##APPS THAT OPEN BY THEMSELVES?\nSome apps start up again on their own. Tap the link under the list to learn how to stop them in your device's settings. With [lock]\u00A0{Pro}, one tap does it for you.\n\n##FREE AND [lock]\u00A0{PRO}\n%1$s In between, close apps one at a time: first [cache], then [x].\n[lock]\u00A0{Pro} (pay once, keep it forever): use [closeall] as often as you like, and stop apps opening by themselves with one tap.",
  "##APPS ABIERTAS\nSon las apps que has abierto. Pueden seguir funcionando en segundo plano, aunque no las veas. Baja para verlas todas. Para encontrar una app rápido, escribe su nombre en la barra de búsqueda. Busca varias con comas, así: chrome, maps. Toca una app para ver más cosas que puedes hacer.\n\n##[closeall]\nPulsa este botón grande para ordenar. Borra los archivos basura de cada app (la caché) y cierra la app. Las apps fijadas no se tocan. No toques la pantalla hasta que termine. Luego te enseña cuánta memoria y espacio has liberado.\n\n##RESULTADOS ANTERIORES\nToca [history] para ver tus 3 últimas limpiezas: cuándo las hiciste, cuántas apps se cerraron y cuánto espacio liberaste.\n\n##BORRAR CACHÉ Y CERRAR\nCada app de la lista tiene sus propios botones. [cache] borra sus archivos basura. [x] la cierra.\n\n##NO CERRAR\nToca la chincheta [pin] junto a una app que quieras dejar abierta. App Closer nunca la cerrará. Tócala otra vez si cambias de idea. Toca Apps Fijadas, encima de la lista, para ver todas tus apps fijadas y toca una chincheta amarilla para quitar una.\n\n%2$s\n\n##OTROS\n[lang] elige tu idioma. [help] abre esta guía. [exit] cierra App Closer.\nEn la TV, [files] abre Descargas para borrar archivos que no necesitas.\n\n##¿APPS QUE SE ABREN SOLAS?\nAlgunas apps se vuelven a abrir solas. Toca el enlace bajo la lista para aprender a pararlas en los ajustes del dispositivo. Con [lock]\u00A0{Pro}, un toque lo hace por ti.\n\n##GRATIS Y [lock]\u00A0{PRO}\n%1$s Mientras tanto, cierra las apps una a una: primero [cache], luego [x].\n[lock]\u00A0{Pro} (pagas una vez, es tuyo para siempre): usa [closeall] todas las veces que quieras, y evita con un toque que las apps se abran solas.",
  "##GESTARTETE APPS\nDas sind Apps, die du geöffnet hast. Sie können im Hintergrund weiterlaufen, auch wenn du sie nicht siehst. Scrolle nach unten, um alle zu sehen. Um eine App schnell zu finden, tippe ihren Namen in die Suchleiste. Mehrere findest du mit Kommas, z. B.: chrome, maps. Tippe auf eine App, um mehr zu machen.\n\n##[closeall]\nDrück diesen großen Knopf zum Aufräumen. Er löscht den Datenmüll jeder App (den Cache) und schließt die App. Angepinnte Apps bleiben in Ruhe. Berühre den Bildschirm nicht, bis er fertig ist. Danach siehst du, wie viel Speicher und Platz du freigemacht hast.\n\n##FRÜHERE ERGEBNISSE\nTippe auf [history], um deine letzten 3 Aufräumrunden zu sehen: wann, wie viele Apps geschlossen wurden und wie viel Platz du freigemacht hast.\n\n##CACHE LEEREN UND SCHLIESSEN\nJede App in der Liste hat eigene Knöpfe. [cache] löscht ihren Datenmüll. [x] schließt sie.\n\n##NIE SCHLIESSEN\nTippe auf die Nadel [pin] neben einer App, die offen bleiben soll. App Closer schließt sie dann nie. Tippe nochmal auf die Nadel, wenn du es dir anders überlegst. Tippe über der Liste auf Angepinnte Apps, um alle angepinnten Apps zu sehen. Tippe auf eine gelbe Nadel, um eine zu lösen.\n\n%2$s\n\n##SONSTIGES\n[lang] wählt deine Sprache. [help] öffnet diese Anleitung. [exit] schließt App Closer.\nAuf dem Fernseher öffnet [files] Downloads, damit du unnötige Dateien löschen kannst.\n\n##APPS, DIE SICH SELBST STARTEN?\nManche Apps starten von allein wieder. Tippe auf den Link unter der Liste, um zu lernen, wie du sie in den Einstellungen stoppst. Mit [lock]\u00A0{Pro} erledigt das ein Tipp für dich.\n\n##GRATIS UND [lock]\u00A0{PRO}\n%1$s Dazwischen schließt du Apps einzeln: erst [cache], dann [x].\n[lock]\u00A0{Pro} (einmal zahlen, für immer behalten): [closeall] so oft du willst, und mit einem Tipp verhindern, dass Apps von allein starten.",
  "##APPLIS LANCÉES\nCe sont les applis que vous avez ouvertes. Elles peuvent continuer à tourner en arrière-plan, même si vous ne les voyez pas. Faites défiler pour toutes les voir. Pour trouver vite une appli, tapez son nom dans la barre de recherche. Pour en trouver plusieurs, séparez-les par des virgules, comme : chrome, maps. Appuyez sur une appli pour voir ce que vous pouvez faire.\n\n##[closeall]\nAppuyez sur ce gros bouton pour faire le ménage. Il vide les fichiers inutiles de chaque appli (le cache) et ferme l'appli. Les applis épinglées ne sont pas touchées. Ne touchez pas l'écran avant la fin. Ensuite, vous voyez combien de mémoire et d'espace vous avez libéré.\n\n##RÉSULTATS PRÉCÉDENTS\nAppuyez sur [history] pour voir vos 3 derniers ménages\u00A0: quand, combien d'applis fermées, et combien d'espace vous avez libéré.\n\n##VIDER LE CACHE ET FERMER\nChaque appli de la liste a ses propres boutons. [cache] vide ses fichiers inutiles. [x] la ferme.\n\n##NE JAMAIS FERMER\nAppuyez sur l'épingle [pin] à côté d'une appli à garder ouverte. App Closer ne la fermera jamais. Appuyez encore sur l'épingle si vous changez d'avis. Appuyez sur Applis Épinglées, au-dessus de la liste, pour voir toutes vos applis épinglées et appuyez sur une épingle jaune pour en désépingler une.\n\n%2$s\n\n##AUTRES\n[lang] choisit votre langue. [help] ouvre ce guide. [exit] ferme App Closer.\nSur la TV, [files] ouvre les Téléchargements pour supprimer les fichiers inutiles.\n\n##DES APPLIS QUI SE RELANCENT SEULES\u00A0?\nCertaines applis redémarrent toutes seules. Appuyez sur le lien sous la liste pour savoir comment les arrêter dans les paramètres de l'appareil. Avec [lock]\u00A0{Pro}, un seul appui le fait pour vous.\n\n##GRATUIT ET [lock]\u00A0{PRO}\n%1$s Entre-temps, fermez les applis une par une\u00A0: d'abord [cache], puis [x].\n[lock]\u00A0{Pro} (un seul paiement, pour toujours)\u00A0: [closeall] autant que vous voulez, et empêchez les applis de se relancer seules en un appui.",
  "##APPS ABERTOS\nSão os apps que você abriu. Eles podem continuar rodando em segundo plano, mesmo sem você ver. Role para baixo para ver todos. Para achar um app rápido, digite o nome dele na barra de busca. Ache vários com vírgulas, assim: chrome, maps. Toque em um app para ver o que mais dá para fazer.\n\n##[closeall]\nAperte este botão grande para dar uma arrumada. Ele apaga os arquivos inúteis de cada app (o cache) e fecha o app. Os apps fixados ficam como estão. Não toque na tela até terminar. Depois ele mostra quanta memória e espaço você liberou.\n\n##RESULTADOS ANTERIORES\nToque em [history] para ver suas 3 últimas limpezas: quando foram, quantos apps foram fechados e quanto espaço você liberou.\n\n##LIMPAR CACHE E FECHAR\nCada app da lista tem seus próprios botões. [cache] apaga os arquivos inúteis. [x] fecha o app.\n\n##NUNCA FECHAR\nToque no alfinete [pin] ao lado de um app que você quer manter aberto. O App Closer nunca vai fechá-lo. Toque no alfinete de novo se mudar de ideia. Toque em Apps Fixados, acima da lista, para ver todos os seus apps fixados e toque em um alfinete amarelo para desafixar um.\n\n%2$s\n\n##OUTROS\n[lang] escolhe o idioma. [help] abre este guia. [exit] fecha o App Closer.\nNa TV, [files] abre Downloads para você apagar arquivos que não precisa.\n\n##APPS QUE ABREM SOZINHOS?\nAlguns apps abrem de novo sozinhos. Toque no link abaixo da lista para aprender a pará-los nas configurações do dispositivo. Com [lock]\u00A0{Pro}, um toque faz isso por você.\n\n##GRÁTIS E [lock]\u00A0{PRO}\n%1$s Enquanto isso, feche os apps um por vez: primeiro [cache], depois [x].\n[lock]\u00A0{Pro} (paga uma vez, é seu para sempre): use o [closeall] quantas vezes quiser, e impeça com um toque que os apps abram sozinhos.")

# ---------- previous results ----------
T("history_title", "Previous clean results", "Resultados anteriores", "Frühere Ergebnisse", "Résultats précédents", "Resultados anteriores")
T("no_cleans_yet", "No cleans yet. Press [closeall] and your last 3 results will show here.", "Aún no hay limpiezas. Pulsa [closeall] y tus 3 últimos resultados aparecerán aquí.", "Noch keine Reinigungen. Drück [closeall], dann erscheinen deine letzten 3 Ergebnisse hier.", "Aucun nettoyage pour l'instant. Appuyez sur [closeall] et vos 3 derniers résultats s'afficheront ici.", "Nenhuma limpeza ainda. Toque em [closeall] e seus 3 últimos resultados aparecem aqui.")
T("memory_before_after", "Memory available: %1$s before, %2$s after", "Memoria libre: %1$s antes, %2$s después", "Freier Speicher: %1$s vorher, %2$s nachher", "Mémoire disponible\u00A0: %1$s avant, %2$s après", "Memória livre: %1$s antes, %2$s depois")
T("memory_after_only", "Memory available after: %1$s", "Memoria libre después: %1$s", "Freier Speicher nachher: %1$s", "Mémoire disponible après\u00A0: %1$s", "Memória livre depois: %1$s")
T("cache_cleared_line", "Cache cleared: %1$s", "Caché borrada: %1$s", "Cache geleert: %1$s", "Cache vidé\u00A0: %1$s", "Cache limpo: %1$s")

# ---------- auto-start tips ----------
T("autostart_title", "Annoyed by auto-starting apps?", "¿Te molestan las apps que se abren solas?", "Nerven dich Apps, die sich selbst starten?", "Des applis qui se relancent seules\u00A0?", "Apps que abrem sozinhos te incomodam?")
T("autostart_tips",
  "Some apps start again by themselves after they're closed. App Closer can't stop that, but your device's own settings can.\n\n"
  "##SAMSUNG: PUT APPS TO SLEEP\nSettings > Battery (or Battery and device care > Battery) > Background usage limits > Deep sleeping apps > +. Pick apps you rarely use: they'll only run when you open them.\n\n"
  "##ONE APP AT A TIME\nSettings > Apps > tap the app > Battery (or App battery usage) > Restricted. On some Android devices, switch off Allow background usage instead.\n\n",
  "Algunas apps se vuelven a abrir solas después de cerrarlas. App Closer no puede evitarlo, pero los ajustes de tu dispositivo sí.\n\n"
  "##SAMSUNG: PONER APPS EN SUSPENSIÓN\nAjustes > Batería (o Mantenimiento del dispositivo > Batería) > Límites de uso en segundo plano > Aplicaciones en suspensión profunda > +. Elige apps que uses poco: solo funcionarán cuando las abras.\n\n"
  "##APP POR APP\nAjustes > Aplicaciones > toca la app > Batería (o Uso de batería de la app) > Restringido. En algunos dispositivos Android, desactiva Permitir uso en segundo plano.\n\n",
  "Manche Apps starten nach dem Schließen von selbst wieder. App Closer kann das nicht verhindern, die Einstellungen deines Geräts aber schon.\n\n"
  "##SAMSUNG: APPS SCHLAFEN LEGEN\nEinstellungen > Akku (oder Gerätewartung > Akku) > Hintergrundnutzungsgrenzen > Apps im Tiefschlaf > +. Wähle Apps, die du selten nutzt: Sie laufen nur noch, wenn du sie öffnest.\n\n"
  "##APP FÜR APP\nEinstellungen > Apps > App antippen > Akku (oder Akkunutzung der App) > Eingeschränkt. Auf manchen Android-Geräten schaltest du stattdessen Hintergrundnutzung zulassen aus.\n\n",
  "Certaines applis redémarrent toutes seules après avoir été fermées. App Closer ne peut pas l'empêcher, mais les paramètres de votre appareil le peuvent.\n\n"
  "##SAMSUNG\u00A0: METTRE LES APPLIS EN VEILLE\nParamètres > Batterie (ou Maintenance de l'appareil > Batterie) > Limites d'utilisation en arrière-plan > Applis en veille prolongée > +. Choisissez des applis que vous utilisez rarement\u00A0: elles ne tourneront que quand vous les ouvrez.\n\n"
  "##UNE APPLI À LA FOIS\nParamètres > Applis > appuyez sur l'appli > Batterie (ou Utilisation de la batterie) > Restreinte. Sur certains appareils Android, désactivez plutôt Autoriser l'utilisation en arrière-plan.\n\n",
  "Alguns apps abrem de novo sozinhos depois de fechados. O App Closer não consegue impedir isso, mas as configurações do seu dispositivo conseguem.\n\n"
  "##SAMSUNG: COLOCAR APPS PARA DORMIR\nConfigurações > Bateria (ou Assistência do aparelho > Bateria) > Limites de uso em segundo plano > Apps em suspensão profunda > +. Escolha apps que você usa pouco: eles só vão rodar quando você abrir.\n\n"
  "##UM APP POR VEZ\nConfigurações > Apps > toque no app > Bateria (ou Uso da bateria do app) > Restrito. Em alguns dispositivos Android, desative Permitir uso em segundo plano.\n\n")
T("autostart_tips_pro",
  "##[lock]\u00A0{PRO}: LET APP CLOSER DO IT\nTap an app in App Closer's list and choose Stop it auto-starting. App Closer opens its Battery settings and sets it to Restricted for you. You can undo it any time.\n\n",
  "##[lock]\u00A0{PRO}: QUE LO HAGA APP CLOSER\nToca una app en la lista de App Closer y elige Evitar que se inicie solo. App Closer abre sus ajustes de Batería y la pone en Restringido por ti. Puedes deshacerlo cuando quieras.\n\n",
  "##[lock]\u00A0{PRO}: APP CLOSER MACHT ES\nTippe in der Liste von App Closer auf eine App und wähle Autostart stoppen. App Closer öffnet ihre Akku-Einstellungen und stellt sie für dich auf Eingeschränkt. Du kannst das jederzeit rückgängig machen.\n\n",
  "##[lock]\u00A0{PRO}\u00A0: APP CLOSER LE FAIT POUR VOUS\nAppuyez sur une appli dans la liste d'App Closer et choisissez Empêcher le démarrage auto. App Closer ouvre ses paramètres de batterie et la règle sur Restreinte pour vous. Vous pouvez l'annuler à tout moment.\n\n",
  "##[lock]\u00A0{PRO}: DEIXE O APP CLOSER FAZER\nToque em um app na lista do App Closer e escolha Impedir início automático. O App Closer abre as configurações de Bateria dele e define como Restrito por você. Dá para desfazer quando quiser.\n\n")
T("autostart_tips_end",
  "##BUILT-IN APPS YOU NEVER USE\nSettings > Apps > tap the app > Disable (or Turn off). You can turn it back on any time. Some apps can't be turned off.\n\n"
  "##LEAVE THESE ALONE\nMessages, alarms, email, maps, and health or watch apps need to run in the background to work properly.",
  "##APPS DEL SISTEMA QUE NUNCA USAS\nAjustes > Aplicaciones > toca la app > Desactivar. Puedes volver a activarla cuando quieras. Algunas apps no se pueden desactivar.\n\n"
  "##NO TOQUES ESTAS\nLos mensajes, alarmas, correo, mapas y apps de salud o de reloj necesitan funcionar en segundo plano para ir bien.",
  "##SYSTEM-APPS, DIE DU NIE NUTZT\nEinstellungen > Apps > App antippen > Deaktivieren. Du kannst sie jederzeit wieder einschalten. Manche Apps lassen sich nicht deaktivieren.\n\n"
  "##DIESE IN RUHE LASSEN\nNachrichten, Wecker, E-Mail, Karten sowie Gesundheits- oder Uhr-Apps müssen im Hintergrund laufen, um richtig zu funktionieren.",
  "##APPLIS INTÉGRÉES JAMAIS UTILISÉES\nParamètres > Applis > appuyez sur l'appli > Désactiver. Vous pouvez la réactiver à tout moment. Certaines applis ne peuvent pas être désactivées.\n\n"
  "##NE TOUCHEZ PAS À CELLES-CI\nLes messages, alarmes, e-mails, cartes et applis de santé ou de montre doivent tourner en arrière-plan pour bien fonctionner.",
  "##APPS DO SISTEMA QUE VOCÊ NUNCA USA\nConfigurações > Apps > toque no app > Desativar. Você pode ativar de novo quando quiser. Alguns apps não podem ser desativados.\n\n"
  "##DEIXE ESTES EM PAZ\nMensagens, alarmes, e-mail, mapas e apps de saúde ou de relógio precisam rodar em segundo plano para funcionar direito.")
T("go_to", "Go to \u00bb", "Ir a \u00bb", "Gehe zu \u00bb", "Aller à \u00bb", "Ir para \u00bb")
T("apps", "Apps", "Apps", "Apps", "Applis", "Apps")
T("battery_settings", "Battery settings", "Ajustes de batería", "Akku-Einstellungen", "Paramètres batterie", "Config. da bateria")
T("open_settings_apps", "Open Settings, then Apps", "Abre Ajustes y luego Aplicaciones", "Öffne Einstellungen und dann Apps", "Ouvrez Paramètres, puis Applis", "Abra Configurações e depois Apps")

# ---------- stop auto-start ----------
T("stop_x_autostart", "Stop %1$s auto-starting", "Evitar que %1$s se inicie solo", "Autostart von %1$s stoppen", "Empêcher %1$s de démarrer seule", "Impedir que %1$s abra sozinho")
T("stop_x_autostart_q", "Stop %1$s auto-starting?", "¿Evitar que %1$s se inicie solo?", "Autostart von %1$s stoppen?", "Empêcher %1$s de démarrer seule\u00A0?", "Impedir que %1$s abra sozinho?")
T("manual_pro_line", "With [lock]\u00A0{Pro}, App Closer does this for you in one tap.\n\n", "Con [lock]\u00A0{Pro}, App Closer lo hace por ti con un toque.\n\n", "Mit [lock]\u00A0{Pro} erledigt App Closer das mit einem Tipp für dich.\n\n", "Avec [lock]\u00A0{Pro}, App Closer le fait pour vous en un appui.\n\n", "Com [lock]\u00A0{Pro}, o App Closer faz isso por você com um toque.\n\n")
T("manual_steps", "To do it yourself: tap Open App info, then Battery, then Restricted. On some devices, switch off Allow background usage (or activity) instead.\n\n%1$s will then only run when you open it. Some apps may still start for alarms or messages.",
  "Para hacerlo tú: toca Abrir Información de la app, luego Batería y luego Restringido. En algunos dispositivos, desactiva Permitir uso (o actividad) en segundo plano.\n\nAsí %1$s solo funcionará cuando la abras. Algunas apps pueden iniciarse igualmente por alarmas o mensajes.",
  "Selbst machen: Tippe auf App-Info öffnen, dann Akku, dann Eingeschränkt. Auf manchen Geräten schaltest du stattdessen Hintergrundnutzung (oder -aktivität) zulassen aus.\n\n%1$s läuft dann nur noch, wenn du die App öffnest. Manche Apps starten trotzdem für Wecker oder Nachrichten.",
  "Pour le faire vous-même\u00A0: appuyez sur Ouvrir Infos sur l'appli, puis Batterie, puis Restreinte. Sur certains appareils, désactivez plutôt Autoriser l'utilisation (ou l'activité) en arrière-plan.\n\n%1$s ne tournera alors que quand vous l'ouvrez. Certaines applis peuvent encore démarrer pour des alarmes ou des messages.",
  "Para fazer você mesmo: toque em Abrir Informações do app, depois em Bateria e depois em Restrito. Em alguns dispositivos, desative Permitir uso (ou atividade) em segundo plano.\n\n%1$s então só vai rodar quando você abrir. Alguns apps ainda podem abrir por alarmes ou mensagens.")
T("get_pro", "Get Pro", "Conseguir Pro", "Pro holen", "Passer à Pro", "Obter Pro")
T("stop_autostart_is_pro", "Stop auto-starting is part of Pro.", "Evitar el inicio automático es parte de Pro.", "Autostart stoppen gehört zu Pro.", "Empêcher le démarrage auto fait partie de Pro.", "Impedir início automático faz parte do Pro.")
T("confirm_restrict_msg", "App Closer will open the Battery settings of %1$s and set it to Restricted, so it only runs when you open it. Notifications from it may be late. You can undo this any time in Settings > Apps > %1$s > Battery.",
  "App Closer abrirá los ajustes de Batería de %1$s y la pondrá en Restringido, para que solo funcione cuando la abras. Sus notificaciones pueden llegar tarde. Puedes deshacerlo cuando quieras en Ajustes > Aplicaciones > %1$s > Batería.",
  "App Closer öffnet die Akku-Einstellungen von %1$s und stellt sie auf Eingeschränkt, damit sie nur läuft, wenn du sie öffnest. Ihre Benachrichtigungen kommen vielleicht später. Rückgängig machen kannst du das jederzeit unter Einstellungen > Apps > %1$s > Akku.",
  "App Closer va ouvrir les paramètres de batterie de %1$s et la régler sur Restreinte, pour qu'elle ne tourne que quand vous l'ouvrez. Ses notifications peuvent arriver en retard. Vous pouvez l'annuler à tout moment dans Paramètres > Applis > %1$s > Batterie.",
  "O App Closer vai abrir as configurações de Bateria de %1$s e definir como Restrito, para que ele só rode quando você abrir. As notificações dele podem atrasar. Você pode desfazer quando quiser em Configurações > Apps > %1$s > Bateria.")
T("stop_it", "Stop it", "Evitarlo", "Stoppen", "Empêcher", "Impedir")
T("set_restricted", "%1$s is set to Restricted, so it shouldn't run in the background.", "%1$s está en Restringido, así que no debería funcionar en segundo plano.", "%1$s ist auf Eingeschränkt gestellt und sollte nicht mehr im Hintergrund laufen.", "%1$s est réglée sur Restreinte et ne devrait plus tourner en arrière-plan.", "%1$s está como Restrito, então não deve rodar em segundo plano.")
T("not_allowed_title", "Not allowed for %1$s", "No permitido para %1$s", "Für %1$s nicht erlaubt", "Impossible pour %1$s", "Não permitido para %1$s")
T("not_allowed_msg", "Your device doesn't allow this for %1$s: the option is greyed out. It's a protected part of the device, so it can't be stopped from starting.", "Tu dispositivo no lo permite para %1$s: la opción está en gris. Es una parte protegida del dispositivo, así que no se puede evitar que se inicie.", "Dein Gerät erlaubt das für %1$s nicht: Die Option ist ausgegraut. Sie ist ein geschützter Teil des Geräts, daher lässt sich ihr Start nicht verhindern.", "Votre appareil ne le permet pas pour %1$s\u00A0: l'option est grisée. C'est une partie protégée de l'appareil, son démarrage ne peut donc pas être empêché.", "Seu dispositivo não permite isso para %1$s: a opção está em cinza. É uma parte protegida do dispositivo, então não dá para impedir que ele abra.")
T("couldnt_finish_title", "Couldn't finish it automatically", "No se pudo terminar automáticamente", "Konnte es nicht automatisch erledigen", "Impossible de terminer automatiquement", "Não foi possível terminar automaticamente")
T("couldnt_finish_msg", "Your device's battery page for %1$s looks different from the ones App Closer knows. Tap Open App info, then the battery option, then Restricted (or switch off background usage).\n\nCopy report helps fix this for your device.",
  "La página de batería de %1$s en tu dispositivo es distinta de las que conoce App Closer. Toca Abrir Información de la app, luego la opción de batería y luego Restringido (o desactiva el uso en segundo plano).\n\nCopiar informe ayuda a arreglarlo para tu dispositivo.",
  "Die Akku-Seite für %1$s sieht auf deinem Gerät anders aus als die, die App Closer kennt. Tippe auf App-Info öffnen, dann auf die Akku-Option, dann auf Eingeschränkt (oder schalte die Hintergrundnutzung aus).\n\nBericht kopieren hilft, das für dein Gerät zu beheben.",
  "La page batterie de %1$s sur votre appareil est différente de celles qu'App Closer connaît. Appuyez sur Ouvrir Infos sur l'appli, puis sur l'option batterie, puis sur Restreinte (ou désactivez l'utilisation en arrière-plan).\n\nCopier le rapport aide à corriger cela pour votre appareil.",
  "A página de bateria de %1$s no seu dispositivo é diferente das que o App Closer conhece. Toque em Abrir Informações do app, depois na opção de bateria e depois em Restrito (ou desative o uso em segundo plano).\n\nCopiar relatório ajuda a corrigir isso no seu dispositivo.")

# ---------- Pro ----------
T("pro_unlocked_thanks", "App Closer Pro unlocked \u2713 Thank you!", "App Closer Pro desbloqueado \u2713 ¡Gracias!", "App Closer Pro freigeschaltet \u2713 Danke!", "App Closer Pro débloqué \u2713 Merci\u00A0!", "App Closer Pro desbloqueado \u2713 Obrigado!")
T("used_free_cache", "You've used your %1$d free cache cleans.", "Has usado tus %1$d limpiezas de caché gratis.", "Du hast deine %1$d kostenlosen Cache-Leerungen verbraucht.", "Vous avez utilisé vos %1$d vidages de cache gratuits.", "Você usou suas %1$d limpezas de cache grátis.")
T("next_free_clean_on",
  "Your next free clean is ready on %1$s.",
  "Tu próxima limpieza gratis estará lista el %1$s.",
  "Deine nächste kostenlose Reinigung ist am %1$s bereit.",
  "Votre prochain nettoyage gratuit sera prêt le %1$s.",
  "Sua próxima limpeza grátis fica pronta em %1$s.")
T("help_switches_phone", "##SWITCHES\n[toggle] Built-In Apps: apps that were already on your device, like Chrome.\n[toggle] My Apps: apps you added to your device yourself.\nOne switch always stays on, so the list is never empty by mistake.", "##INTERRUPTORES\n[toggle] Apps del Sistema: apps que ya venían en el dispositivo, como Chrome.\n[toggle] Mis Apps: apps que pusiste tú en el dispositivo.\nUn interruptor siempre queda encendido, para que la lista nunca quede vacía por error.", "##SCHALTER\n[toggle] System-Apps: Apps, die schon auf dem Gerät waren, wie Chrome.\n[toggle] Meine Apps: Apps, die du selbst aufs Gerät geladen hast.\nEin Schalter bleibt immer an, damit die Liste nie aus Versehen leer ist.", "##INTERRUPTEURS\n[toggle] Applis Intégrées\u00A0: les applis déjà sur l'appareil, comme Chrome.\n[toggle] Mes Applis\u00A0: les applis que vous avez ajoutées vous-même.\nUn interrupteur reste toujours allumé, pour que la liste ne soit jamais vide par erreur.", "##CHAVES\n[toggle] Apps do Sistema: apps que já vieram no dispositivo, como o Chrome.\n[toggle] Meus Apps: apps que você mesmo colocou no dispositivo.\nUma chave sempre fica ligada, para a lista nunca ficar vazia sem querer.")
T("help_switches_tv", "##BUILT-IN APPS AND MY APPS\nTap a button next to Launched Apps to show or hide that kind of app. A lit button is on.\nBuilt-In Apps: apps that were already on your device, like Chrome.\nMy Apps: apps you added to your device yourself.\nOne button always stays on, so the list is never empty by mistake.", "##APPS DEL SISTEMA Y MIS APPS\nToca un botón junto a Apps Abiertas para mostrar u ocultar ese tipo de apps. Un botón iluminado está activado.\nApps del Sistema: apps que ya venían en el dispositivo, como Chrome.\nMis Apps: apps que pusiste tú en el dispositivo.\nUn botón siempre queda activado, para que la lista nunca quede vacía por error.", "##SYSTEM-APPS UND MEINE APPS\nTippe auf einen Knopf neben Gestartete Apps, um diese Art Apps zu zeigen oder auszublenden. Ein leuchtender Knopf ist an.\nSystem-Apps: Apps, die schon auf dem Gerät waren, wie Chrome.\nMeine Apps: Apps, die du selbst aufs Gerät geladen hast.\nEin Knopf bleibt immer an, damit die Liste nie aus Versehen leer ist.", "##APPLIS INTÉGRÉES ET MES APPLIS\nTouchez un bouton à côté de Applis Lancées pour afficher ou masquer ce type d'applis. Un bouton allumé est activé.\nApplis Intégrées\u00A0: les applis déjà sur l'appareil, comme Chrome.\nMes Applis\u00A0: les applis que vous avez ajoutées vous-même.\nUn bouton reste toujours allumé, pour que la liste ne soit jamais vide par erreur.", "##APPS DO SISTEMA E MEUS APPS\nToque num botão ao lado de Apps Abertos para mostrar ou esconder esse tipo de app. Um botão aceso está ligado.\nApps do Sistema: apps que já vieram no dispositivo, como o Chrome.\nMeus Apps: apps que você mesmo colocou no dispositivo.\nUm botão sempre fica ligado, para a lista nunca ficar vazia sem querer.")
T("help_free_days", "Free: you get one [closeall] every %1$d days.", "Gratis: tienes un [closeall] cada %1$d días.", "Gratis: Du bekommst alle %1$d Tage ein [closeall].", "Gratuit\u00A0: vous avez un [closeall] tous les %1$d jours.", "Grátis: você ganha um [closeall] a cada %1$d dias.")
T("help_free_tv", "Free: you get %1$d free [closeall] in total. After that, [closeall] needs {Pro}.", "Gratis: tienes %1$d [closeall] gratis en total. Después, [closeall] necesita {Pro}.", "Gratis: Du bekommst insgesamt %1$d kostenlose [closeall]. Danach braucht [closeall] {Pro}.", "Gratuit\u00A0: vous avez %1$d [closeall] gratuits au total. Ensuite, [closeall] demande {Pro}.", "Grátis: você ganha %1$d [closeall] grátis no total. Depois disso, [closeall] precisa do {Pro}.")
T("free_closeall_left",
  "Free cleans left: %1$d",
  "Limpiezas gratis restantes: %1$d",
  "Verbleibende kostenlose Reinigungen: %1$d",
  "Nettoyages gratuits restants : %1$d",
  "Limpezas grátis restantes: %1$d")
T("free_closeall_used_up",
  "You've used your %1$d free cleans. Get Pro to keep using App Closer.",
  "Has usado tus %1$d limpiezas gratis. Consigue Pro para seguir usando App Closer.",
  "Du hast deine %1$d kostenlosen Reinigungen verbraucht. Hol dir Pro, um App Closer weiter zu nutzen.",
  "Vous avez utilisé vos %1$d nettoyages gratuits. Passez à Pro pour continuer à utiliser App Closer.",
  "Você usou suas %1$d limpezas grátis. Assine o Pro para continuar usando o App Closer.")
T("pro_only_pill", "Pro only", "Solo Pro", "Nur Pro", "Pro uniquement", "Só Pro")
T("free_again_in", "Free again in %1$s", "Gratis otra vez en %1$s", "Wieder gratis in %1$s", "Gratuit dans %1$s", "Grátis de novo em %1$s")
T("time_dh", "%1$dd %2$dh", "%1$dd %2$dh", "%1$dT %2$dStd", "%1$dj %2$dh", "%1$dd %2$dh")
T("time_hm", "%1$dh %2$dm", "%1$dh %2$dmin", "%1$dStd %2$dMin", "%1$dh %2$dmin", "%1$dh %2$dmin")
T("time_m", "%1$dm", "%1$d min", "%1$d Min", "%1$d min", "%1$d min")
T("tap_nudge_title", "That's a lot of tapping!", "¡Eso son muchos toques!", "Ganz schön viel Tippen!", "Ça fait beaucoup d'appuis\u00A0!", "Isso é muito toque!")
T("tap_nudge_msg", "You've closed %1$d apps one at a time. That's %2$d taps.\n\nWith [lock]\u00A0{Pro}, [closeall] closes and cleans them all in 1 tap, as often as you like.", "Has cerrado %1$d apps una a una. Eso son %2$d toques.\n\nCon [lock]\u00A0{Pro}, [closeall] las cierra y limpia todas con 1 toque, todas las veces que quieras.", "Du hast %1$d Apps einzeln geschlossen. Das sind %2$d Tipps.\n\nMit [lock]\u00A0{Pro} schließt und säubert [closeall] alle mit 1 Tipp, so oft du willst.", "Vous avez fermé %1$d applis une par une. Ça fait %2$d appuis.\n\nAvec [lock]\u00A0{Pro}, [closeall] les ferme et les nettoie toutes en 1 appui, autant que vous voulez.", "Você fechou %1$d apps um por um. Isso dá %2$d toques.\n\nCom [lock]\u00A0{Pro}, o [closeall] fecha e limpa todos com 1 toque, quantas vezes quiser.")
T("quick_close_pro_only", "Quick Close from the pull-down panel and the icon shortcut is part of Pro.", "Cierre rápido desde el panel desplegable y el atajo del icono son parte de Pro.", "Schnell schließen im Schnellmenü und über das App-Symbol gehört zu Pro.", "La fermeture rapide depuis le volet et le raccourci de l'icône font partie de Pro.", "Fechar rápido pelo painel e pelo atalho do ícone faz parte do Pro.")
T("launch_price_normally", "LAUNCH PRICE \u00b7 normally %1$s", "PRECIO DE LANZAMIENTO \u00b7 normalmente %1$s", "EINFÜHRUNGSPREIS \u00b7 sonst %1$s", "PRIX DE LANCEMENT \u00b7 normalement %1$s", "PREÇO DE LANÇAMENTO \u00b7 normalmente %1$s")
T("downloads_button", "Downloads", "Descargas", "Downloads", "Téléchargements", "Downloads")
T("no_file_picker", "This device doesn't have Android's file picker, so App Closer can't open Downloads here. A file manager app from the Play Store can delete them instead.", "Este dispositivo no tiene el selector de archivos de Android, así que App Closer no puede abrir Descargas aquí. Una app de gestión de archivos de Play Store puede borrarlos.", "Dieses Gerät hat die Android-Dateiauswahl nicht, daher kann App Closer Downloads hier nicht öffnen. Eine Dateimanager-App aus dem Play Store kann sie löschen.", "Cet appareil n'a pas le sélecteur de fichiers d'Android, App Closer ne peut donc pas ouvrir les Téléchargements ici. Une appli de gestion de fichiers du Play Store peut les supprimer.", "Este dispositivo não tem o seletor de arquivos do Android, então o App Closer não consegue abrir Downloads aqui. Um app gerenciador de arquivos da Play Store pode apagá-los.")
T("delete_files_msg", "%1$s\n\nTotal: %2$s\n\nThey'll be gone for good.", "%1$s\n\nTotal: %2$s\n\nSe borrarán para siempre.", "%1$s\n\nGesamt: %2$s\n\nSie sind dann endgültig weg.", "%1$s\n\nTotal\u00A0: %2$s\n\nIls seront supprimés définitivement.", "%1$s\n\nTotal: %2$s\n\nEles serão apagados para sempre.")
T("and_n_more", "…and %1$d more", "…y %1$d más", "…und %1$d weitere", "…et %1$d de plus", "…e mais %1$d")
T("btn_delete", "Delete", "Borrar", "Löschen", "Supprimer", "Apagar")
T("deleted_all_files", "Deleted %1$d · %2$s freed", "Borrados %1$d · %2$s liberados", "%1$d gelöscht · %2$s frei", "%1$d supprimés · %2$s libérés", "%1$d apagados · %2$s liberados")
T("deleted_some_files", "Deleted %1$d of %2$d · %3$s freed. Some files can't be deleted from here.", "Borrados %1$d de %2$d · %3$s liberados. Algunos archivos no se pueden borrar desde aquí.", "%1$d von %2$d gelöscht · %3$s frei. Manche Dateien lassen sich hier nicht löschen.", "%1$d sur %2$d supprimés · %3$s libérés. Certains fichiers ne peuvent pas être supprimés d'ici.", "%1$d de %2$d apagados · %3$s liberados. Alguns arquivos não podem ser apagados daqui.")
T("closed_with", "You've closed %1$s with App Closer.", "Has cerrado %1$s con App Closer.", "Du hast mit App Closer %1$s geschlossen.", "Vous avez fermé %1$s avec App Closer.", "Você já fechou %1$s com o App Closer.")
T("get_pro_for", "GET PRO FOR %1$s \u00b7 ONE-OFF", "CONSIGUE PRO POR %1$s \u00b7 PAGO ÚNICO", "PRO FÜR %1$s \u00b7 EINMALIG", "PRO POUR %1$s \u00b7 PAIEMENT UNIQUE", "PRO POR %1$s \u00b7 PAGAMENTO ÚNICO")
T("get_pro_oneoff", "GET PRO \u00b7 ONE-OFF", "CONSIGUE PRO \u00b7 PAGO ÚNICO", "PRO HOLEN \u00b7 EINMALIG", "PASSER À PRO \u00b7 PAIEMENT UNIQUE", "OBTER PRO \u00b7 PAGAMENTO ÚNICO")
T("checking_play", "Checking Google Play\u2026", "Comprobando Google Play\u2026", "Google Play wird geprüft\u2026", "Vérification de Google Play\u2026", "Verificando o Google Play\u2026")
T("no_purchase", "No purchase found on this Google account", "No hay ninguna compra en esta cuenta de Google", "Kein Kauf in diesem Google-Konto gefunden", "Aucun achat trouvé sur ce compte Google", "Nenhuma compra encontrada nesta conta do Google")
T("unlock_features",
  "✓  Unlimited cleans\n✓  One-tap Stop it auto-starting\n✓  Quick Close from the pull-down panel and the icon\n🐏  Characters and themes (coming soon)\n✓  Home-screen widget (coming soon)\n✓  Battery extras (coming soon)\n✓  No ads\n✓  Works on phones, tablets and Google TV\n✓  One payment. No subscription",
  "✓  Limpiezas ilimitadas\n✓  Evitar que se inicie solo con un toque\n✓  Cierre rápido desde el panel y el icono\n🐏  Personajes y temas (muy pronto)\n✓  Widget para la pantalla de inicio (muy pronto)\n✓  Extras de batería (muy pronto)\n✓  Sin anuncios\n✓  Funciona en móviles, tablets y Google TV\n✓  Un solo pago. Sin suscripción",
  "✓  Unbegrenzte Reinigungen\n✓  Autostart stoppen mit einem Tipp\n✓  Schnell schließen über Schnellmenü und Symbol\n🐏  Figuren und Designs (bald)\n✓  Startbildschirm-Widget (bald)\n✓  Akku-Extras (bald)\n✓  Keine Werbung\n✓  Läuft auf Handys, Tablets und Google TV\n✓  Einmal zahlen. Kein Abo",
  "✓  Nettoyages illimités\n✓  Empêcher le démarrage auto en un appui\n✓  Fermeture rapide depuis le volet et l'icône\n🐏  Personnages et thèmes (bientôt)\n✓  Widget d'écran d'accueil (bientôt)\n✓  Extras batterie (bientôt)\n✓  Sans pub\n✓  Fonctionne sur téléphones, tablettes et Google TV\n✓  Un seul paiement. Sans abonnement",
  "✓  Limpezas ilimitadas\n✓  Impedir início automático com um toque\n✓  Fechar rápido pelo painel e pelo ícone\n🐏  Personagens e temas (em breve)\n✓  Widget para a tela inicial (em breve)\n✓  Extras de bateria (em breve)\n✓  Sem anúncios\n✓  Funciona em celulares, tablets e Google TV\n✓  Um só pagamento. Sem assinatura")
T("free_forever", "Free forever: the RAM panel and closing apps one at a time with \u2715.", "Gratis para siempre: el panel de RAM y cerrar apps de una en una con \u2715.", "Für immer gratis: die RAM-Anzeige und Apps einzeln mit \u2715 schließen.", "Gratuit pour toujours\u00A0: le panneau RAM et la fermeture des applis une à une avec \u2715.", "Grátis para sempre: o painel de RAM e fechar apps um por vez com \u2715.")
T("restore_purchase", "Already bought it? Restore", "¿Ya lo compraste? Restaurar", "Schon gekauft? Wiederherstellen", "Déjà acheté\u00A0? Restaurer", "Já comprou? Restaurar")
T("app_closer_ram", "App Closer ram", "Carnero de App Closer", "App-Closer-Widder", "Bélier d'App Closer", "Carneiro do App Closer")
T("unlocked_test", "Unlocked (test mode)", "Desbloqueado (modo de prueba)", "Freigeschaltet (Testmodus)", "Débloqué (mode test)", "Desbloqueado (modo de teste)")
T("locked_test", "Locked: paywall test mode. Tap 7 times again to unlock.", "Bloqueado: modo de prueba del pago. Toca 7 veces otra vez para desbloquear.", "Gesperrt: Bezahl-Testmodus. Tippe nochmal 7-mal zum Freischalten.", "Verrouillé\u00A0: mode test du paiement. Appuyez encore 7 fois pour débloquer.", "Bloqueado: modo de teste do pagamento. Toque 7 vezes de novo para desbloquear.")
T("play_not_responding", "Google Play isn't responding. Check your connection and try again.", "Google Play no responde. Revisa tu conexión e inténtalo de nuevo.", "Google Play antwortet nicht. Prüfe deine Verbindung und versuch es nochmal.", "Google Play ne répond pas. Vérifiez votre connexion et réessayez.", "O Google Play não está respondendo. Confira sua conexão e tente de novo.")
T("buy_needs_play", "Buying works once App Closer is installed from the Play Store.", "La compra funciona cuando App Closer se instala desde Play Store.", "Kaufen geht, sobald App Closer aus dem Play Store installiert ist.", "L'achat fonctionne une fois App Closer installé depuis le Play Store.", "A compra funciona quando o App Closer é instalado pela Play Store.")
T("couldnt_open_play", "Couldn't open Google Play (%1$s).", "No se pudo abrir Google Play (%1$s).", "Google Play ließ sich nicht öffnen (%1$s).", "Impossible d'ouvrir Google Play (%1$s).", "Não foi possível abrir o Google Play (%1$s).")

# ---------- plurals ----------
PL("delete_n_files", ("Delete %d file?", "Delete %d files?"),
   ("¿Borrar %d archivo?", "¿Borrar %d archivos?"),
   ("%d Datei löschen?", "%d Dateien löschen?"),
   ("Supprimer %d fichier\u00A0?", "Supprimer %d fichiers\u00A0?"),
   ("Apagar %d arquivo?", "Apagar %d arquivos?"))
PL("cleared_cache_of_n", ("Cleared the cache of %d app", "Cleared the cache of %d apps"),
   ("Caché borrada de %d app", "Caché borrada de %d apps"),
   ("Cache von %d App geleert", "Cache von %d Apps geleert"),
   ("Cache vidé pour %d appli", "Cache vidé pour %d applis"),
   ("Cache limpo de %d app", "Cache limpo de %d apps"))
PL("couldnt_close_n", ("%d app couldn't be closed", "%d apps couldn't be closed"),
   ("%d app no se pudo cerrar", "%d apps no se pudieron cerrar"),
   ("%d App konnte nicht geschlossen werden", "%d Apps konnten nicht geschlossen werden"),
   ("%d appli n'a pas pu être fermée", "%d applis n'ont pas pu être fermées"),
   ("%d app não pôde ser fechado", "%d apps não puderam ser fechados"))
PL("apps_closed_n", ("%d app closed", "%d apps closed"),
   ("%d app cerrada", "%d apps cerradas"),
   ("%d App geschlossen", "%d Apps geschlossen"),
   ("%d appli fermée", "%d applis fermées"),
   ("%d app fechado", "%d apps fechados"))
PL("apps_n", ("%d app", "%d apps"), ("%d app", "%d apps"), ("%d App", "%d Apps"), ("%d appli", "%d applis"), ("%d app", "%d apps"))

# ---------- old test copy (setup) ----------
T("old_version_title",
  "Remove the old App Closer first",
  "Quita primero el App Closer antiguo",
  "Zuerst das alte App Closer entfernen",
  "Supprimez d'abord l'ancien App Closer",
  "Remova primeiro o App Closer antigo")
T("old_version_msg",
  "An older test copy of App Closer is still installed. Android shows both as \"App Closer\" in Accessibility, so the switch can end up turned on for the old one and setup goes round in circles.\n\nUninstall the old copy (press Uninstall on the next screen), then come back and do Initial Setup again.",
  "Todavía hay instalada una copia de prueba antigua de App Closer. Android muestra las dos como \"App Closer\" en Accesibilidad, así que el interruptor puede activarse para la antigua y la configuración se queda dando vueltas.\n\nDesinstala la copia antigua (pulsa Desinstalar en la siguiente pantalla), luego vuelve y haz de nuevo la configuración inicial.",
  "Eine ältere Testversion von App Closer ist noch installiert. Android zeigt beide unter Bedienungshilfen als \"App Closer\" an, daher wird der Schalter evtl. für die alte eingeschaltet und die Einrichtung dreht sich im Kreis.\n\nDeinstalliere die alte Version (auf dem nächsten Bildschirm auf Deinstallieren tippen), komm dann zurück und führe die Ersteinrichtung erneut durch.",
  "Une ancienne copie de test d'App Closer est encore installée. Android affiche les deux sous le nom \"App Closer\" dans Accessibilité, donc l'interrupteur peut être activé pour l'ancienne et la configuration tourne en rond.\n\nDésinstallez l'ancienne copie (appuyez sur Désinstaller sur l'écran suivant), puis revenez et refaites la configuration initiale.",
  "Uma cópia de teste antiga do App Closer ainda está instalada. O Android mostra as duas como \"App Closer\" em Acessibilidade, então a chave pode ser ligada na antiga e a configuração fica rodando em círculos.\n\nDesinstale a cópia antiga (toque em Desinstalar na próxima tela), depois volte e faça a configuração inicial de novo.")
T("old_version_button",
  "Uninstall old copy",
  "Desinstalar copia antigua",
  "Alte Version deinstallieren",
  "Désinstaller l'ancienne copie",
  "Desinstalar cópia antiga")

# ---------- Indonesian (17 Dec 2026): its words live in catalog_id.py ----------
from catalog_id import ID, ID_PLURALS
for _k in S:
    assert _k in ID, f"catalog_id.py is missing {_k}"
    S[_k]['id'] = ID[_k].replace('[lock] {', '[lock]' + NB + '{')
for _k in P:
    assert _k in ID_PLURALS, f"catalog_id.py is missing plural {_k}"
    P[_k]['id'] = (ID_PLURALS[_k], ID_PLURALS[_k])
