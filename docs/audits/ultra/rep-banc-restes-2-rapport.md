# REP-BANC-RESTES-2 : rapport

tests: *HumanRemixJourneyTest
fichiers: scripts/bench/audit-emulator.sh scripts/bench/entree-paquet.sh scripts/bench/garde-integration.sh scripts/bench/gradle-file.sh scripts/bench/porte-paquet.sh scripts/bench/pre-vol.sh scripts/bench/pret.sh scripts/bench/rapport-zone.py scripts/bench/tampon.sh scripts/bench/test_controles_rapides.sh scripts/bench/test_fusion_touche_lot.sh scripts/bench/test_garde_integration.sh scripts/bench/test_garde_transverse.sh scripts/bench/test_gradle_file.sh scripts/bench/test_lots_ouverts.sh scripts/bench/test_porte_large.py scripts/bench/test_pre_vol.sh scripts/bench/test_pret.sh scripts/bench/test_selftest_couvre.sh scripts/bench/test_verifie_fiches.py scripts/check-jni.sh scripts/ci/controles-rapides.sh scripts/host-tests.sh scripts/local-release.sh app/src/test/java/com/pocketstudio/app/human/HumanRemixJourneyTest.kt docs/audits/ultra/prep-reparations/verifie-fiches.py docs/audits/ultra/rep-banc-restes-2-rapport.md docs/audits/ultra/rep-banc-restes-2-relecture.md
chemin: Banc, les tuyaux sous pipefail | test: scripts/bench/test_selftest_couvre.sh
chemin: scripts/bench/pre-vol.sh | test: scripts/bench/test_pre_vol.sh
chemin: scripts/bench/rapport-zone.py | test: scripts/bench/test_pre_vol.sh
chemin: scripts/bench/gradle-file.sh | test: scripts/bench/test_gradle_file.sh
chemin: scripts/ci/controles-rapides.sh | test: scripts/bench/test_controles_rapides.sh
chemin: scripts/bench/entree-paquet.sh | test: scripts/bench/test_porte_large.py
chemin: docs/audits/ultra/prep-reparations/verifie-fiches.py | test: scripts/bench/test_verifie_fiches.py
chemin: Remix, la progression montrée | test: HumanRemixJourneyTest#aSongsVoiceGoesIntoTheProjectWithTouchesOnly

Branche `eq/rep-banc-restes-2`, partie de `eq/rep-banc-restes` (e383b7435) ; `eq/rep-banc-porte-large` (de7b9342b) et
l'intégration (27db190b) y sont fusionnées. Aucun code de l'appli touché, liste `pardons` intacte. Tout est « tenté ».

## État des huit points

| Repère | État | Rouge | Vert |
|---|---|---|---|
| TUYAU-SUITE | tenté | a6229e85 | fbeb6c70 |
| APRES-DOCS | tenté | 5b0c6479 | 8d8bcc5f |
| FAUX-FIGE | tenté | acd2af84 | 90b83f70 |
| TESTS-MODELE | tenté | 5b0c6479 | 8d8bcc5f |
| FETCH-TETE | tenté | 08f560c0 | d395a3d0 |
| PORTE-COUPEE | tenté | dded624f | b0026be6 |
| FICHES-TROU | tenté | 9a4b45dc, 991cfd98, 7f8dfbae | ef0999bd, 75cb3efe |
| VOIX-REMIX | tenté, cause dans le test | bf1de3a0 | 0de6101b |

Aucun point n'était « déjà fait ».

## TUYAU-SUITE
Les endroits de la liste lisent le tuyau jusqu'au bout. `test_selftest_couvre.sh` refuse tout nouveau `| grep -q` dans
un script sous `pipefail` de `scripts/bench` et `scripts/ci`.
- Hors liste, non touchés : les `| head` de `fusion-equipes.sh` (26, 95, 120, 316, 331) et de `lots-ouverts.sh` (100).
- `| head -1` et `grep -m1` dans un `$( … )` donnent un texte, pas un verdict : laissés.
- Le tuyau changé de `check-jni.sh` n'a pas été exercé : ici le script s'arrête avant (« NativeEngine.class not found »).
- En plus : `test_garde_transverse.sh` ne lisait plus qu'une moitié du pré-vol depuis PORTE-LARGE. Réparé (9b4aadfd).

## APRES-DOCS
La boucle « après » ne compte plus un fichier que seule la fusion de l'intégration a apporté. Un changement de l'équipe
après la relecture reste refusé, même sur un fichier que l'intégration a aussi changé.
Le pré-vol est plus sévère que le portail sur un cas : un fichier apporté par l'intégration, puis retiré ou remis par
l'équipe après la relecture. `fusion-equipes.sh` ne le voit pas ; il est hors liste, donc « bloqué » pour cette part.

