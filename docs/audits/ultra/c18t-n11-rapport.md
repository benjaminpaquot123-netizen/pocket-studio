# C18T-N11 : le tuto accepte ce qu'il demande (rapport)

Base : `eq/c18t-29` 77ed28e5. Branche : `eq/c18t-n11`. Code final : 5501010f. Choix et retours arrière : `docs/decisions/c18t-n11.md`.

tests: *C18tN11AcidTest *C18tN11MotsTest *C18tN11GrandTexteTest *C18tN11MesureTest *C18tN11PadsPartagesTest *TutoJourneyPart*
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11AcidTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11GrandTexteTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11MesureTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11MotsTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11PadsPartagesTest.kt app/src/test/java/com/pocketstudio/app/tuto/TutoJourneyTest.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/resources/i18n/ar/c18t_29.json project-model/src/main/resources/i18n/de/c18t_29.json project-model/src/main/resources/i18n/en/c18t_29.json project-model/src/main/resources/i18n/es/c18t_29.json project-model/src/main/resources/i18n/hi/c18t_29.json project-model/src/main/resources/i18n/id/c18t_29.json project-model/src/main/resources/i18n/it/c18t_29.json project-model/src/main/resources/i18n/ja/c18t_29.json project-model/src/main/resources/i18n/ko/c18t_29.json project-model/src/main/resources/i18n/nl/c18t_29.json project-model/src/main/resources/i18n/pl/c18t_29.json project-model/src/main/resources/i18n/pt-BR/c18t_29.json project-model/src/main/resources/i18n/tr/c18t_29.json project-model/src/main/resources/i18n/zh-CN/c18t_29.json project-model/src/main/resources/tutos/acid_house.json project-model/src/test/kotlin/com/pocketstudio/model/tuto/C18tN11ModeleTest.kt project-model/src/test/kotlin/com/pocketstudio/model/tuto/C18tN11PadsTest.kt 

controle: n11 | code testé: 5501010f0936ab0dc505f059a8c734916b207ff3 | bloqués: 0 | graves neufs: 0

Un débutant neuf (sous-agent, sans lire le code) a joué acid_house en Facile, en français, sur téléphone : 9 chapitres finis sur 9, 131 gestes. Les phrases 1, 2 et 3 sont constatées « corrigé » (écrans 12, 26 et 33). Les autres points sont « tentés ». Limite : il a parfois envoyé plusieurs gestes en un seul appel (7 au plus), sans regarder entre deux ; le siège ne couvre ni le Pro ni les autres cours.

## Défauts

corrige: N11-1 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11ModeleTest, et le siège n11 refait le geste
corrige: N11-2 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11AcidTest, et le siège n11 refait le geste
corrige: N11-3 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11AcidTest, et le siège n11 refait le geste
corrige: AIL-36 | gravité: moyen
corrige: V1-117 | gravité: moyen
corrige: V1-115 | gravité: moyen
corrige: V1-021 | gravité: moyen
corrige: N11-5 | gravité: mineur

1. N11-1, « Le chapitre 1 demande un tempo et valide ce tempo-là. » La recette attend 130, la phrase disait 120 : la phrase dit maintenant 130, dans les 14 langues. Les 37 styles sont vérifiés de la même façon : seul acid_house se contredisait (C18tN11ModeleTest).
2. N11-2, « Ce que Montre-moi pose reste posé et valide l'étape. » Origine : pas le lot 48. `showMe` remettait toujours le projet comme avant, exprès, depuis le 2026-10-28.
3. N11-3, « La ligne écrite par le bouton que le tuto entoure valide l'étape. » Origine : pas le lot 48, qui a seulement déplacé le bouton. Ce bouton invente une ligne au hasard ; pendant l'étape il écrit maintenant celle du tuto.
4. AIL-36, en partie. Dans le tuto, le basson n'est plus une basse ni le contrebasson un contre-chant (C18tN11PadsTest#leBassonNEstPasLaBasse), pour les noms français et anglais. La tête 53a01c83 du lot N5 se fusionne avec des conflits hors de mes fichiers (MidiViewModel.kt, SimpleMix.kt, PadLiveScreen.kt, TrackRoles.kt) : fusion abandonnée. Restent les noms des autres langues (Fagott, fagotto, ファゴット, 바순, 巴松, बैसून, باصون), que `TrackRoles` du lot N5 connaît.
5. N11-5, mineurs du lot 53 : l'avertissement revient après une retouche, même panneau replié ; il suit la langue ; une partie en trop sans nom est annoncée. Tests trop courts complétés : V1-129 et V1-258, tous deux « en partie », voir plus bas.
6. V1-117 et V1-115 : les cinq cas de pads et le partage d'un morceau vide.
7. V1-021 : « Tous doux » valide l'étape même si un contretemps était déjà doux (C18tN11PadsTest#tousDouxValideMemeAvecUnContretempsDejaDoux).

