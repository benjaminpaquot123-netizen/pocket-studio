# C18T-N11 : le tuto accepte ce qu'il demande (rapport)

Base : `eq/c18t-29` 77ed28e5. Branche : `eq/c18t-n11`. Code final : 84a0f366. Choix et retours arrière : `docs/decisions/c18t-n11.md`.

tests: *C18tN11AcidTest *C18tN11NoteEnTropTest *C18tN11MotsTest *C18tN11GrandTexteTest *C18tN11MesureTest *C18tN11PadsPartagesTest *TutoJourneyPart*
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11AcidTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11GrandTexteTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11MesureTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11MotsTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11NoteEnTropTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18tN11PadsPartagesTest.kt app/src/test/java/com/pocketstudio/app/tuto/TutoJourneyTest.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/resources/i18n/ar/c18t_29.json project-model/src/main/resources/i18n/de/c18t_29.json project-model/src/main/resources/i18n/en/c18t_29.json project-model/src/main/resources/i18n/es/c18t_29.json project-model/src/main/resources/i18n/hi/c18t_29.json project-model/src/main/resources/i18n/id/c18t_29.json project-model/src/main/resources/i18n/it/c18t_29.json project-model/src/main/resources/i18n/ja/c18t_29.json project-model/src/main/resources/i18n/ko/c18t_29.json project-model/src/main/resources/i18n/nl/c18t_29.json project-model/src/main/resources/i18n/pl/c18t_29.json project-model/src/main/resources/i18n/pt-BR/c18t_29.json project-model/src/main/resources/i18n/tr/c18t_29.json project-model/src/main/resources/i18n/zh-CN/c18t_29.json project-model/src/main/resources/tutos/acid_house.json project-model/src/test/kotlin/com/pocketstudio/model/tuto/C18tN11ModeleTest.kt project-model/src/test/kotlin/com/pocketstudio/model/tuto/C18tN11PadsTest.kt 

controle: n11c | code testé: 3349904d087fab2a5a53392195be4f94c1cd8559 | bloqués: 0 | graves neufs: 0

Un débutant neuf (sous-agent, sans lire le code) a joué acid_house en Facile, en français, sur téléphone : 9 chapitres finis sur 9, 117 gestes comptés par le banc (133 commandes avec les regards et les attentes). Le cas exact du point 8 est rejoué : une note de trop posée dans la case 5, aussitôt barrée (écran 19) ; les 13 bonnes notes à la main, étape non cochée, « Touche une case barrée pour la vider. » (écran 33) ; une seule touche, case vide, « Bravo, chapitre fini ! » (écran 34). Aussi constatés « corrigé » : la phrase 1 (écrans 4 et 9), la phrase 2 (129 à 131), la phrase 3 (132 et 133), l'étape du partage (116 à 125). Les autres points sont « tentés ». 3349904d = le code final 84a0f366 plus la fiche de départ du siège. Deux sièges d'avant (n11 sur 5501010f, n11b sur c26b40b0, 9 chapitres sur 9 chacun) donnaient les mêmes réponses sur les phrases 1 à 3 ; le contrôle a été rejoué parce que le tuto a changé ensuite.

Limites : pendant le siège, j'ai écrit dans ce rapport et dans les décisions (textes seuls, que le banc signale comme fichiers hors du siège ; aucun code) ; le testeur a parfois envoyé plusieurs gestes d'affilée ; il savait qu'il devait poser une note de trop, pas comment la vider ; le partage est simulé par le banc ; le siège n'a joué ni une case en trop dans une autre mesure, ni le partage d'un morceau vide, ni le Pro, ni les autres cours.

## Défauts

corrige: N11-1 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11ModeleTest, et le siège n11c refait le geste
corrige: N11-2 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11AcidTest, et le siège n11c refait le geste
corrige: N11-3 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11AcidTest, et le siège n11c refait le geste
corrige: N11-8 | gravité: bloquant | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; rouge puis vert par C18tN11NoteEnTropTest, et le siège n11c refait le geste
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
8. N11-8, « Un débutant qui a une note de trop sur la 303 voit, dans le tuto, quoi toucher pour vider la case, le fait, et l'étape se termine. » Le tuto disait « cases à vider : 5 10 » sans dire comment, et un toucher changeait la note au lieu de l'enlever. Maintenant la case en trop est barrée de rouge, comme dans Rythme ; un toucher la vide ; « Ce que j'ai fait » finit par « Touche une case barrée pour la vider. » (14 langues). Si la seule case en trop est dans une autre mesure, la grille y va. Hors du tuto, et pour une note seulement fausse, un toucher fait comme avant.

Déjà fait : aucun point entier. Les tests `control_…` sont des témoins, verts par nature.

## Chemins

