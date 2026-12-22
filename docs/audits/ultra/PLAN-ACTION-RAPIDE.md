# Plan d'action rapide (2026-12-22)

Benjamin, 2026-12-22 : « Ok d'accord. Rédige le plan d'action pour gagner au max de temps et fait le appliquer direct. »

Écrit par la discussion « Réparation rapide sans quota » (sans fiche), pour le chef d'orchestre : lui seul ouvre les lots, écrit les règles et pousse sur l'intégration. Chiffres et raisons : `docs/audits/ultra/METHODE-RAPIDE.md`. Tous les gains sont des prévisions du modèle, aucun n'est mesuré.

## 1. Déjà appliqué par le chef : rien à refaire
- `dc3063b68` : le relais (un lot s'ouvre sur la tête finie de celui qu'il attend), la porte à trois lots, plusieurs lots banc à la fois.
- `9372a5c43` et `80db2c530` : le mode vitesse, dix réparateurs plus trois discussions de paquet, l'accord permanent pour Fable, le prix qui ne décide plus, quatre ouvertures à la fois (à l'essai).
Prévision : d'environ 40 h au rythme de la nuit à environ 23 h.

## 2. Ce qui reste, rangé par temps gagné
Cinq lots, fiches prêtes sous `docs/lots/`, fichiers vérifiés libres sur `80db2c530` (`scripts/bench/lots-ouverts.sh rep --libres`), aucun fichier commun entre eux.

| Rang | Lot (fiche) | Ce qu'il change | Gain prévu | Quand |
|---|---|---|---|---|
| 1 | `REP-BANC-PORTE-LARGE` | La porte d'un paquet (portail et pré-vol) se joue en morceaux sur trois ou quatre machines ; l'entrée exige tous les verts sur le même code | Porte de 135 min à moins de 60, puis 30 à 40 | Tout de suite |
| 2 | `REP-ROUGES-APPROOT` | Les tests rouges de la plus longue chaîne (APPROOT, T17-RETOUR, T17-ANNULER, T17-FEUILLES) s'écrivent d'avance, par une discussion « tests seulement » | Fait sauter le plancher de 13,1 h (la plus longue chaîne d'écriture) | Tout de suite (fichiers neufs seulement) |
| 3 | `REP-BANC-RELANCE` | Un test qui tombe puis passe à sa seule relance ne rougit plus la CI ; un nom d'artefact par tentative | 11 paquets rouges sur 33 venaient d'un test instable | Premier siège libre |
| 4 | `REP-BANC-ETIQUETTE` | La garde transverse joue tout test étiqueté, sans liste à tenir | 17 paquets rouges sur 33 venaient d'un test transverse non joué | Premier siège libre |
| 5 | `REP-BANC-INSTABLES` | Les deux tests instables encore ouverts (`LiveSongRecorder`, `WizardPlainWordsTest`) | Retire les deux derniers faux rouges connus | Premier siège libre, sur Fable (cause pas claire : le signaler à Benjamin en une ligne) |

Rang 1 seul : vers 16 à 17 h. Avec les rangs 3 à 5 : vers 14 h. Avec le rang 2 en plus : 10 à 11 h.

## 3. Ordre des sièges (dans le plafond écrit, sans changer de règle)
1. Le chemin critique d'abord : AIDE et MOTS (ouverts), puis APPROOT en relais dès leur « fini », puis T17-RETOUR, T17-ANNULER, T17-FEUILLES, chacun avec ses rouges d'avance.
2. Puis les rangs 1 et 2 du tableau, avant tout lot de réparation hors du chemin critique.
3. Puis les rangs 3, 4 et 5, aux sièges qui se libèrent.
4. SYNTHE après MOTS (`synth.json` commun) ; chaque suivant s'ouvre au « fini » de son prédécesseur, en relais.
Question posée à Benjamin le 2026-12-22 : compter ces lots d'outils à part des dix (quatre au plus). S'il dit oui, les cinq s'ouvrent tout de suite, deux par deux.

## 4. En attendant l'outil
- Pas de porte parallèle faite à la main : 21 des 40 dernières lignes de `ERREURS-PASSEES.md` sont des fusions hors portail. D'ici l'entrée de `REP-BANC-PORTE-LARGE` : paquets de trois, trois discussions de paquet, un seul self-test par paquet (REP-BANC-REJEUX, ouvert).
- Jamais deux CI complètes sur le même sha (CI 1206 et 1207) ; un pré-vol ne se rejoue que si la tête a changé.

## 5. Mesurer, pour savoir si ça marche
Dans `docs/audits/ultra/EN-COURS.md`, une ligne par paquet : première fusion, « pré-vol vert », entrée ; et pour chaque lot, son attente entre « fini » et entrée. Cibles : porte sous 60 min dès les premiers morceaux joués ailleurs, puis 30 à 40 min. Si trois paquets de suite restent au-dessus de 60 min avec l'outil : on mesure quel morceau traîne avant de commenter.

## 6. Après les réparations
Couper les deux fichiers chauds, `AppRoot.kt` (5 lots) et `RhythmViewModel.kt` (4 lots) : un lot par fichier, seul sur son fichier, quand plus aucun lot de réparation n'y touche.

## 7. Ce qui ne bouge pas
Self-test, rejeux, garde transverse, pré-vol et relecture neuve restent tous joués, sur le code qui entre. CI complète verte avant `main`, avant toute APK et toute BenStudio Test. Pas d'APK sans le « go » de Benjamin. Un fichier = un seul lot ouvert côte à côte. Rien sur une base rouge, aucun test sauté.

## 8. Règles des outils neufs
Chaque fiche demande à son équipe le texte de sa règle d'usage dans son « fini » ; le chef l'écrit, datée, à l'entrée du paquet. Pour la relance, le texte cite la phrase de « Paquet » qu'il remplace (« son lot banc s'ouvre aussitôt »).

## Ce qui n'est pas vert
- Aucun des cinq lots n'est ouvert à l'heure où ce plan est écrit.
- Tous les gains sont des prévisions ; la porte à 30 ou 40 min est déduite, pas mesurée.
- La cause de `LiveSongRecorder` n'est pas connue (pas reproduite en 39 passages) : le lot peut finir « bloqué : pas reproduit ».
- Les rouges d'avance sont un essai : un défaut dont le test dépend d'un lot d'avant restera sans test.
- Les lots d'outils prennent des sièges aux réparations hors chemin critique tant que Benjamin n'a pas répondu à la question du § 3.
