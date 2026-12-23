relu : 7d2cf4e81d206a5afa25bde01873f044ea75b163

# Relecture neuve du lot C18T-80

Relecteur neuf, en lecture seule : ni test ni Gradle lancé. « Le test échouerait » est donc jugé à la lecture. Lu : le code du lot (`git diff 917719d7a..7d2cf4e81`), le rapport, les décisions, les résultats des tests. RVM = `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`.

## Par défaut
Les quinze phrases sont tenues ; pour chacune, le test nommé existe et échouerait sans la correction.
- C18-rythme-27 : tenu, RVM:10782 et 11521.
- C18-rythme-450 : tenu, RVM:10094 et 10139, d'accord avec `setSlotOffset` (4600).
- C18-rythme-26 : tenu, RVM:10253 et `DrumPattern.withCaptured` (`PlayedMemory.kt`).
- C18-rythme-35 : tenu, RVM:5891-5913.
- C18-rythme-87 : tenu, RVM:10509-10510.
- C18-rythme-234 : tenu, RVM:6651-6659.
- C18-rythme-266 : tenu, RVM:9965 et 9999.
- C18-rythme-268 : tenu, RVM:10157, 10200 et 10317.
- C18-rythme-269 : tenu, RVM:10311 et 1216.
- C18-rythme-421 : tenu, RVM:10258, 10486 et 10879.
- C18-rythme-33 : tenu, RVM:10226.
- C18-rythme-76 : tenu, RVM:3895.
- C18-rythme-235 : tenu, RVM:10539.
- C18-rythme-334 : tenu, RVM:1305 et 11955.
- S19 : tenu, RVM:6458 ; `History.kt:128-129` ne crée pas d'étape vide.

## Constats
1. Gêne, neuf, prouvé par lecture (RVM:11955, 11981, 1305, 10539) : piste ajoutée, jouée sans enregistrer, puis ↶ et ↷ : la piste revient, « Garder » n'a plus ce qui y a été joué. Rien d'écrit n'est perdu.
2. Gêne, d'avant le lot, prouvé par lecture (RVM:10317-10324) : page des touches quittée touche tenue, sans enregistrer : la note gardée dure jusqu'à « Garder ».
3. Détail, neuf, plausible (RVM:10530) : une autre piste rendue au même numéro par ↶ ou une version remise n'est pas vue comme partie.
4. Détail, changé par le lot, prouvé par lecture (RVM:10486) : rejouer un coup déjà là avec une autre force dit « n'a ajouté aucun coup », sans carte ; ↶ marche.
5. Détail, d'avant le lot, prouvé par lecture (RVM:6461) : « Prise trop courte : rien n'a été écrit » s'affiche même quand des notes ont été écrites.

Un sixième point (note coupée en quittant la page) est retiré : `Engine.cpp:522-523` coupe bien toutes les pistes.
Contrôlés sans défaut : l'ordre `synthAllOff` puis arrêt de prise à la mise en arrière-plan, la rotation, ↶ et ↷ refusés pendant une prise, la piste 0 jamais oubliée, `@Synchronized wallClock`.

## Rapport et décisions
Vrais sur tout ce qui a pu être contrôlé ; les constats 1 à 5 y sont dans « Restes mineurs ». Non contrôlés : le détail du conflit de fusion de C18T-40, C18-remix-52 chez C18T-35, la nature des 139 tests sautés, le self-test et le pré-vol (joués après le rapport).

Verdict : 0 bloquant, 0 grave
