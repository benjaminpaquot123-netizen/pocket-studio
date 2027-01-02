# Relecture neuve : lot S0 v37 (banc-instables-v37)

Relu : 51cd77888

Relecteur : sous-agent neuf, n'a pas écrit le code. Diff relu : `git diff origin/ccr-80af1a1b-mn0wec 51cd77888`.

- Périmètre : 3 fichiers (LiveSongRecorder.kt du banc de tests, INSTABLES.md, rapport du lot) ; rien sous `app/src/main`.
- Sens de `BenchPristine.uncaughtError` (BenchPristine.kt:232-243) : vide la file des exceptions non attrapées (remplie par `watchUncaught`, branché par `StrictTestApplication.beforeTest`), rend `null` si rien, sinon une AssertionError nommée avec chaque exception en « suppressed ». L'appel après chaque chanson est donc correct : rien attrapé = aucun effet, sinon rouge au nom du style.
- `failOnUncaught` écrit le message et la pile complète de chaque exception, puis relance l'erreur : le rouge reste un rouge (même verdict qu'avant, plus tôt et mieux nommé) ; le test n'est pas adouci. L'écriture du fichier est sous `runCatching` : un disque capricieux ne masque pas l'erreur.
- Chemin : `out` vaut `$OUT/cmds` (live-bench.sh:65), donc `out.parentFile/log/uncaught.txt` = `$OUT/log/uncaught.txt` ; en cas d'échec de Gradle, le script sort avant `rm -rf "$OUT/log"` (live-bench.sh:66 puis 71), et l'artefact `live-bench` (ci.yml, `if: always()`) emporte `build/live-bench/log/`. Le commentaire du code dit vrai.
- Le second `idle()` du looper après `store.clear()` laisse les coroutines annulées finir avant la vérification ; il ne change rien au son enregistré (le `.pslive` est déjà écrit).
- Vérification finale « at the end of the recording » placée dans le `try`, avant le `finally` qui remet `NativeEngine.sink` : rien ne reste branché.
- Aucun `@Ignore`, aucune relance, aucun test sauté, aucun délai allongé dans le diff.
- Aucun secret, aucun audio, aucun nom de pack ou de vendeur dans le diff.
- Docs : les deux lignes d'INSTABLES.md et le rapport disent la même chose que le code (vérif après le nettoyage de chaque chanson, style et pile dans OUT/log/uncaught.txt) ; compte « 39 passages » = 19 + 20, cohérent ; S0-1 noté « déjà fait » par 27fdbc07 avec ses boucles 20/20 en preuve, et S0-2 honnêtement « non reproduit », piste « non prouvée ».

Mineurs (notés, pas bloquants) :
- `appendText` : sur une machine locale, des échecs successifs empilent leurs textes dans le même uncaught.txt (le dossier n'est vidé qu'après un enregistrement réussi) ; sans effet en CI (dossier neuf à chaque job).
- La ligne « fichiers: » du rapport ne cite pas le rapport lui-même (banc-instables-v37-rapport.md).
- À la première chanson fautive, les styles suivants ne sont plus enregistrés (avant, le rouge tombait à la fin) : voulu pour nommer le style, à garder en tête en lisant un artefact incomplet.

Verdict : 0 bloquant, 0 grave