Déjà fait : aucun point entier. Les tests `control_…` sont des témoins, verts par nature.

## Chemins

chemin: 303, « Montre-moi » (Facile et Pro) | test: C18tN11AcidTest#ceQueMontreMoiPoseRestePoseEtValideLEtape
chemin: 303, « Montre-moi » arrêté en route | test: C18tN11AcidTest#control_arreterEnRouteRemetCommeAvant
chemin: 303, « Écris-moi une ligne » pendant l'étape, Facile | test: C18tN11AcidTest#leBoutonEntoureEcritLaLigneDemandee
chemin: 303, « Écris-moi une ligne » pendant l'étape, Pro | test: C18tN11AcidTest#leBoutonEntoureEcritLaLigneDemandeeEnPro
chemin: 303, le même bouton sans tuto | test: C18tN11AcidTest#control_sansTutoLeBoutonInvente
chemin: panneau, « Suivant » après une retouche | test: C18tN11MotsTest#unPasRetoucheEstAnnonceUneSecondeFois
chemin: panneau replié, retouche, puis « Suivant » | test: C18tN11MotsTest#unPasRetoucheApresAvoirPlieLePanneauEstAnnonceEncore
chemin: panneau, langue changée pendant l'avertissement | test: C18tN11MotsTest#lAvertissementSuitLaLangue
chemin: panneau, partie en trop sans nom | test: C18tN11MotsTest#unePartieEnTropSansNomEstAnnoncee
chemin: grille de batterie à 200 % de taille de texte | test: C18tN11GrandTexteTest#a200PourCentLesCasesRestentEtLaSuiteSeLit
chemin: Notes, la mesure nommée par la ligne du tuto | test: C18tN11MesureTest#laMesureNommeeEstCelleDeLaNote
chemin: grille de batterie, congas passées puis doublées | test: C18tN11PadsPartagesTest#lesCongasPasseesPuisDoubleesNeSontPasLeBois
chemin: la même, après un changement de niveau | test: C18tN11PadsPartagesTest#changerDeNiveauGardeLesCongasALeurPlace
chemin: grille de batterie, bois coché puis effacé | test: C18tN11PadsPartagesTest#leBoisEffaceLaisseSonPadAuxCongas
chemin: la même, bois remis par « Annuler » | test: C18tN11PadsPartagesTest#control_leBoisRemisParAnnulerResteLeBois
chemin: grille de batterie, bois sans congas | test: C18tN11PadsPartagesTest#control_leBoisSansCongasCompte
chemin: Partager, morceau vide partagé puis un coup | test: C18tN11PadsPartagesTest#lePartageDUnMorceauVideNeCompteJamais
chemin: Partager, partage d'avant le tuto | test: C18tN11PadsPartagesTest#lePartageDAvantLeTutoNeComptePasNonPlus

Dans `project-model` : C18tN11ModeleTest (tempo des 37 styles) ; C18tN11PadsTest (basson, « Tous doux », bois sur un pad de secours, shaker à demi effacé, ligne incomplète).

## Test ancien remplacé

`TutoJourneyTest` (parcours des cours, étapes `notes:acid` seulement) exigeait que « Montre-moi » n'écrive rien et ne coche rien : c'était le défaut 2. Il exige maintenant l'étape cochée, un seul « Annuler » et la ligne en place. Toutes les autres étapes gardent l'ancienne exigence.