chemin: 303, « Montre-moi » (Facile et Pro) | test: C18tN11AcidTest#ceQueMontreMoiPoseRestePoseEtValideLEtape
chemin: 303, « Montre-moi » arrêté en route | test: C18tN11AcidTest#control_arreterEnRouteRemetCommeAvant
chemin: 303, « Écris-moi une ligne » pendant l'étape, Facile | test: C18tN11AcidTest#leBoutonEntoureEcritLaLigneDemandee
chemin: 303, « Écris-moi une ligne » pendant l'étape, Pro | test: C18tN11AcidTest#leBoutonEntoureEcritLaLigneDemandeeEnPro
chemin: 303, le même bouton sans tuto | test: C18tN11AcidTest#control_sansTutoLeBoutonInvente
chemin: 303, note en trop pendant l'étape | test: C18tN11NoteEnTropTest#laCaseEnTropEstBarreeUnToucherLaVideEtLEtapeSeTermine
chemin: 303, note en trop dans une autre mesure | test: C18tN11NoteEnTropTest#laCaseEnTropDUneAutreMesureEstMontree
chemin: 303, note fausse, pas en trop | test: C18tN11NoteEnTropTest#control_uneNoteFausseNeBarreRien
chemin: 303, le même toucher sans tuto | test: C18tN11NoteEnTropTest#control_sansTutoLeToucherChangeLaNote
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
chemin: Partager, partage vide, puis un vrai partage | test: C18tN11PadsPartagesTest#unVraiPartageApresUnPartageVideCocheParLeCheminDeLAppli
chemin: Partager, partage d'avant le tuto | test: C18tN11PadsPartagesTest#lePartageDAvantLeTutoNeComptePasNonPlus

Dans `project-model` : C18tN11ModeleTest (tempo des 37 styles) ; C18tN11PadsTest (basson, « Tous doux », bois sur un pad de secours, shaker à demi effacé, ligne incomplète).

## Test ancien remplacé

`TutoJourneyTest` (parcours des cours, étapes `notes:acid` seulement) exigeait que « Montre-moi » n'écrive rien et ne coche rien : c'était le défaut 2. Il exige maintenant l'étape cochée, un seul « Annuler » et la ligne en place. Toutes les autres étapes gardent l'ancienne exigence.

## En partie : lignes à changer hors de ma liste

- V1-258, `PianoRoll.kt` vers 2183-2187 : la ligne peut dire « mesure 2/8 » alors que la croix visible est en mesure 1. Ligne voulue : `(left.ifEmpty { strays }).firstOrNull { … }` à la place de `left.firstOrNull { … }`. Ni compilée ni testée.
- V1-129, `TutoPanel.kt:1114` et `:1117` (`bigWords`) : à 200 %, le panneau couvre environ 13 px des 37 du bas de la deuxième rangée. La première reste entière et la suite se lit.
- V1-117, `AppRoot.kt` vers 2559 (reste du lot 29) : les pointillés, et les croix « en trop », ne se redessinent pas à chaque coup ; les clés de `toErase` ne contiennent pas la mémoire du tuto.
- V1-115, `TutoCourse.kt` : « partagé vide » est oublié quand on ferme le tuto ; il faudrait un champ dans `TutoProgress`. Même chose pour la mémoire des pads.

- V1-115, `GuideViewModel.kt` (`markDone`) : une carte déjà faite n'est jamais redatée. Le tuto reconnaît donc un nouveau partage par `ShareSent.picked`, avec les deux limites écrites dans « Restes ».

## Preuves