Après la relecture (rouges 4ca62e68 et b02ee3d2, vert c6813730 et le suivant) : un correctif relu puis défait, un fichier relu puis retiré
et un changement de droits seul sont refusés aussi, que l'intégration ait bougé ou non, même dans un
fichier changé des deux côtés (un conflit résolu en gardant tout le côté intégration demande donc une relecture). Le contrôle de relecture du portail
(`fusion-equipes.sh`, hors liste) garde ces trous ; le pré-vol passe avant lui.

## FAUX-FIGE
`gradle-file.sh` regarde le temps processeur des processus de test : s'il avance, il attend. Sans processeur, le test
est arrêté comme avant (`PS_STALL_MIN`). Un test qui tourne en boucle sans rien écrire s'arrête après 120 min
(`PS_SILENT_MAX_MIN`). `PS_STALL_MIN=75` n'est donc plus nécessaire.

## TESTS-MODELE
Une classe d'un autre module que l'appli sur la ligne des filtres est refusée par `rapport-zone.py`, donc par le
pré-vol, avec la classe et son module nommés. Un nom qui n'existe nulle part passe encore ici.

## FETCH-TETE
Tête non poussée : `controles-rapides.sh` le dit et joue tout le reste. Tête poussée : mêmes contrôles qu'avant.

## PORTE-COUPEE
Avant : une porte arrêtée pendant ses traces laissait un atelier que le lancement suivant refusait. Maintenant :
- arrêtée (signal, Ctrl-C, terminal fermé), elle remet l'atelier en état elle-même ;
- tuée, ou machine arrêtée, le lancement suivant le fait d'abord, d'après une marque dans le dossier git, après une
  copie de ce qu'il retire (`porte-traces-<date>/`) ;
- un atelier déplacé à la main après l'arrêt est laissé tel quel ; des traces déjà poussées sont gardées.

Mineurs 7.2 à 7.6 de la relecture de PORTE-LARGE compris. Sans test à eux : le double arrêt pendant la remise en état
(7.2), le registre absent de la tête (7.5), et `PS_SILENT_MAX_MIN` transmis aux morceaux.

## FICHES-TROU
- `verifie-fiches.py` dit « fichier supprimé », « fichier renommé en X » ou « fichier introuvable », avec le commit. Il ne
  plante plus sur une fiche sans titre « ## Fichiers permis » : il la nomme.
- Sur le vrai dossier : 37 fautes. Parmi elles, les fiches REP-BANC-RESTES et REP-BANC-RESTES-2, qui écrivent
  « Fichiers : » au lieu du titre. À corriger par le chef dans les fiches.
- `pre-vol.sh` voit l'ancien nom d'un fichier renommé : hors liste, décisions d'un autre lot, traces, `engine/`, audio
  renommé et modifié. Un audio déjà suivi et seulement déplacé reste admis, comme avant.
- Bloqué, hors liste : les mêmes trous dans `fusion-equipes.sh`. Autre reste de REP-BANC-FUSION, hors liste aussi :
  `ci-rouge.sh` ne liste pas les rouges de `project-model` du premier essai.

## VOIX-REMIX
La cause est dans le test. « attends » patiente jusqu'à la fin du téléchargement et de la séparation : la progression
n'était regardée qu'une seule fois, parfois avant que la page soit redessinée sur une machine chargée. Le test regarde
maintenant jusqu'à la voir. L'exigence n'a pas baissé : sans progression montrée, il échoue toujours.

## Relevés par la relecture, laissés (mineurs)
- Machine arrêtée pendant un git du portail : `.git/index.lock` reste, la porte refuse et demande la main.
- Une modification faite dans l'atelier, pendant les traces, à un fichier que le portail écrit lui-même est effacée sans copie.
- Paquet supprimé d'origin juste après l'envoi de traces coupées : la porte refuse tant que la marque reste.

## Entrée au paquet 49

- La tête du paquet (fd5ce24c0) est fusionnée ici (e746b6053). Un seul conflit, `scripts/bench/test_garde_transverse.sh` : la version de ce lot est gardée ; rejouée après la fusion, 0 rouge.

## Contrôles joués
Verts : `test_porte_large.py` (73), `test_entree_paquet.py` (26), `test_porte_paquet.py` (21, dont 1 sauté par lui-même),
`test_pre_vol.sh`, `test_fusion_bases.py` (12), `test_portail3.py` (92), `test_portail4.py` (66, dont 2 sautés par
eux-mêmes), `test_verifie_fiches.py` (10), `test_gradle_file.sh`, `test_controles_rapides.sh`, `test_selftest_couvre.sh`,
`HumanRemixJourneyTest`, `host-tests.sh`, `controles-rapides.sh`. Le verdict du self-test est dans le « fini ».
