# ECOUTE-POP-ACID : retours de Benjamin sur le Moteur seul v29 (pop, acid techno)

Branche `eq/lot-ecoute-pop-acid`, base e414b39ce (paquet 9). Rouge 4400766c, vert 47e72378.

## EPA-01 Pop : « le kick est bizarre » (fait)

Cause mesurée (zéro des sons, 40 s figées) : deux kicks superposés (le kick de la pop et
une couche du kit du moteur, accordée plus haut et plus lente), sous une 808 longue qui
bourdonne (part −0,9 dB du mix). Le kick choisi pour la pop n'est pas touché, StudioKick
non plus : la couche est retirée de la recette, la basse se baisse sous le kick (PUMP)
et joue des notes courtes.

| Mesure (40 s, méthode du zéro) | Avant | Après |
|---|---|---|
| Kick : part du mix | −7,9 dB | −6,9 dB |
| Kick : part sous 120 Hz | 89 % | 94 % |
| Kick : attaque (médiane) | 18,9 ms | 7,9 ms |
| Kick : centre spectral | 163 Hz | 186 Hz |
| 808 : part du mix | −0,9 dB | −1,3 dB |

Tests : `PopListenTest` (4 tests, rouges avant, verts après).

## EPA-02 Pop : « la mélodie est trop ringarde » (fait)

- Motif de deux mesures à contretemps (« ..5..5.3-.2--. »), qui revient ; plus de gamme montante.
- Accords joyeux vi-IV-I-V au lieu de I-V-vi-IV.
- La règle M2 des mélodies (MelodyRulesTest) reste verte dans les quatre humeurs.

## EPA-03 Acid techno : « il manque un son acid » (bloqué)

La 303 n'entre qu'après l'intro de 32 mesures (~55 s) : StarterWizard.kt:2095
(`acidScenes = … setOf(1, 2)` quand l'intro a la batterie), au-delà des 40 s du Moteur
seul (moteur-seul.sh:40). Dans les 40 s figées sa part est nulle (−229 dB). Une fois
entrée (nouvel enregistrement, 60 à 100 s, voie coupée) : morceau −14,2 dB, sans elle
−17,1 dB, part −2,2 dB, au-dessus de la cible −12 dB. Aucun des deux fichiers n'est dans
la liste du lot.

## Commandes figées

Pop réenregistrée (`scripts/live-bench.sh --styles pop --seconds 40 --packs` sons par
défaut), figée par `freeze()` (pop seule) ; le son de la nappe reçoit à la main la
première nappe par défaut, comme au lot V29. Techno et acid techno inchangées.
`scripts/bench/moteur-seul.sh` : identique à la nouvelle référence (pop 17940 commandes,
−11,24 dB). Garde transverse : VERT (14 classes, 550 tests).

## Hors liste (à faire par le chef)

- `scripts/packs/recipes/bass.json` (bloc pop) modifié : c'est la source dont
  `StyleRecipes.kt` est généré (StyleRecipesUpToDateTest).
- `app/src/test/java/com/pocketstudio/bentest/MoteurSeul3Test.kt` lignes 63-83 : les
  nombres figés de la pop (18038 → 17940 commandes, 5765 → 5714 à la première attente)
  sont à mettre à jour ; deux tests rouges sinon (`ms28_03_*`). Non touché.

Écoute avant-après : page Artifact privée (url dans le message au chef).

## Relecture neuve

Sous-agent neuf sur e414b39c..9fe8ae7a : rien de grave. Les quatre tests de PopListenTest
tombent sur l'ancienne recette ; StyleRecipes.kt identique au générateur ; seul le bloc
pop de bass.json change ; aucun audio, lien, pack ni vendeur. Note : une glisse `/` dans
la basse compterait comme une note (la pop n'en a pas).

## Lot ECOUTE-ACID-2 (EPA-03, MS3-REF)

- EPA-03 : `StarterWizard.planFor` ajoute la 303 à la scène 0 (Intro) de l'acid techno
  seule, quand le kick y est. Elle entre à la mesure 16 (~28 s), sur le kick.
  AcidTechnoIntroTest vert (2 tests ; acid house garde son intro sans 303).
- Moteur seul (fenêtre 40 s inchangée) : acid techno figée réenregistrée,
  7411 → 9882 commandes, 1 → 2 changements, −11,01 → −11,15 dB, 0 accroc ; techno et
  pop identiques. Part de la 303 : −6,4 dB du mix de 28 à 40 s (silence avant) ; part de
  la batterie sur la même plage −0,4 dB (kick non couvert).
- MS3-REF : MoteurSeul3Test suit la pop figée (18038 → 17940, 5765 → 5714).
- MoteurSeulTest/2/3/4 verts ; garde transverse VERT (14 classes, 550 tests) ;
  live-bench acid_techno 40 s sans alerte ; tests pad live de l'appli verts.
- `:project-model:test` : 1 rouge hors liste, `TechnoStylesTest.kt:62`
  (`assertEquals(setOf(1, 2, 3), plan.acid)`, l'acid techno a maintenant `0, 1, 2, 3`) :
  à passer à `setOf(0, 1, 2, 3)` par le chef. Non touché.
- Relecture neuve (e9476abd..82b57285) : rien de grave ; condition limitée à l'id
  exact `acid_techno`, ajout avant le calcul des variants, aucun audio, lien, pack ni
  vendeur.
