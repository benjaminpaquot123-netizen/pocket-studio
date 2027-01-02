# Le kick qui ne tape pas (lot KICK-PUNCH, 2026-12-02)

Retour de Benjamin, en écoutant la Retro techno composée par une IA en mode Pro (tour 12) : « Le kick, il tape pas du tout, du tout. »

Rôle : banc. Rien n'est corrigé ici, tout est mesuré. Chaque chiffre vient de la commande de rejeu (journaux sous `build/kick-punch/`).

## Rejouer tout en une commande

```
scripts/son/kick_punch.sh --out build/kick-punch
```

- Self-test de l'outil : `selftest.log` dans la sortie de la commande.
- Les 37 styles : `build/kick-punch/styles.tsv`.
- Le projet et ses variantes : `build/kick-punch/project.tsv`, plus `project/<variante>.render.json`.
- Options : `--skip-styles`, `--skip-project`, et `--table JSON_DIR OUT.tsv` pour refaire seulement le tableau. Le test se lance avec `python3 scripts/son/tests/test_kick_punch.py`.

### La mesure

On utilise le « rise » de `ps_measure --punch`, comme dans `scripts/son/son6_kick.py` : de combien de dB la puissance du mix monte dans les 40 ms après chaque coup, par rapport aux 100 ms qui finissent 20 ms avant le coup. Moins de 3 dB = faible.

### L'outil vérifié avant de mesurer

On fabrique un kick et un bruit de fond à des rapports connus. L'outil redonne :

| attendu | mesuré | coups trouvés |
|---|---|---|
| 0 dB | 0,00 | 38 sur 38 |
| 3 dB | 2,99 | 38 sur 38 |
| 6 dB | 5,96 | 38 sur 38 |
| 12 dB | 11,99 | 38 sur 38 |

## Le projet refait

Le projet du siège n'est pas sur la branche, seulement son rapport. Le banc refait donc un projet équivalent parti de zéro, comme un nouveau projet de l'appli :

- **Pistes** : batterie, acide, synthé, accords Do-Mi-Sol, basse en Do sur les contretemps, arpège Mib-Sol-Sib.
- **Tempo** : 128 BPM.
- **Parties et ordre** : quatre parties A à D, dans l'ordre du rapport (A×8, B×8, D×4, C×4, B×8, D×4, C×4, B×8, A×1).
- **Sortie** : « Club ». Le projet est exporté par l'appli (`scripts/real-projects.sh`).
- **Résultat** : 183,8 s, −8,2 LUFS (le siège avait 180,9 s et −8,1 LUFS).

Écarts avec le morceau du siège :

- 128 BPM, comme le demande la fiche (le rapport du siège ne donne pas de tempo).
- Le synthé garde son son par défaut, et l'acide joue un motif fixe.
- Le rapport du siège ne donne pas le motif de batterie : le banc a choisi le sien (Kick 1 sur 1-5-9-13, Kick 2, clap, charleston fermé sur les 16 pas, charleston ouvert). Il n'y a pas de tom joué en direct.
- La partie D garde les accords et l'arpège (chez le siège, seul le synthé restait).
- Les coups ne sont pas pris dans le kick rendu seul. On les repère sur un rendu à part du même projet, où un charleston fermé très court joue seulement les pas du Kick 1. La raison est la cause n° 1 : ce kick-là n'a pas d'attaque que le détecteur trouve.
- Les 37 styles passent par `scripts/song-bench.sh` (`--no-tracks --no-bass`), le chemin branché sur `--punch`, au lieu de `scripts/live-bench.sh`.
- `real-projects.sh` finit en erreur sur les variantes « repères » et « kick seul » : leur break est silencieux et son contrôle d'export le refuse. Leurs commandes sont quand même écrites et mesurées.

## 1. Quel kick joue, et de combien il soulève le mix

