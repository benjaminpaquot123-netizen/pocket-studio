# RESTES-B (correcteur, branche eq/restes-b, base 6a327273)

| Défaut | État | Commits (rouge / vert) | Phrase d'acceptation / preuve |
|---|---|---|---|
| L09 (CarteFonctions) | tenté | 098961201 / f2bb9f5a5 | Le plafond des cases vides de la carte vaut exactement 17 (CarteFonctionsTest.theCeilingIsTheNumberOfEmptyCells) ; la découpe du Remix tournée garde ses morceaux (CutJourneyTest) |
| REV-5 (RoundTripMeter) | tenté | 098961201 / f2bb9f5a5 | La mesure de latence trouve le même retard qu'avant, par FFT, bien plus vite que la somme brute (host-tests, rapport de temps) |
| L33 KICK-CORRIGE-3 | tenté | f8d55a73f / 196bd70cf | Sur un morceau neuf jamais touché, l'étape « sidechain » du guide ne se coche pas seule ; un vrai réglage de pompe la coche (GuideAnalyzerTest) |
| Acidcore grave 3 | tenté | f5c005b9b / e555b6fd0 | « Partir de zéro » ne promet plus d'Acid 303 : « Aucune note : une batterie et un synthé attendent les tiennes. », en 15 langues (NewSongWordsTest, I18nCatalogTest) |
| LOT-TUTO-ECRANS-2 | tenté | f5c005b9b / e555b6fd0 | « Nom du morceau : X » est une seule phrase traduite (ordre et ponctuation propres à chaque langue) |
| FIX-ER2 (BIG_FONT) | tenté | 0e712ccd3 / voir le commit « vert: FIX-ER2 » | Téléphone couché : les trois entrées de « Mes projets » partagent une ligne seulement si leurs noms tiennent entiers (mesurés dans la langue, la police et la largeur du moment) ; sinon l'une sous l'autre, jamais coupés (WaysInMeasuredTest) |

## Restes (avec la raison)
- REV-23/49 (piste muette éditée pendant la lecture devient audible) : la correction passe par RhythmViewModel.kt, interdit ici (lot RESTES-A).
- REV-128 (moteur léger pour les aperçus) : chantier trop gros pour ce lot (nouveau moteur, cycle de vie, tests) ; à ouvrir comme lot à part.
- L16 RET-282b (même son de clavier pour les mélodies des styles) : StyleRecipes.kt interdit (T14-TUTO-2), et le choix des sons attend Benjamin.
- REV-275 (message « accord mixte ») : le message se choisit dans app/.../tuto/TutoController.kt (zone tuto, T14-TUTO-2, interdite ici) ; à faire avec le prochain lot tuto : quand l'accord visé mêle notes douces et fortes au même départ, dire de sélectionner la note avant le couloir « Force » (texte neuf + 14 traductions).

## À savoir
- Les captures de l'accueil et de « Nouveau morceau » changent de texte (nouvelle phrase de « Partir de zéro »).
- « Mes projets » couché : en français à 100 %, les noms ne tiennent pas entiers dans un tiers de ligne (720 dp de large au plus) : les entrées passent l'une sous l'autre ; elles partagent la ligne à plus petite police.

## Relecture neuve (sous-agent, 2026-12-04)
- Rien de grave. Ajouté : le test vérifie aussi que les entrées passent l'une sous l'autre.
- Noté, pas fait : le lien « Importer un morceau (.zip) » (deux lignes au plus) n'est pas mesuré, seuls les deux boutons le sont ; le test de vitesse de REV-5 compare la somme brute sur un modèle sans bruit (la latence est, elle, vérifiée sur l'enregistrement bruité).
