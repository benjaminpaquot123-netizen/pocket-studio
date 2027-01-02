# Lot GUIDE-1 (eq/lot-guide-1)

| Défaut | État | Preuve / blocage |
|---|---|---|
| SEA-12 (Guide) | fait | Guide1PartCountTest (readyLine compte passages · parties différentes comme la fiche de partage) |
| DIALOG-09 | fait (partiel : un exemple qui ne peut pas jouer le dit) ; « joue tout de suite » tenté | Guide1ExampleTest |
| LP-72 | déjà fait | LanguageListPhoneOnTopTest |
| SEA-22, SEA-39 | bloqué | hauteur du Guide fixée par ui/AppRoot.kt:2946 et 5365 (guidePanelHeightDp), SessionScreen, MixerScreen |
| TUTOA-45 | bloqué | library/SongGuide.kt:85, project-model learn/SoundGlossary.kt:83 |
| DIALOG-137 | bloqué | texte neuf ScreenHelp.kt:17 + langues interdites |
| CMA-96 | bloqué | help/Glossary.kt:17 + langues interdites (version sur eq/l33-aide a4bda9317) |
| CMA-97 | bloqué | session/LivePadsCard.kt:127 + texte neuf (version sur eq/l33-aide eab7072ed) |
| LP-71 | bloqué | recette.json / changelog.txt en français brut, hors tr() ; décision nécessaire |

Garde transverse : VERT (14 classes, 550 tests). :project-model:test : VERT. Relecture neuve : rien de grave
(mineur : message « réessaie » sans moteur natif ; morceau vide = « 0 parties »).