- **Le kick qui joue** : le kick de synthèse du kit v1, celui de tout projet parti de zéro (le projet n'a aucune voix de pad). Il est réglé à 47 Hz, avec une descente ×3,2 en 35 ms, un déclin de 0,42 s et un clic de 0,35. Il passe ensuite dans une saturation `tanh(2,2·x)` (`C/DrumKit.cpp`, lignes 77 et 121).
- **Dans le morceau** : le kick soulève le mix de **1,17 dB** à chaque coup (325 coups). Dans la batterie seule, il ne la soulève que de 2,37 dB.
- **Le morceau en un geste du style retro_techno** : **3,14 dB** dans le Drop (212 coups) et 14,37 dB dans la batterie seule. Ce morceau-là reçoit le kick du style, un kick enregistré libre (CC0).

## 2. Ce qui lui mange son punch : un essai par cause

Pour chaque essai, on enlève une cause et on remesure. La batterie seule mesure le kick contre le reste de la batterie. La colonne « avant la sortie » est le même rendu, sans le limiteur de la sortie.

| essai | le kick soulève le mix | batterie seule | avant la sortie | travail du limiteur (drive) | LUFS |
|---|---|---|---|---|---|
| morceau tel quel | **1,17 dB** | 2,37 | 2,53 | 4,17 dB | −8,22 |
| sans basse ni acide (rien entre 40 et 120 Hz) | 1,99 | 2,37 | 3,37 | 3,76 dB | −8,06 |
| sans la sortie « Club » | 2,09 | 3,14 | 2,53 | 0 | −10,31 |
| kick plus fort (+2 dB) | 2,09 | 2,90 | 2,97 | −0,22 dB | −8,04 |
| place faite au kick (le kick baisse la musique) | 1,84 | 2,37 | 3,18 | 3,79 dB | −8,07 |
| **le kick du style à la place** | **2,50** | **13,44** | **6,48** | 9,84 dB | −9,72 |

Le kick rendu seul, toujours avec les coups repérés :

| essai | le kick se soulève au-dessus de sa propre traîne |
|---|---|
| kick du kit v1, sortie « Club » | **3,64 dB** |
| kick du kit v1, sans la sortie | **3,61 dB** |
| kick du style | plus de 50 dB (54,47 : sa traîne s'éteint avant le coup suivant) |

Ce qui est prouvé :

1. **Cause principale : le son du kick lui-même.** Même tout seul, le kick du kit v1 ne monte que de 3,6 dB au-dessus de sa propre traîne, avec ou sans « Club » (3,64 contre 3,61). C'est un bourdon : à 128 BPM, sa traîne vaut encore environ un tiers de son attaque quand arrive le coup suivant. Le calcul : e^(−0,469/0,42) ≈ 0,33, et la saturation tanh rapproche encore la traîne de l'attaque. Avec le kick du style à sa place, le kick ressort de 13,44 dB dans la batterie au lieu de 2,37, et de 2,50 dB dans le mix au lieu de 1,17. Aucun autre essai ne fait autant.
2. **La sortie « Club » mange près de la moitié de ce qui reste (0,92 dB).** Sans elle, on passe de 1,17 à 2,09 dB. Avec le kick du style, on a 6,48 dB avant la sortie et 2,50 dB après : le limiteur pousse alors de 9,84 dB et enlève 4 dB de punch.
3. **La basse et l'acide sous le kick** : sans eux, on passe de 1,17 à 1,99 dB, soit +0,8 dB. C'est une vraie cause, mais secondaire.
4. **Le niveau de la piste** : +2 dB au kick donnent 2,09 dB (+0,9 dB), mais le kick reste sous 3 dB.
5. **Aucune place faite au kick** : la baisse de la musique sous le kick donne 1,84 dB (+0,7 dB), pas plus. Sur un kick sans attaque, il n'y a rien à dégager.

## 3. Quel kick reçoit un projet parti de zéro (Simple et Pro)

C'est le même dans les deux modes : **le kick de synthèse du kit v1, pas celui du style**.

- « Partir de zéro » (`A/ui/AppRoot.kt`, ligne 1062) et « Projet vide » (ligne 328) passent tous les deux par `ProjectsViewModel.create` (`A/projects/ProjectsViewModel.kt`, ligne 176). Le mode Simple ou Pro ne change que le mode de l'écran, pas le projet.
- Le projet vient de `Project.asNewProject()` (`M/Project.kt`, ligne 890). Il a `kitVersion = KIT_V1` par défaut (ligne 88) et aucune voix de pad (`padVoices` vide).
- Un projet vide n'a pas de style. Les kicks des styles (`M/StudioDrums.kt`, `FREE_KICKS` et `kickVoice`) ne vont qu'aux morceaux faits en un geste ou par l'assistant (kit v3).
- Le projet refait le montre aussi : « kitVersion » est absent du projet et aucune voix de pad n'est posée.

## 4. Les 37 styles : de combien le kick soulève le mix (morceau en un geste)

Mesuré sur la partie principale : la plus forte où le kick joue. Classé du plus faible au plus fort.

| rang | style | partie | le kick soulève le mix de | batterie seule | verdict |
|---|---|---|---|---|---|
| 1 | phonk | Refrain | 0,09 dB | −0,06 | faible |
| 2 | jungle | Drop | 2,25 dB | 3,35 | faible |
| 3 | liquid_dnb | Drop | 2,27 dB | 4,77 | faible |
| 4 | deep_house | Drop | 2,33 dB | 13,87 | faible |
| 5 | pop | Refrain | 2,67 dB | 16,87 | faible |
| 6 | afrobeats | Refrain | 2,71 dB | 14,26 | faible |
| 7 | gabber | Drop | 2,77 dB | 4,50 | faible |
| 8 | techno | Drop | 3,09 dB | 16,19 | ok |
| 9 | disco | Drop | 3,11 dB | 10,43 | ok |
| 10 | retro_techno | Drop | 3,14 dB | 14,37 | ok |
| 11 | acidcore | Drop | 3,17 dB | 4,92 | ok |
| 12 | speed_garage | Drop | 3,17 dB | 13,80 | ok |
| 13 | trance | Drop | 3,32 dB | 13,12 | ok |
| 14 | dubstep | Drop | 3,35 dB | 10,39 | ok |
| 15 | amapiano | Drop | 3,57 dB | 12,27 | ok |
| 16 | tech_house | Drop | 3,61 dB | 15,34 | ok |
| 17 | reggaeton | Post-refrain | 3,71 dB | 5,42 | ok |
| 18 | drill | Refrain | 3,85 dB | 4,74 | ok |
| 19 | dnb | Drop | 3,86 dB | 9,79 | ok |
| 20 | detroit | Drop | 3,93 dB | 15,87 | ok |
| 21 | grime | Refrain | 4,09 dB | 14,48 | ok |
| 22 | trap | Refrain | 4,10 dB | 4,57 | ok |
| 23 | house | Drop | 4,29 dB | 11,48 | ok |
| 24 | synthwave | Refrain | 4,44 dB | 17,82 | ok |
| 25 | jersey_club | Refrain | 4,89 dB | 6,32 | ok |
| 26 | uk_garage | Refrain | 5,15 dB | 11,16 | ok |
| 27 | acid_house | Drop | 5,28 dB | 17,16 | ok |
| 28 | minimal | Drop | 5,28 dB | 19,24 | ok |
| 29 | lofi | Refrain | 5,30 dB | 20,70 | ok |
| 30 | afro_house | Drop | 5,62 dB | 13,76 | ok |
| 31 | boom_bap | Refrain | 6,02 dB | 15,34 | ok |
| 32 | acid_techno | Drop | 6,21 dB | 19,29 | ok |
| 33 | hard_techno | Drop | 6,24 dB | 12,83 | ok |
| 34 | industrial_techno | Drop | 6,25 dB | 7,52 | ok |
| 35 | neurofunk | Drop | 6,66 dB | 11,00 | ok |
| 36 | riddim | Drop | 6,93 dB | 9,75 | ok |
| 37 | jump_up | Drop | 9,38 dB | 16,83 | ok |

**Le kick ne dépasse pas dans 7 styles sur 37** : phonk, jungle, liquid_dnb, deep_house, pop, afrobeats et gabber.

- Pour phonk, jungle, liquid_dnb et gabber, le kick est déjà faible dans la batterie seule (moins de 5 dB). Le kick ou la batterie est à revoir.
- Pour deep_house, pop et afrobeats, le kick tape dans la batterie (plus de 13 dB) mais se perd dans le mix et la sortie.
- Juste au-dessus du seuil, on trouve techno, disco et retro_techno (3,09 à 3,14 dB).

## 5. Corrections proposées (rien n'est corrigé ici)

1. **Un projet parti de zéro reçoit un kick qui tape** (cause principale).
   - Correction proposée : donner au projet neuf le kit v3 (le kick studio court de l'assistant), ou un kick enregistré libre posé en voix de pad sur le Kick 1. À défaut, raccourcir le kick du kit v1 (déclin 0,42 s vers environ 0,2 s) et baisser sa saturation (2,2 vers environ 1,5) : la traîne doit retomber avant le coup suivant.
   - Fichiers : `M/Project.kt` (`asNewProject`), `A/projects/ProjectsViewModel.kt` (`create`), ou `C/DrumKit.cpp` (lignes 77 et 121). Toucher au kit v1 change aussi tous les anciens projets : le passage par le projet neuf est plus sûr.
   - Phrase d'acceptation : « Je crée un projet vide, en Simple comme en Pro, je pose quatre kicks : chaque coup claque nettement, même quand la basse et l'acide jouent. »
   - Mesure : le kick seul monte de plus de 12 dB au-dessus de sa traîne (aujourd'hui 3,6), et le morceau refait dépasse 3 dB (aujourd'hui 1,17).
2. **La sortie « Club » garde le coup du kick.**
   - Constat : avec un kick qui tape, le limiteur pousse de 9,84 dB et enlève 4 dB de punch (6,48 avant, 2,50 après).
   - Correction proposée : une attaque plus lente ou un léger étage d'écrêtage avant le limiteur pour les transitoires graves, ou une cible « Club » qui pousse moins quand le kick dépasse. Il faut garder la même sonie.
   - Fichiers : `C/MasterChain.h`/`.cpp`, `M/LoudnessTarget.kt`.
   - Phrase d'acceptation : « En sortie Club, mon kick tape autant qu'en sortie normale, et le morceau reste aussi fort. »
3. **La basse et l'acide laissent la place au kick** (+0,8 dB mesuré).
   - Correction proposée : dans un projet neuf, la basse et l'acide baissent un peu sous le kick (la clé de sidechain au Kick 1, déjà possible).
   - Fichiers : `M/Project.kt` (`asNewProject`), `M/guide/GuideActions.kt`.
   - Phrase d'acceptation : « Quand la basse joue avec le kick, j'entends toujours chaque coup du kick. »
4. **Les 7 styles faibles**, phonk le premier (0,09 dB) : revoir le kick et sa place pour chaque style.
   - Fichiers : `M/StudioDrums.kt` (`FREE_KICKS`, `kickVoice`) et `M/StyleRecipes.kt`.
   - Phrase d'acceptation : « Dans le morceau en un geste de chaque style, le kick s'entend sur chaque temps du refrain ou du drop. »
   - Mesure : plus de 3 dB par `scripts/son/kick_punch.sh` pour chaque style.
