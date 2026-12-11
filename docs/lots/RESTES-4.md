# Lot RESTES-4 (correcteur, 2026-12-11)

Branche `eq/lot-restes-4`, partie de `eq/lot-restes-3` (c479191c7), avec la fusion e4920cd7 de `eq/lot-aide-synth-1`
(lots finis AIDE-SYNTH-1, ENREG-ARABE-1, AIDE-RESTES-1, RESTES-1) ; conflit FloatingKeyboard.kt gardé côté RESTES-3.

| Défaut | État | Preuve |
|---|---|---|
| DIALOG-09 | fait (rouge puis vert) : ▶ joue dans l'aide, bouton « ■ Arrêter l'écoute », Compris arrête | Restes4HelpListenTest 2/2, Guide1ExampleTest |
| DIALOG-113 | fait : texte « Aperçu » sous les grilles (une fois par carte récap), clé dans i18n/*/restes4.json | Restes4WizardPreviewTest, Restes4PreviewTextTest, WizardGridDirectionTest |
| SEA-12 | déjà fait (base fusionnée) | Sea12VersionsPartCountTest, Sea12ChordsStripPartCountTest, Guide1PartCountTest |
| SONS-37 | déjà fait | AideSynth1RollLabelsTest, Restes4Sons37LabelsTest |
| LP-71 | déjà fait | AideRestes1RecetteHindiTest |
| TUTOB-34 | déjà fait | Restes4PluralsTest |
| SEA-55 | déjà fait | Restes4Sea55RateTest |

Bloqué : `I18n.kt:93`, ajouter `"restes4"` dans `I18n.AREAS` (fichier hors liste) ; d'ici là I18nCatalogTest est
rouge (14 « no <lang> » pour WizardScreen.kt « Aperçu ») et la garde transverse dit « ROUGE langues », le reste VERT
(14 classes, 550 tests).

Relecture neuve : rien de grave ; corrigés : légende répétée dans le récap, lambda non mémorisée. Restent mineurs :
fermer l'aide juste après ▶ avant recomposition peut laisser jouer l'exemple (pas de crochet « stop » dans Help.kt).
