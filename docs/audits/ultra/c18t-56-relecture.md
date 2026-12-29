# Relecture C18T-56
relu : dc6e596eedcefb1109cb84dbcbaddccb50bd1a96

Méthode : lecture du diff `f9498676f..dc6e596eed` hors docs (33 fichiers), du code autour, du rapport, des décisions et du siège n56c. Aucun test lancé : les chiffres de tests du rapport ne sont pas revérifiés. « Lu » veut dire prouvé par la lecture du code, pas joué. Chemins courts : `app/…` = `app/src/main/java/com/pocketstudio/app/…`, `model/…` = `project-model/src/main/kotlin/com/pocketstudio/model/…`.

## Constats

1. **Mineur (lu), V1-022 en Pro : un chapitre jamais ouvert peut encore sauter son exemple.** « Commencé » veut dire « une étape cochée » (`app/tuto/TutoController.kt:481`). Or `check()` coche aussi les étapes des autres chapitres que le morceau remplit déjà (`TutoController.kt`, filtre sur `u.chapters.flatMap { it.steps }`). Un tel chapitre, jamais ouvert, s'ouvre en Pro après son exemple, compté comme réglé. Avant le lot, il s'ouvrait à l'étape 1. L'exemple reste à un « Précédent ». `C18t56ChapitreTest#unChapitreJamaisCommenceSOuvreSurSonExemple` ne joue que le morceau vide ; le rapport et la décision (« jamais commencé s'ouvre à son début, en Pro aussi ») sont donc trop larges.
2. **Mineur (lu), 303 : « Annuler » peut laisser l'étape faite.** Si l'utilisateur avait déjà sa propre ligne (au moins trois cases différentes), que le tuto écrit la sienne et coche l'étape, puis qu'il touche « Annuler », sa ligne revient et `acidIsAnother` (`model/tuto/TutoChecks.kt:1574`) empêche de décocher (`TutoController.kt:1470`). Avant, l'étape redevenait à faire. Conséquence voulue de la règle, mais ce chemin n'est ni testé ni dit.
3. **Mineur (lu, déclaré), 303 à plusieurs parties.** `acidIsAnother` regarde toutes les parties : vider la ligne demandée ne remet pas l'étape à faire si une autre partie a sa propre ligne. Dit au rapport et dans les décisions.
4. **Mineur (lu, déclaré en partie), V1-055.** `packs.message` est celui de toute la bibliothèque (`app/ui/AppRoot.kt`, `realInstrumentsUi`) : il peut parler d'un autre pack au-dessus de « Télécharger … ». Non dit au rapport : le même changement passe aussi `list` et `retry`, donc sans catalogue les tuiles disent « Connexion internet nécessaire » avec « Réessayer », au lieu de « Bientôt disponible » (`app/instruments/RealInstruments.kt:217-236`). C'est mieux, mais c'est un changement visible sans test du lot.
5. **Mineur, tests plus courts que leur phrase.**
   - `C18t56GuideTest` : les deux tests « le dit » acceptent n'importe quel message ; la phrase neuve n'est pas vérifiée.
   - `C18t56ReprendreTest` : ne prouve ni l'absence de « Continuer » sans rien de commencé, ni la reprise à une étape plus loin (déclaré).
   - `C18t56GrandTexteTest` : prouve les deux rangées entières, sur le seul kick techno, en français, en Facile ; si la consigne est coupée, il demande seulement un moyen de lire la suite (déclaré).
   - C18-rythme-327 : aucun test propre (déclaré).

## Défauts, un par un

- C18-tuto-08 : tenu. `foldForScreen` ne marque pas un pli du doigt ; l'étape suivante s'ouvre dépliée après « Étape suivante », limite dite.
- C18-tuto-05 : tenu. Un choix dont l'attente est arrêtée le dit (`app/guide/GuideViewModel.kt:292-297`) ; une mesure ratée ou dépassée le disait déjà (`measureNow`) ; l'écoute du Guide seul reste muette.
- V1-116 : tenu, tuto ouvert. « Enregistrer autrement… » et « Autres fichiers » gardent le niveau.
- V1-022 : tenu pour un chapitre commencé ou fini ; réserve 1 pour un chapitre neuf en Pro.
- V1-055 : tenu ; réserve 4.
- AIL-21 : tenu. `PadLiveController.space` fait ce que fait ▶ quand Pad Live est montré, comme avant ailleurs.
- V1-050 : tenu à la lecture (`AppRoot.kt:2369`) ; preuve partielle, réserve 5.
- V1-117, V1-115 : tenus. Mémoire et « partagé vide » enregistrés avec la progression ; les deux champs ont une valeur par défaut, une ancienne progression s'ouvre donc comme avant (`model/tuto/TutoCourse.kt`, `decode`). Redater la carte se fait sans étape d'annulation (`editQuietly`).
- V1-129 : tenu pour les deux rangées à 200 % ; la consigne se lit par « Lire la suite ».
- C18-rythme-327 : tenu à la lecture. Le refus passe avant la demande du micro (`AppRoot.kt:4558`).

## Soupçons écartés

- Revenir sur l'étape de la 303 avec une autre ligne ne la décoche pas (`TutoPlay.undone` ne lit pas la ligne) ; changer de niveau non plus (`atLevel` : cette étape n'a ni longueur ni coup doux).
- Un choix de mode est consommé une fois (`TutoFollowsMode`) : ouvrir un projet ne change pas le niveau.

## Rapport, traductions, règles

- Rapport et décisions : exacts pour ce que j'ai pu lire, sauf les points 1, 2 et 4. Rien hors de `docs/` ne change entre f922413f et le commit relu. Le siège n56c dit bien 10 chapitres sur 10, 0 bloqué, 0 grave neuf. Le rouge « hérité » `I18nCatalogTest#noTranslationIsLeftUnused` n'a pas été rejoué ; la clé du lot, elle, est utilisée.
- Traductions : une clé neuve, présente dans les 14 catalogues, sans emplacement à perdre ; aucune clé retirée ; sens correct.
- Règles : aucun audio, secret ou nom de modèle trouvé dans le diff ; aucun test sauté, aucun ancien test modifié.

Verdict : 0 bloquant, 0 grave
