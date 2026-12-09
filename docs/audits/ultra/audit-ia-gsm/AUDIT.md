# Audit « IA d'abord, GSM ensuite pour le moteur son »

Écrit le 2026-12-09 par un auditeur seul, sur `eq/audit-ia-gsm` (depuis l'intégration `4209a5a2`). Lecture et analyse seulement : aucun code touché, aucun siège lancé, aucune compilation. Chaque chiffre renvoie à un fichier ; ce qui est déduit est marqué « déduit ».

Question de Benjamin (2026-12-09) : « peut-on se fier d'abord aux testeurs IA pour le fonctionnement du programme en général, et ensuite tester sur le GSM seulement les améliorations du moteur son ? »

## Verdict

**Oui, à condition que le robot soit réparé d'abord (lot R2) et que trois seuils d'entrée soient tenus.** Aujourd'hui, la réponse est « pas encore » pour le robot sur téléphone (57 % de non mesurés en v26) et « oui déjà » pour les sièges IA sur le fonctionnement des écrans.

Trois choses resteront au GSM quoi qu'on répare : le son entendu (craquements, timbre du kick, latence, trous), la charge du vrai processeur, et la vie du téléphone (Bluetooth, écran éteint, sortie de l'appli, doigts).

## 1. Ce que les IA mesurent vraiment

Trois outils différents, à ne pas confondre.

### 1.1 Les sièges IA (tours 12 et 15)

Un sous-agent neuf joue une mission d'un niveau donné (0 à 4), en lisant l'écran en texte et en faisant des gestes ; l'oracle `seat-metrics` relit ses buts.