- Rouge puis vert : 7f0ad5d6 et 2c666169 puis ef8f9338 ; afd8f4f9 puis 4564bce3 ; 3b6a8ccb puis 5501010f ; 938a6495 puis 8a4c5f1b ; 49a62d9f puis 84a0f366 (point 8 ; le cas de l'autre mesure a été vu rouge à la main, puis commité avec le vert). 8111d2cc : le parcours, adapté.
- Une relecture à l'aveugle sur 8111d2cc : 0 bloquant, 0 grave, 3 moyens ; deux corrigés (rouge 3b6a8ccb), le troisième est la ligne `TutoCourse.kt` ci-dessus.
- Une première relecture neuve, sur ebb618a3 : 0 bloquant, 1 grave (après un partage à vide, un vrai partage ne comptait plus jamais). Corrigé : rouge 938a6495, vert 8a4c5f1b.
- Une seconde relecture neuve, sur 8b9ddeff : 0 bloquant, 0 grave, 6 mineurs, écrits dans « Restes ». Le point 8 est venu ensuite ; tout ce qui suit a été rejoué après lui.
- `:project-model:test` entier, avant 4564bce3 (non rejoué en entier depuis) : 2088 tests, 1 rouge (I18nCatalogTest, hérité), 1 sauté.
- `scripts/bench/selftest.sh` sur 3349904d (84a0f366 plus la fiche de départ du siège) : vert, 341 verts, 0 rouge, 0 en quarantaine, 108 sautés.
- garde-transverse sur 3349904d : 48 classes, 757 tests de l'appli, verte ; partie langues rouge pour le seul I18nCatalogTest (KoreanRegisterTest, 4 tests, est vert), d'où son code de sortie 1.
- Balayage complet du tuto sur 3349904d : **0 chapitre bloqué, 0 grave**. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe, comme à la base.
- Paquet `com.pocketstudio.app.tuto.*` entier sur 3349904d : 872 tests, 0 rouge, 86 sautés (sautés d'office hors de leur tour).

## Clés orphelines

- De ce lot, trois, dans `tuto_house.json` (14 langues, hors liste) : « À toi : règle le tempo sur 120 BPM. « Y aller » ouvre la fiche Tempo. », « À toi : règle le tempo sur 120 BPM, celui d'« Acid Tracks » de Phuture. » et « 96 mesures à 120 BPM, un peu plus de 3 minutes ; les vrais disques acid durent 8 à 12 minutes, sur la même idée. ».
- I18nCatalogTest#noTranslationIsLeftUnused, rouge hérité, passe donc de 12 à 15 clés.

## Restes

Vus par les sièges, non corrigés :

- Moyen : « Montre-moi » garde ce qu'il pose sur la 303 seulement. Ailleurs (Clap, Charley ouvert, partie Groove) il remet comme avant, étape non cochée : c'est la règle voulue depuis le 2026-10-28, mais le testeur n'a pas compris (n11b, écrans 37-38, 52-53, 85-86 ; n11c, écrans 58, 67, 99).
- Moyen : un second appui sur « Écris-moi une ligne », le chapitre fini, invente une autre ligne ; le chapitre n'est plus fait, avec un message obscur. Un appui de plus rend la ligne demandée (n11, écran 40).
- Mineurs : le cadre jaune entoure la grille de la 303, pas le bouton, que la consigne ne nomme pas ; « Écouter mon morc… » coupé ; « Étape 1/1 · 1/2 » obscur ; « Je le fais » sans effet clair ; phrase « 909, 808… » répétée ; Break décrit sans basse alors qu'on y écoute la 303 ; « assez doux » contre « comme la musique en streaming » pour le même morceau ; grand vide dans un panneau ; consigne coupée dans le panneau replié (« Touche une case b… », n11c, écran 33), entière sous « Lire » ; « case à vider : 5 » peut se lire « 5 cases ».

Lus dans le code par la relecture, non corrigés :

- « Montre-moi » et le bouton remplacent sans prévenir une ligne 303 déjà commencée ; un « Annuler » la rend.
- En Pro, l'étape du tempo d'acid_house perd la phrase sur « Acid Tracks » (120), fausse à 130.
- Après un partage vide : un autre fichier envoyé par le menu d'Android (rapport de bug, vidéo), le morceau n'étant plus vide, lève aussi le refus (mineur) ; si le téléphone ne dit pas quelle appli a été choisie, l'étape ne se coche pas (sortie : passer l'étape).
- Plausibles, pas constatés : une ligne effacée puis réécrite coup par coup pendant une autre étape reste « absente » de la mémoire des pads ; cette mémoire relit les pads hors du fil de travail du tuto.
- Trois tests prouvent moins que leur nom : C18tN11MesureTest saute les notes hors écran sans les compter ; C18tN11GrandTexteTest s'arrête s'il n'y a aucun texte coupé ; C18tN11AcidTest refait le branchement d'`AppRoot` (le vrai n'est prouvé que par le siège).
- Mineurs de la seconde relecture : l'avertissement de « Suivant » revient aussi après un simple changement de nom du morceau (un appui de plus), et C18tN11MotsTest ne prouve que ce cas-là, pas une note corrigée ; après un partage vide, fermer et rouvrir le tuto puis poser un coup coche le partage à tort ; « Montre-moi » sur une étape 303 déjà cochée remplace la ligne changée depuis (« Annuler » la rend) ; TutoJourneyTest n'écrit plus la ligne 303 à la main, C18tN11NoteEnTropTest le fait en partie ; C18tN11ModeleTest ne lit le tempo demandé que dans le texte français.

Général :

- Aucun essai sur téléphone : tests JVM, moteur remplacé, plus le siège.
- Mémoire des pads : elle suit le numéro de la partie ; insérer, déplacer ou supprimer une partie la décale. Une étape reste cochée si une ligne identique est sur un autre pad libre. Une ligne réduite à un coup peut passer pour le début de l'autre. Lus dans le code par la relecture, pas constatés.
