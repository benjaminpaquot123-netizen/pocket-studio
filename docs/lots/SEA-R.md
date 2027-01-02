# Lot SEA-R (branche eq/l33-sea, base 083816a3)

Correcteur, 2026-12-08. Pour chaque défaut : un commit « rouge » (test ciblé qui échoue), puis un commit « vert ».

| Défaut | Phrase d'acceptation | Correction | Test | État |
|---|---|---|---|---|
| SEA-38 | Quand je choisis un nouveau son pour la mélodie, je l'entends tout de suite. | `RhythmViewModel.applySynthPreset` joue une note courte, comme un son Plaits le faisait déjà | `SeaRNewSoundHeardTest` | tenté |
| SEA-87 | Quand je vois « G 30 », « D 45 », « FX » sur les pads, une aide me dit ce que ça veut dire. | `RhythmScreen` : une ligne d'aide sous les pads quand un badge est affiché ; nouvelles clés dans les 14 `rhythm.json` | `SeaRPadBadgesHelpTest`, capture `app/screenshots/sea-r/rhythm_pad_badges_help.png` | tenté |
| SEA-19 (octave) | L'octave affichée correspond aux touches. | `SynthScreen.Key` dit l'octave comptée comme le sélecteur (« Octave 3 » joue « Do 3 ») | `SeaROctaveKeysTest` ; `AccessibilityAuditTest` attendait « Do 4 » : remplacé par « Do 3 » | tenté |
| SEA-19 (noms) | Les noms des pistes sont ceux de ma chanson. | Pas corrigé ici : la frise traduit déjà (`DefaultNames.shown`), mais les puces de pistes (`session/SongChords.kt:188`), la barre de pistes et `DefaultNames` (project-model) gardent le nom brut. Ces fichiers ne sont pas dans la liste du lot. | — | bloqué hors liste |
| SEA-32 | Quand je touche « écouter juste avant le premier grand moment », la lecture part juste avant ce moment, pas de l'intro. | `RhythmViewModel.listenFromDrop` : pendant la lecture (le bouton du Guide), il relance depuis 8 mesures avant le Drop au lieu de seulement arrêter | `SeaRListenBeforeDropTest` (+ `FirstListenPlayTest` inchangé) | tenté |

Limite SEA-32 : la lecture part au début d'une partie. Une chanson dont l'intro est une seule longue partie avant le Drop part donc toujours du début de cette partie ; partir au milieu d'une partie demande le moteur (interdit à ce lot).

`scripts/bench/garde-transverse.sh` n'existe pas sur cette branche.

## Relecture neuve (sous-agent, 2026-12-08)
Rien de grave. Points mineurs laissés :
- SEA-38 : l'état « lecture » est lu avant les 30 ms d'attente de la note d'essai (rare : un ▶ dans ces 30 ms fait sonner le Do par-dessus).
- `SeaRNewSoundHeardTest` : view model hors ViewModelStore (sans effet grâce au garde `isAvailable`).
- `SeaRPadBadgesHelpTest.noBadgeNoExtraHelp` ne vérifie que l'absence de la phrase « FX ».
- « FX : le pad a ses propres effets » suit `hasOwnFx`, qui compte aussi un volume changé (comme le badge lui-même).