| Tour | Code | Sièges | Buts | Graves | Moyens | Finitions | Source |
|---|---|---|---|---|---|---|---|
| 12 A | `3c6abd3a5` | 8 (fr, ja, ar, de, hi, pt-BR, ko, en) | 22/24 | 0 | 15 | 35 | `eq/tour-12-a`, `sieges/tour-12/moitie-a/RAPPORT.md` |
| 12 B | `3c6abd3a5` | 8 (zh-CN, es, it, nl, pl, tr, id, fr) | 23/24 | 3 | 17 | non compté | `eq/tour-12-b`, `…/moitie-b/RAPPORT.md` |
| 15 A | `ec08163f2` | 8 (mêmes qu'en 12 A) | 22/24 | 0 | 12 (4 neufs) | 49 (27 neuves) | `eq/tour-15-a`, `…/tour-15/moitie-a/RAPPORT.md` |

Ce qu'ils trouvent bien, preuves dans ces rapports : textes faux ou non traduits (ar, ja, zh), boutons coupés en police 130 %, consigne du tuto qui ne suit pas l'étape, promesses non tenues (P025 : 5 onglets en Mode simple ; P120 : « → Pad » sans retour), enchaînements cassés (partage figé à 100 %, « Annuler » qui n'annule pas). Le tour 15 A retrouve 31 défauts du tour 12 sous le même numéro : la mesure se répète.

Leurs limites, mesurées :
- **Écart siège / oracle** : 5 sièges sur 24 où le siège dit « 3/3 » et `seat-metrics` dit « partielle » ou « non » (Dc, Ec, Fb au tour 12 B ; Bc, Cb au tour 15 A). Soit 21 %.
- **Siège fermé par le banc** : Ca (tuto pro) fermé au geste 53 puis 56, deux tours de suite, donc le tuto pro n'est pas jugé au-delà du chapitre 1.
- **Le siège n'entend rien** : il lit un texte. Ses remarques sur le son portent la marque `banc?: son` (Aa, Bb au tour 12 A) et vont au tri.
- **Le temps du banc n'est pas celui du téléphone** : exports de 215 s, 370 s, 2400 s dans les sièges ; `ERREURS-PASSEES.md` l. 74 note un défaut imputé à l'appli alors que le banc le causait (export de 306 s).
- **Le texte ment sur la forme** : `audit-banc2/SYNTHESE.md`, R1 : le siège lit « bouton » là où Benjamin voit une simple phrase.
- Consigne « gestes seulement » pas toujours tenue (Aa, Ca au tour 15 A ont lu des captures ou lancé des commandes).

### 1.2 Le robot dans l'appli, sur le téléphone de Benjamin (BenStudio Test)

| Version | Code | Recettes | Réussies | Ratées | Non concluantes | Non mesurées | Vraiment jugées |
|---|---|---|---|---|---|---|---|
| v25 | `3c6abd3a5` | 112 | 5 | 7 | 16 | 84 (75 %) | 12 (11 %) |
| v26 | `1cb4fdb9e` | 107 | 18 | 27 | 1 | 61 (57 %) | 45, dont 15 arrêtées par la garde CPU avant le geste : **30 jugées sur le fond (28 %)** |

Sources : `eq/tri-v26`, `tri-v26/NON-MESURES.md`, `CLASSEMENT.md` ; `tri-v25/NON-MESURES.md`.

Causes des non-mesurés en v26 :
- **Domino de fenêtres restées ouvertes (V26-01)** : 50 des 61. La Bibliothèque de sons reste ouverte après DIALOG-16 (26 recettes, n° 21 à 46) ; « Changer le son » du Pad Live après LP-29 (24 recettes, n° 84 à 107). En v25 le même domino, sur le choix du tuto, avait pris 99 recettes (V25-01, réglé par le lot R).
- **11 autres**, cause par cause : grande police (1), Mode simple (2), cases hors écran (3), partie introuvable (3), nom de pad (1), geste du tuto (1) : V26-04 à V26-09.
- **Garde CPU (V26-03)** : 15 recettes sans rapport avec le son notées « ratées » parce que la charge dépassait le seuil avant le geste.
- **Faux vert du carnet (V26-02, déjà V25-02)** : le carnet écrit « réussi » pour une recette non mesurée. C'est le défaut le plus grave pour la confiance : un vert peut ne rien prouver.

Audit du robot le même jour (`EN-COURS.md`, 10 h) : « NON en l'état », 3 bloquants (recettes jamais jouées par un test, temps trop courts donc faux rouges, toucher sans attente donc faux verts) ; le lot H3 en a traité une partie.

### 1.3 Le robot du banc et les tests de la CI

`scripts/bench/selftest.sh` (333 verts, 0 rouge, 116 sautés connus au tour 15 A), `tuto-sweep.sh`, tests d'écran et de logique. Fiables pour « ça ne casse pas » ; registre des instables tenu (`INSTABLES.md`). Ils ne disent pas si un humain comprend l'écran.

## 2. Ce que les IA ne mesurent pas, et la comparaison avec Benjamin

Tout ce qui suit vient de `docs/RETOURS.md` (l. 232 à 306) : trouvé par Benjamin, au téléphone ou à l'oreille.

| Trouvé par Benjamin | Date | Vu par une IA avant lui ? |
|---|---|---|
| « Ça craque en permanence » au lancement du moteur | 2026-11-30 | Non |
| Kick creux, « planche en bois » ; « la radio à côté » | 2026-11-30 | Non |
| Lo-fi 2 et boom bap 2 qui craquent ; craquement de fond boom bap | 12-02, 12-05 | Non |
| « Salade de kick » (jump up, liquid, neurofunk) | 12-0x | Non |
| « Ça plante deux fois » (v19) ; écran figé (v16, 83/240) | 12-0x | Non |
| Latence 92,8 ms, sortie partagée (v21) | 12-05 | Non (pas de micro hors téléphone) |
| Images lentes : Structure 49 %, Sons 48 % (v21) | 12-05 | Non |
| 11 styles « joue sans trou » rouges, écarts de 11 à 13 ms (v23) | 12-08 | Non |
| Charge Structure 77 à 98 % d'un bloc, 2 trous (v26, V26-10) | 12-09 | Non : mesuré par le robot **sur** le téléphone |

**Où l'IA a vu juste** : tout le fonctionnement des écrans (§ 1.1) ; 8 corrections constatées ensuite sur le téléphone au rapport v18 (`EN-COURS.md`, 15 h 2x : T10-PAD6, mo26, mo9, mo4, MISC-17, MISC-05, G-2, mo11).
**Où elle a raté** : les neuf lignes ci-dessus, soit tout le son réel et la charge réelle.
**Où elle a inventé** : les « réussi » sans mesure (V25-02, V26-02) ; 15 « ratés » de la garde CPU (V26-03) ; FIX-PADLIVE annoncé réparé et resté cassé sur le téléphone (`ERREURS-PASSEES.md`, 2026-12-05) ; l'export de 306 s imputé à l'appli ; le widener « raté » parce que Benjamin avait quitté l'appli (v23) ; deux défauts « à trancher » en v26 (V26-15 bibliothèque muette, V26-17 Pad Live muet 3 s) qui sont peut-être le robot.

## 3. Ce que le banc son couvre déjà hors téléphone

- **`scripts/host-tests.sh`** : le cœur du moteur compilé sur Linux, 54 fichiers de tests (`engine/host-tests/`) : rendu hors-ligne, timing à l'échantillon, ni NaN ni saturation, pas d'allocation, pas de `rand()` dans le cœur.
- **`scripts/live-bench.sh`** : chaque style joué avec les commandes de l'appli, par blocs de 96 échantillons comme le téléphone ; alerte sur fondu imprévu, silence en lecture, clic, NaN, gain hors plage ; niveau seconde par seconde ; ce que le téléphone garde des basses (passe-haut 300 Hz) ; l'outil se vérifie d'abord (`live_selftest.py`).
- **Charge (lots K, K2)** : budgets CPU lus contre une référence chronométrée dans le même passage (K : 10/10 verts sous charge, `1a78bb18`). K2 « bloqué » à 8/10 (`ab73d021`) : `moteur_v21_loadburst` et `charge_silent_strips_stay_in_budget` restent instables ; `master_cpu_budget` est retombé en CI 1099 (145 > 130), vert à la relance.

Donc hors téléphone on sait déjà dire : le son est le même qu'avant (≤ 0,001 dB, lot charge-moteur), pas de clic ni de silence dans le signal calculé, la charge relative monte ou baisse. On ne sait pas dire : ce que le haut-parleur fait du kick, si le téléphone tient le bloc de 8 ms, la latence, les craquements de la sortie.

**Réservé au GSM** : latence aller-retour ; trous réels (décrochages) ; craquements entendus ; timbre et niveau au haut-parleur et au casque ; charge du vrai processeur (Structure) ; Bluetooth coupé en pleine musique ; écran éteint ; retard au doigt.

## 4. Répartition et conditions

| D'abord par les IA | Ensuite au GSM |
|---|---|
| Écrans, textes, 15 langues, police 130 %, tablette | Le son entendu : craquements, kick, largeur |
| Tuto et guide pas à pas | Latence et trous |
| Promesses tenues ou non, parcours par niveau | Charge du vrai téléphone |
| Sauvegarde, export (le fichier existe, bon format, bonne durée) | Bluetooth, écran éteint, rotation, doigts |
| Non-régression du son calculé (`host-tests`, `live-bench`) | Un contrôle court des écrans que seul l'œil juge (un lien qui ne ressemble pas à un bouton) |

Conditions d'entrée pour dire « on se fie aux IA » sur une version :
1. `scripts/bench/selftest.sh` vert, sans dérogation (règle déjà dans `CLAUDE.md`).
2. Robot : **non-mesurés ≤ 10 %** des recettes, et **zéro « réussi » sans mesure** (aujourd'hui 57 % et V26-02 ouvert).
3. La garde CPU compte à part : une recette d'écran arrêtée par la charge est « non mesurée », pas « ratée ».
4. Sièges : écart siège / `seat-metrics` ≤ 1 par moitié (aujourd'hui 2 à 3), aucun siège fermé par le banc.
5. Banc son : aucun test du registre `INSTABLES.md` retombé sur les 3 dernières CI.

Les seuils 2, 4 et 5 sont une proposition de cet audit, à trancher par le chef.

À réparer d'abord, dans l'ordre :
1. **Lot R2 robot** (déjà proposé par le tri v26 : `Remise.kt`, `InAppDriver.kt`, `RecetteReprise.kt`, `Carnet.kt`, `Garde.kt`, `Feux.kt`) : fermer toute fenêtre avant chaque recette (V26-01), carnet honnête (V26-02), garde CPU à part (V26-03).
2. **K3** : les deux tests de charge encore instables, plus `master_cpu_budget`.
3. **Écart siège / oracle** : trancher les 5 cas ; faire tenir le tuto pro jusqu'au bout (siège Ca).
4. Garder la règle : une réparation reste « tentée » tant que le téléphone ne l'a pas constatée.

## 5. Partie GSM : ce que Benjamin teste, et seulement ça

Tout passe par BenStudio Test, menu « Autres tests » (libellés vérifiés dans `app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt` l. 470 à 476). Les seuils viennent de `Feux.kt`.

| # | Amélioration du moteur | Test | Gestes | Réponse attendue | Chemin vérifié |
|---|---|---|---|---|---|
| 1 | Charge et trous (V26-10, lots charge) | « Essai éclair », 5 min | Toucher, poser le téléphone | 0 décrochage, pire bloc sous 80 % (vert sous 50 %), écart de 4 blocs au plus | `EssaiEclair.kt`, `Feux.pireBloc`, `Feux.ecart` |
| 2 | Craquements, kick, largeur | « Questions à l'oreille », 10 min | Répondre ✅ ou ❌ à ce qu'il entend | ✅ partout ; un ❌ avec un mot suffit | `Oreille.kt` (questions casque, Bluetooth, doigts l. 80 à 97) |
| 3 | Sortie du haut-parleur | « Écoute au micro », 5 min | Pièce calme, volume monté, « Commencer » | Aucun rouge | `EcouteMicro.kt`, `BenTestActivity.kt` l. 266 |
| 4 | Tous les styles « sans trou » | « Tout tester », 1 h, sans rien toucher | Toucher, laisser le téléphone branché | Chaque « Style … » vert ; écran éteint et rotation verts | `ToutTester.kt` l. 37 à 51 |
| 5 | Latence (lot F, mis de côté par Benjamin) | Étape « Latence aller-retour » de « Tout tester » | « Autoriser le micro », volume monté | Vert sous 50 ms, rouge au-dessus de 70 ms | `ToutTester.kt` l. 46 et 261, `Feux.kt` l. 30 à 33 |

Le test 5 attend son « go » : Benjamin a dit le 2026-12-09 « La latence tu stop ça attendra ». Les tests 1 et 2 suffisent après chaque réparation du moteur ; 3 et 4 avant une version à garder.

Non vérifié ici : le chemin à la main « Mode pro, onglet Structure, morceau techno » pour V26-10 vient du tri v26, pas d'une relecture du code ; le test 1 le remplace.

## Limites de cet audit

- Un seul auditeur, pas de contre-lecture. Aucun siège ni test relancé : les chiffres sont ceux des rapports cités.
- Tour 15 moitié B et tour 15 libre n'avaient pas de rapport au moment de l'écriture.
- Le tableau du § 2 dit « non » quand aucun rapport d'IA lu ici ne signale le défaut avant Benjamin ; une trace ailleurs dans le dépôt a pu m'échapper.
