# C18T-08 : rapport

Branche `eq/c18t-08`, code testé `278b109c9` (têtes de REP-TUTO-5 efed0f14e, du paquet 47 ad557a3e0 et de l'intégration 27794fe57 contenues ; zones de texte prises de C18T-01).

| Défaut | État | Preuve |
|---|---|---|
| 1 C18-tuto-04 | tenté : l'exemple demandé pendant la mesure du Guide s'entend ; un morceau vraiment modifié entre-temps arrête toujours l'écoute | `C18t08GuideMeasureTest#uneEcouteDemandeePendantLaMesureSEntend`, `#uneEcouteDUnMorceauModifieNeSEntendPas` ; vert d2500f1d3 |
| 2 C18-tuto-06 | tenté : le choix se fait, ou l'appli dit pourquoi (prise en cours, réglage en cours, morceau changé) | `C18t08GuideMeasureTest#placerChaquePistePendantUnReglageLeDit`, `#unChoixRefusePendantUnePriseSeFaitApres` ; vert 892ba1fae |
| 3 V1-068 | tenté : le bouton ouvre le son de la mélodie ; sans mélodie, il n'est pas proposé | `C18t08GuideNavTest#sansMelodieLeBoutonNEstPasPropose`, `#avecUneMelodieLeBoutonOuvreSonSon` ; vert f73a987fb |
| 4 V1-067 | tenté : la batterie du remix compte comme rythme, si elle n'est pas coupée | `C18t08GuideNavTest#leRemixADejaSaBatterie`, `#laBatterieDuLiveOuDUnePisteAudioCompte`, `#sansBatterieEntendueLeGuideLaDemande` ; verts 1d23c9da1, 278b109c9 |
| 5 V1-064 | tenté : l'autre son est juste sous la phrase ; sans autre son, la phrase ne le demande plus | `C18t08GuidePanelTest#ecouterSeulProposeUnAutreSonJusteDessous`, `#sansAutreSonLaCarteNeDitPasDeChanger` ; vert 7b393abdc |
| 6 C18-tuto-07 | tenté : deux touches, un seul choix, un seul message | `C18t08GuideMeasureTest#placerChaquePisteToucheDeuxFoisNeDitPasDeMesurer`, `#unChoixAnnulePuisRefaitAussitotSeFait` ; vert 892ba1fae |
| 7 V1-148 | tenté : les trois sorties ont une ligne fixe sous la carte, à 100, 130 et 200 % | `C18t08GuidePanelTest#lesTroisSortiesDeLaCarteSontVisibles` et ses variantes ; verts 7b393abdc, fc9681194a, 278b109c9 |
| 8 V1-180 | tenté : le compte tient sur une ligne, séparé du nom | `C18t08GuidePanelTest#leCompteDuPlanResteSurUneLigneA200` ; vert 7b393abdc |

Aucun « déjà fait » : les 8 défauts ont été reproduits avant la correction (rouges eb22f25b7, ea3516853, 9e15ddfdd ; retours de relecture : 2341712af et le rouge avant 278b109c9).

## Tests
tests: *C18t08Guide*, *F02MelodySoundTest, *GuideNavTest, *Coquille7GuideOnMixTest, *GuideJourneyTest, *RepTuto4GuidePanelTest, *Zone3Round2Test
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuideListen.kt, app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt, app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt, app/src/test/java/com/pocketstudio/app/guide/C18t08GuideMeasureTest.kt, app/src/test/java/com/pocketstudio/app/guide/C18t08GuideNavTest.kt, app/src/test/java/com/pocketstudio/app/guide/C18t08GuidePanelTest.kt, app/src/test/java/com/pocketstudio/app/guide/GuideNavTest.kt, docs/audits/ultra/c18t-08-rapport.md, docs/audits/ultra/c18t-08-relecture.md, docs/decisions/c18t-08.md, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideStart.kt, project-model/src/main/resources/i18n/ar/c18t_08.json, project-model/src/main/resources/i18n/de/c18t_08.json, project-model/src/main/resources/i18n/en/c18t_08.json, project-model/src/main/resources/i18n/es/c18t_08.json, project-model/src/main/resources/i18n/hi/c18t_08.json, project-model/src/main/resources/i18n/id/c18t_08.json, project-model/src/main/resources/i18n/it/c18t_08.json, project-model/src/main/resources/i18n/ja/c18t_08.json, project-model/src/main/resources/i18n/ko/c18t_08.json, project-model/src/main/resources/i18n/nl/c18t_08.json, project-model/src/main/resources/i18n/pl/c18t_08.json, project-model/src/main/resources/i18n/pt-BR/c18t_08.json, project-model/src/main/resources/i18n/tr/c18t_08.json, project-model/src/main/resources/i18n/zh-CN/c18t_08.json
chemin: Guide, ▶ d'une carte pendant la mesure | test: C18t08GuideMeasureTest#uneEcouteDemandeePendantLaMesureSEntend
chemin: Guide, « Placer chaque piste » pendant un réglage | test: C18t08GuideMeasureTest#placerChaquePistePendantUnReglageLeDit
chemin: Guide, choix pendant une prise | test: C18t08GuideMeasureTest#unChoixRefusePendantUnePriseSeFaitApres
chemin: Guide, choix touché deux fois | test: C18t08GuideMeasureTest#placerChaquePisteToucheDeuxFoisNeDitPasDeMesurer
chemin: Guide, « Le son de la mélodie » | test: C18t08GuideNavTest#avecUneMelodieLeBoutonOuvreSonSon
chemin: Guide, sans mélodie | test: C18t08GuideNavTest#sansMelodieLeBoutonNEstPasPropose
chemin: Guide sur un remix | test: C18t08GuideNavTest#leRemixADejaSaBatterie
chemin: Guide, batterie du Live ou d'une piste audio | test: C18t08GuideNavTest#laBatterieDuLiveOuDUnePisteAudioCompte
chemin: Guide, « Écouter seul » | test: C18t08GuidePanelTest#ecouterSeulProposeUnAutreSonJusteDessous
chemin: Carte du Guide, 100 % | test: C18t08GuidePanelTest#lesTroisSortiesDeLaCarteSontVisibles
chemin: Carte du Guide, 200 % | test: C18t08GuidePanelTest#lesTroisSortiesDeLaCarteSontVisiblesA200
chemin: Carte du Guide, téléphone de 780 dp | test: C18t08GuidePanelTest#aLaHauteurDuTelephoneLesSortiesEtLaCarteTiennent
chemin: Carte du Guide, écran bas à 200 % | test: C18t08GuidePanelTest#surUnEcranBasLaCarteGardeSaPlaceA200
chemin: Guide qui lit le morceau | test: C18t08GuidePanelTest#pendantLaLectureLePanneauResteBas
chemin: Plan du Guide, 200 % | test: C18t08GuidePanelTest#leCompteDuPlanResteSurUneLigneA200

Tout sur 278b109c9 :
- `:project-model:test` entier : 1694 tests, 1 sauté, 0 rouge. Appli : 251 tests, 19 sautés, 0 rouge (`app.guide.*`, les tests du panneau, du parcours et des écrans voisins).
- `garde-transverse.sh` entier : 48 classes, 754 tests, VERT.
- Robot du tuto : 0 chapitre bloqué, 0 grave ; finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe, les mêmes nombres qu'à REP-TUTO-5.
- Self-test : vert : 391 verts, 0 rouge, 168 sautés ; juge du chantier : 1016 écarts notés, sans effet sur le verdict.
- Captures du panneau regardées, non commitées : français à 100 %, 200 %, et 130 % sur 600 dp. Sur un code précédent : allemand et arabe à 130 %.

controle: tuto-sweep | code testé: 278b109c9 | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- Limites connues, sans correction :
  - téléphone couché à 200 % : la carte n'a pas de hauteur minimum, elle peut se lire dans une fente ; aucun test couché ;
  - écran de 600 dp debout à 200 % : le panneau dépasse ses 200 dp et la page au-dessus perd autant ; non mesuré dans l'appli entière ;
  - V1-068 : une mélodie jouée en octaves ou en tierces sur une piste au nom neutre passe pour des accords ; le bouton manque alors ;
  - C18-tuto-07 : « Écouter » de « Ton morceau est prêt », touché deux fois très vite, relance l'écoute du début (lu dans le code, pas essayé) ; laissé ainsi pour qu'on puisse réécouter.
- V1-148 : la fiche dit « Passer » ; dans l'appli, ce bouton s'appelle « Sauter ». Le nom n'a pas été changé.
- V1-064 : le bouton ouvre l'écran des sons, il ne change pas le son depuis la carte.
- Une mesure annulée reste sans message : c'est C18-tuto-05, du lot C18T-56.
- Rouge vu puis réglé dans le lot : `Coquille7GuideOnMixTest` (2 tests, sur cf7fa8fd9) ; le panneau plus haut cachait les curseurs du mixage. Réglé en partageant la place et en resserrant l'en-tête de la carte.
- L'assertion « tranche du remix coupée » de V1-067 n'a pas été vue rouge.
- Rouges hérités annoncés : aucun vu. `F58HindiSimpleTest` et `I18nCatalogTest` sont dans `:project-model:test`, vert en entier ; `AccessibilityScanTest` n'est pas dans ma liste de tests. Aucune clé orpheline.
- Rien n'a été vu sur un téléphone, aucun siège joué, aucune traduction relue par un locuteur natif.
