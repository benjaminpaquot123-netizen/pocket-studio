# Lot REMIX-PLANTAGE (2026-12-17)

Source : rapport de recette BenStudio Test v37.1 de Benjamin (scénarios Remix, deux MP3 importés), build testée 3d1b4f87. Rapport lu hors git (rien de ce rapport, ni nom de fichier audio, ni lien, n'est commité).

## Constats

1. **Aucune exception dans l'appli.** `journal.json` : `errors = []`, santé moteur normale. L'appli ne se ferme jamais elle-même (`app/src/**` : aucun `finishAndRemoveTask`, `killProcess`, `exitProcess`, `excludeFromRecents`, `CLEAR_TASK`).
2. **Les deux « plantages » sont des fermetures par le téléphone.** Le carnet classe les deux morts en « le téléphone a fermé l'appli (balayée ou nettoyée) » : `Reprise.raisonSortie` (benTest) reconnaît dans la raison de sortie d'Android les mots MIUI/HyperOS `SwipeUpClean` / `OneKeyClean` / `SwipeClean`, c'est-à-dire une carte balayée dans les récents ou « tout effacer » / nettoyeur, pas un plantage.
   - Passage 1 : `remix_importer` : quatre sorties de l'appli (sélecteur de fichiers, Drive), puis plus rien jusqu'à la relance à la main (passage 2).
   - Passage 2 : `remix_importer` meurt au bout de 88 s (import en cours) ; plus tard `remix_mp3_p_pistes` meurt au bout de ~10 s, Garde relance le banc, les `p_*` suivants passent.
   - Les sept `s_*`, qui jouent le même parcours d'écran que `p_pistes`, passent sans mort : la mort n'est pas liée au geste du scénario.
3. **« Tout a planté » = cascade.** Aucune chanson n'a été séparée (l'import a été interrompu deux fois), donc tous les scénarios Remix suivants finissent en « il faut une chanson séparée » ou « introuvable ».
4. **Scénarios Pads périmés** (benTest, hors de ce lot) : `remix_pads_carte` attend `live_pads`, mais l'écran montrait la feuille plein écran (`live_pads_full…`) ; `pads_plein_ecran` et `mes_bouts` ne trouvent pas leurs repères. Non lié à un plantage.
5. **Trou réparé dans l'appli** (`SeparationService.kt`) : le marqueur « séparation en cours » n'était posé qu'au début de la séparation, pas pendant le téléchargement du modèle (174 Mo) qui la précède au premier import. Si le téléphone fermait l'appli à ce moment, l'import disparaissait sans un mot au retour. Le marqueur est maintenant posé dès la demande de séparation ; au redémarrage, la page Remix dit « interrompue » et propose de relancer. Test : `SeparationServiceTest.aSongWaitingForTheModelIsSaidIfAndroidStopsTheApp`.

## Correctifs proposés côté benTest (zone du lot REMIX-IMPORT-INT, non touchée ici)

- `Reprise.raisonSortie` : garder la description brute et le code d'Android dans la ligne (« … : SwipeUpClean »), pour distinguer balayage, nettoyeur et mémoire.
- `Recette.kt` : joindre au rapport `applog-previous.txt` (journal du processus précédent), sinon la mort n'a jamais de journal.
- Si `remix_importer` n'aboutit pas, ne pas dérouler les ~30 scénarios Remix suivants : une seule ligne « import non fait, scénarios Remix non mesurés ».
- Réaligner `remix_pads_carte`, `pads_plein_ecran`, `mes_bouts` sur l'écran Live actuel (onglet Pads → `live_pads`, plein écran → `live_pads_fullscreen`) et fermer la feuille plein écran avant.
- Consigne de recette à Benjamin : pendant l'import et la séparation, ne pas balayer l'appli dans les récents ni « tout effacer » (la séparation tourne en tâche de fond et s'arrête avec l'appli).

## Ce qui n'est pas vert

- La phrase d'acceptation (parcours Remix complet avec les deux MP3 sans fermeture) ne se constate que sur le téléphone : la cause des fermetures est hors du code de l'appli.
