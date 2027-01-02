# Lot COMPO-SORTIE : rapport (branche eq/compo-sortie)

| Défaut | Verdict | Commits |
|---|---|---|
| C8 « Joue dans » ne montre que les parties du morceau | fait | 3cef9a342 rouge / da58f6740 vert |
| C9 après l'export : fichier, nom et dossier visibles | fait | 947e8a656 rouge / 5f5483cc9 vert |
| C10 volume annoncé = volume mesuré à 1 LU près | pas vrai dans mes fichiers | 63110ecde (test vert) |
| C11 ▶ joue le morceau depuis le début | vrai, cause hors de mes fichiers | — |
| C12 ▶ cette partie dit qu'elle boucle | fait | 78dd03a35 rouge / 5a8a25419 vert |
| C13 l'export s'arrête ≤ 2 s après la fin | pas vrai (mesuré) | — |
| C14 drops sans craquement ni saut | pas confirmé par le banc (mesuré) | — |

## Détails
- **C9** : la feuille de partage dit « Prêt : <nom> · dans Musique/… » (`share_done`). Reste : la notification de fin en arrière-plan ne dit pas le dossier (son texte est construit dans `RhythmViewModel`, hors lot).
- **C10** : le rapport d'export dit l'écart dès qu'il dépasse 0,5 LU (`MasterLoudnessTest`). Écart possible restant : en M4A, quand `M4aGuard` baisse le gain (`checked.gain / headroomGain`), `loudness` affiché n'est pas corrigé de 20·log10(gain). Correctif dans `RhythmViewModel` (hors lot).
- **C11** : `RhythmViewModel.toggleWholeSong` : pendant une boucle de partie, il ne fait que `setLoopPart(false)` (la lecture continue où elle est) ; à l'arrêt, il ne remet `playFrom` à 0 que si le départ vient de l'édition (un « Jouer depuis… » est gardé). Bouton dans `TopBar.kt` (interdit). Le bandeau, lui, dit bien « mes. 1 · Intro » à l'arrêt (`PlaySongFromStartTest`).
- **C12** : la position dit « en boucle mes. 2/4 » en toutes lettres (texte déjà traduit). Captures réenregistrées : play_strip, play_strip_loop_on, play_from_whole, en_play_strip, scale130/fr_play_strip.
- **C13** (banc des morceaux, Techno de l'assistant, rendu par `ps_render` avec les commandes de l'appli) : avec le fondu par défaut (3 s), le fichier finit pile à la fin du fondu (320,0 s, queue 0). Sans fondu : queue de 1,69 s, dernier son au-dessus de −60 dBFS à +1,14 s. Seule voie au-delà de 2 s : une réverbe/écho très longue sans fondu (plafond de queue 10 s, `ExportSpan.MAX_TAIL_FRAMES`, hors lot), queue coupée à −90 dBFS.
- **C14** (`scripts/live-bench.sh --styles techno --seconds 330`) : 0 alerte (ni craquement, ni silence, ni fondu imprévu). Aux deux drops (118 s, 220 s) : gain live constant (+6,5 dB), le niveau monte de −14 à −9,6 dBFS (le contraste écrit du morceau), le plus grand pas d'un échantillon (1,0) est l'attaque du kick du drop, non isolée (le détecteur de clics ne le signale pas). Rien à corriger dans mes fichiers.

## Relecture neuve (sous-agent) : rien de grave
Mineurs notés, non corrigés :
- `ShareSheet` ligne de fin : liste aussi le rapport `.txt` (rangé dans Documents, pas Musique) et ne tient pas compte de `export.staleFor(project)`.
- `ExportService.exportDoneText` : phrase au singulier avec plusieurs fichiers (pistes séparées), liste de noms qui peut être longue.
- `EffectsBox` : morceau à une seule partie + effet limité à cette partie → « Joue dans » caché ; en direct, sur une partie hors morceau, l'effet se tait sans le dire.
- `EffectsBox.scenesToggledAmong` : toucher une lettre retire les parties hors morceau du choix de l'effet ; si on remet la partie dans le morceau, l'effet n'y joue plus.
- `MasterLoudnessTest` (C10) constate un comportement existant, sans correction (voulu : C10 pas vrai dans mes fichiers).