## En partie : lignes à changer hors de ma liste

- V1-258, `PianoRoll.kt` vers 2183-2187 : la ligne peut dire « mesure 2/8 » alors que la croix visible est en mesure 1. Ligne voulue : `(left.ifEmpty { strays }).firstOrNull { … }` à la place de `left.firstOrNull { … }`. Ni compilée ni testée.
- V1-129, `TutoPanel.kt:1114` et `:1117` (`bigWords`) : à 200 %, le panneau couvre environ 13 px des 37 du bas de la deuxième rangée. La première reste entière et la suite se lit.
- V1-117, `AppRoot.kt` vers 2559 (reste du lot 29) : les pointillés, et les croix « en trop », ne se redessinent pas à chaque coup ; les clés de `toErase` ne contiennent pas la mémoire du tuto.
- V1-115, `TutoCourse.kt` : « partagé vide » est oublié quand on ferme le tuto ; il faudrait un champ dans `TutoProgress`. Même chose pour la mémoire des pads.

## Preuves

- Rouge puis vert : 7f0ad5d6 et 2c666169 puis ef8f9338 ; afd8f4f9 puis 4564bce3 ; 3b6a8ccb puis 5501010f. 8111d2cc : le parcours, adapté.
- Une relecture à l'aveugle sur 8111d2cc : 0 bloquant, 0 grave, 3 moyens ; deux corrigés (rouge 3b6a8ccb), le troisième est la ligne `TutoCourse.kt` ci-dessus.
- `:project-model:test` entier : 2088 tests, 1 rouge (I18nCatalogTest, hérité), 1 sauté.
- `scripts/bench/selftest.sh` sur 5501010f : vert, 341 verts, 0 rouge, 0 en quarantaine, 108 sautés.
- garde-transverse sur 5501010f : 48 classes, 757 tests de l'appli, verte ; partie langues rouge pour le seul I18nCatalogTest (KoreanRegisterTest, 4 tests, est vert), d'où son code de sortie 1.
- Balayage complet du tuto sur 5501010f : **0 chapitre bloqué, 0 grave**. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe, comme à la base.
- Paquet `com.pocketstudio.app.tuto.*` entier sur 5501010f : 867 tests, 0 rouge, 86 sautés (sautés d'office hors de leur tour).

## Clés orphelines

- De ce lot, trois, dans `tuto_house.json` (14 langues, hors liste) : « À toi : règle le tempo sur 120 BPM. « Y aller » ouvre la fiche Tempo. », « À toi : règle le tempo sur 120 BPM, celui d'« Acid Tracks » de Phuture. » et « 96 mesures à 120 BPM, un peu plus de 3 minutes ; les vrais disques acid durent 8 à 12 minutes, sur la même idée. ».
- I18nCatalogTest#noTranslationIsLeftUnused, rouge hérité, passe donc de 12 à 15 clés.

## Restes

- Vus par le siège, non corrigés. Moyens : (1) un second appui sur « Écris-moi une ligne », le chapitre fini, invente une autre ligne : le chapitre n'est plus fait, avec un message obscur ; un appui de plus rend la ligne demandée (écran 40). (2) « Montre-moi » garde ce qu'il pose sur la 303 seulement ; ailleurs (Rim, Break) il remet comme avant, en le disant : règle voulue, mais le même bouton a deux effets.
- Mineurs du siège : le cadre jaune entoure toute la grille de la 303, pas le bouton, que la consigne ne nomme pas ; « Écouter mon morc… » coupé ; « Étape 1/1 · 1/2 » obscur ; « Je le fais » sans effet clair ; phrase « 909, 808… » répétée ; Break décrit sans basse alors qu'on y écoute la 303 ; grand vide dans un panneau.

- Aucun essai sur téléphone : tests JVM, moteur remplacé, plus le siège.
- Mémoire des pads : elle suit le numéro de la partie ; insérer, déplacer ou supprimer une partie la décale. Une étape reste cochée si une ligne identique est sur un autre pad libre. Une ligne réduite à un coup peut passer pour le début de l'autre. Lus dans le code par la relecture, pas constatés.
