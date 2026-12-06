# Lot SON-NIVEAUX (note de suivi)

Mesure : `scripts/live-bench.sh` (écoute en direct), avec et sans `--packs` ; avant = c52cdeeb (base du lot).

## Grime 300 Hz et reggaeton niveau : pas une perte des mélodies M2
- Les chiffres « avant » de la fiche ne viennent pas de la même mesure : −11,9 est la bande 250–500 Hz du Drop exporté (`docs/son/banc/apres-G0.md`), −17,6 un niveau mesuré avec les packs ; les « après » (−17,4 et −22,1) sont l'écoute en direct sans packs.
- Preuve : grime et reggaeton remis temporairement comme avant M2 (87c2376f6), live-bench sans packs : grime 300 Hz −17,4 (identique), reggaeton −21,7 .. −10,9 (contre −22,1 .. −10,9 : 0,4 dB, le minimum est la toute fin du morceau).
- Avec les packs (ce que joue le téléphone) : grime 300 Hz −9,6 (cible ≥ −14 tenue), reggaeton −18,7 .. −11,1 (à 1,1 dB de −17,6). Aucune recette changée pour ces deux styles.
- Sans packs, la basse du grime est le 808 de remplacement (un sinus) : un essai « Basse ronde » en repli ne change rien (le 808 de remplacement joue quand même).

## Jungle : la boucle de break sous le kick
- `LoopSpec.db` (recette `"loop": {"db": …}`, −24 à 0, défaut −6) ; jungle à −12 dB. `scripts/packs/recipes_to_kotlin.py` lit ce champ.
- Leve du kick en direct avec packs (269 coups, détection lissée 10 ms : `ps_measure --punch` voit 673 faux coups sur le kick du pack qui ondule) : batterie + boucle 4,41 → 5,16 ; morceau entier 3,22 → 3,31.
- Constat hors lot : le vrai masque du kick dans le morceau est la basse (batterie + basse seules : 2,98 ; recette jungle, basse ronde du pack avec PUMP).

## Afrobeats
- `WizardMix.kickTrimDb(afrobeats)` reste +1 dB (KICK-STYLES l'a mesuré avec : 4,42) ; commentaire réécrit (kick libre x0x).

## Relecture neuve (sous-agent, sans grave)
- StyleRecipes.kt régénéré = identique au commit ; défaut −6 intact (seule la jungle porte `db`) ; `db` validé −24..0 par le script et branché sur le fader de la piste boucle.
- Mineurs laissés : le test prouve le câblage sur une copie de trap (pas un build jungle complet) ; aucun test ne fige le défaut `fader(LOOP_DB)` ; côté Kotlin `LoopSpec.db` n'est pas borné (seul le script borne) ; `fader` = 0,8·10^(db/40), donc −12 contre −6 ≈ 3 dB de gain linéaire, effet mesuré au punch (4,41 → 5,16).
