# SON-STYLES-3 : note de suivi

Lot : jungle (arrangement, kick), afrobeats (kick), mélodies boom_bap / drill / lofi, textes phonk / grime / EN.

## Mesures

| Défaut | Avant | Après |
|---|---|---|
| 1. Jungle : pistes jouées en même temps au Drop le plus chargé (morceau en une touche) | 13 | 10 (la ride part éteinte, le lead aussi ; la basse attend le Drop ; plus de couche Sub sous la basse ronde, déjà grave) |

## Punch du kick en direct (avec packs)

Outil : kick seul isolé (chaque pad sur sa tranche, tous muets sauf le kick, batterie en solo), coups lus sur une enveloppe lissée 10 ms ; montée = puissance du mix 40 ms après chaque coup contre 100 ms avant. Méthode différente de SON-NIVEAUX : on compare avant / après avec le même outil.

| Mesure | Avant | Après |
|---|---|---|
| Jungle, morceau entier | 4.21 dB | 5.31 dB |
| Jungle, batterie + basse | 4.08 dB | 5.20 dB (basses −3 dB, `BASS_TRIM_DB`) |
| Afrobeats, morceau entier | 2.36 dB (crête −1.2 dBFS) | 5.45 dB (crête −1.19 dBFS) |

Défaut 2 : basses de la jungle 3 dB en arrière (`WizardMix.BASS_TRIM_DB`). Banc sans alerte. Basse seule après : −2.68 dB ; batterie seule : 7.86 dB. Mon outil ne donne pas les mêmes chiffres que SON-NIVEAUX (3.22 / 2.98 avant) : avant et après sont mesurés avec le même outil. `KickInTheMixTest` (hors liste, mais il fige les clés de `BASS_TRIM_DB`) suit le changement.

Défaut 3 : avec les packs, l'afrobeats prend le kick de la bibliothèque déjà joué par le boom bap (`lib:sel_boom_bap:kick`, chaud et rond) ; son ancien kick de pack passe en couche sous lui avec les deux voix du kit. Essais sans effet avant ça : gains des pads du kick jusqu'à ×1.78 (≤ 2.78 dB), basse −3 dB et duck plus fort (2.35 : la saturation du direct remonte et compense). Banc sans alerte. Garder l'ancien kick en couche évite d'ôter un son de la liste des sons embarqués (`app/build.gradle.kts`, hors liste) : sans couche, 5.16 dB.

Défauts 4 à 6 : les trois mélodies sortent du piano (Piano FM, famille « Pluck », servait trois styles). Boom bap → « Cordes » (nappe), drill → « Essaim » (chœur synthétique, Plaits), lofi → « Lead filtré » (lead doux, Plaits) ; chaque son ne sert qu'un style de la vague. `MelodyVarietyTest.theRedoneMelodiesLeaveThePiano` (rouge f21793a7, vert 598c4d9b). Astuces, guides et 14 catalogues suivent ; choix notés dans `docs/sons/melodies/CHOIX.md`.

Défauts 7 à 9 : astuce de la nappe phonk sans « sous la cloche » (« sous la voix robot »), lead grime « glacé et carré » → EN « icy and tight », carte « Petite pièce » du grime avec son propre texte (Supersaw, voix du MC) dans les 14 langues. `HipHopRecipesTest` (rouge 020ec4b7, vert f0ff5791).

## Banc en direct (live-bench), avant (f3b6608a) / après

5/5 styles sans alerte dans les quatre passages. Niveau = court terme min .. max (dBFS) ; basse au téléphone 300 / 200 Hz.

| Style | Avec packs, avant | Avec packs, après | Sans packs, avant | Sans packs, après |
|---|---|---|---|---|
| jungle | −19.2 .. −9.4 ; −11,1 / −7,7 | −20.4 .. −8.8 ; −13,5 / −10,4 | −19.2 .. −8.7 ; −12,9 / −3,4 | −20.7 .. −9.1 ; −12,3 / −3,1 |
| afrobeats | −23.3 .. −10.6 ; −7,8 / −6,0 | −23.2 .. −10.5 ; −7,4 / −5,6 | −22.1 .. −11.2 ; −3,4 / −0,7 | −22.3 .. −11.2 ; −3,4 / −0,7 |
| boom_bap | −22.7 .. −8.1 ; −16,0 / −11,6 | −22.7 .. −8.1 ; −16,0 / −11,6 | −18.6 .. −11.7 ; −3,4 / −0,2 | −18.8 .. −11.9 ; −3,4 / −0,2 |
| drill | −16.9 .. −10.1 ; −8,8 / −6,0 | −17.3 .. −10.4 ; −8,8 / −6,0 | −18.7 .. −10.1 ; −8,7 / −6,0 | −18.3 .. −10.6 ; −8,7 / −6,0 |
| lofi | −27.3 .. −9.2 ; −16,3 / −12,1 | −27.3 .. −9.2 ; −16,3 / −12,1 | −22.5 .. −13.6 ; −9,3 / −2,5 | −22.9 .. −13.8 ; −9,3 / −2,5 |

Basse au téléphone de la jungle avec packs : −13,5 (cible ≥ −14), plus bas qu'avant puisque les basses reculent de 3 dB (défaut 2, voulu).

## Écoute

Page privée, un MP3 par style (40 s avant, 1 s, 40 s après, avec packs, fenêtre la plus forte du morceau) : https://claude.ai/artifact/Harp6dAaxWdxtx26ze9gDn

## Vu, hors liste

- L'astuce du lead phonk parle encore de la cloche alors que le lead joue la « Voix robot » (texte à revoir dans une prochaine vague).

- Relecture neuve : rien de grave. Petit point : la carte du guide jungle « Un kick court par-dessus la 808 » parle de 808 alors que la basse jungle est la « Basse ronde » (prochaine vague).
