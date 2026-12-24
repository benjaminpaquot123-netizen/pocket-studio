# Paquet 50 : préparation (PRÉPA-50)

Notes seulement, jamais fusionnées. « PRÊT » = `pre-vol.sh c18t NN` sur la tête poussée, contre eff2db58a8, 24 décembre. « une fois … entrés » : prouvé sur une copie jetable où ces lots étaient fusionnés.

| Lot | Tête | Pré-vol |
|---|---|---|
| 12 | e25e5560a23a998da762c1245b2aaf05062189bc | entré |
| 14 | d0d7de634148418c87162bb60047af4827274882 | entré |
| 30 | a73341a84859ce1e03d3fe74392de1a20c9096c9 | entré |
| 93 | f41a7de7732ac07542b1e8ca9678d3fd9a335014 | entré |
| 19 | 8a764ca4b2f7c46ed5f84217585f085d7e47a31f | entré |
| 92 | ee418de5dcd4dfd7b9a2d015e4f5981e8ab77357 | entré |
| 20 | 4976c91965daf54f7feab6fc13bc3210f898e79e | entré |
| 31 | babf63f869ce1e8d5a64d7167a9446bc75ee393e | entré |
| 46 | 71ba23107ddf907ffb72b42f7557622b17f3155c | entré |
| 67 | 3b50f3c9dd4722b065b92d1a24e66c6dbd927de9 | entré |
| 21 | 74d45980ec044adae0fd6abb34f3491a5b4730a2 | entré |
| 32 | fce71874a8fa584958c9c7578f0dd3d5bdd3f8eb | entré |
| 63 | a30ba0d9cff35ac36feb3b9cf06ef1a75520a5e1 | entré |
| 59 | 28ea5cbb21b0b5e9a042985709a7a6513b60f3cf | entré |
| 61 | 57f587ceefad2e2d25a6ddbcb02127f5e560d053 | entré |
| 36 | 787eb2bc9cbf6eaa231d8b3f4b699ee00b37518b | entré |
| 58 | 565eba5ea9bcbfc9fa10895c25489b776adc8d35 | entré |
| 48 | b42d52877081e4f3c9e0757cd952cd048aee42f7 | PRÊT dès maintenant |
| 60 | 07ff357cbcc67a585301faead1e8f8402055e121 | PRÊT dès maintenant |
| 62 | 6af9e50683b501e6c8f4b2bf6cb94ea7e888cad4 | PRÊT dès maintenant |
| 70 | 22b7d2f8a863eac8c342419354409f6f92e9c2ca | PRÊT dès maintenant |
| 75 | 355ef486e20c1020f02c267157e973a5ead4d8c5 | PRÊT une fois 48 entré |
| 51 | f3019655dfc5d100133fe460a6a1acee4a207825 | PRÊT une fois 48 entré |
| 55 | 0ab8ed281b4b6ce0fd3056f804eb2c1c95739bed | PRÊT une fois 48, 75, 51 entrés |
| 34 | 9389e9d2ee789986da45c4586492a4b73d5631e8 | PRÊT une fois 48, 75, 51 entrés |
| 27 | 3866c2c4f4849926c41c44db20ee915beeaf556d | PRÊT une fois 48, 75, 51, 55, 34 entrés |
| 37 | d4df58896cb3076d7cd4c64535e49b496e26e21a | PRÊT une fois 48, 75, 51, 55, 34 entrés |
| n1 | dbc5e933b735cdfc91252a27588fae9a9d95d80a | PRÊT une fois 48, 75, 51, 55, 34, 27, 37 entrés |
| 78 | a22f3d172fbcaeba2654483d3f853392b54ebc6b | RECALÉ : conflit `PadLiveScreen.kt` ; attend 66, 68, 70, 80 |
| 50 | 5ed4d32059fc27397d936d954356a737b3bc5975 | RECALÉ : conflit `PadLiveScreen.kt` ; attend 26, 66, 72, 80 |
| 33 | 169683afecab0f0658cc795c4b4ad0b884a92fe4 | RECALÉ : `RemixScreen.kt` partagé avec 57a ; attend 48, 51, 55, 75, 72, 80 |
| 69 | 96da18e370af4e7954d4d1e5bcf0f787c131ce4f | RECALÉ : `PartIntents.kt` partagé avec n3 ; attend 68 |
| 53 | 6b6473f69e47a569b76d42666c4cc3f01d29397a | RECALÉ : siège c53/b, chapitre 2 bloqué, 1 bloquant neuf apporté par V1-256 ; conflit `PadLiveScreen.kt`, fichier partagé avec 11, lots empilés pas encore entrés |

## Notes

- 59 à 63 : relecture neuve des fusions de 01 et 10, 0 bloquant, 0 grave, sans compilation : la CI du paquet reste à passer.
- 62, moteur : couches d'un pad rogné de 50 à 75 %, échantillons entendus 1200 / 600 / 2400 avant, 1200 / 2400 / 9600 après (mesure faite après coup, sur le code d'avant).
- 61 : moyen connu, antérieur (« Coller » peut enlever la dernière note de la mesure copiée, `NoteEdits.kt:151`).
- 63 : libellé `TutoGridLine` plus long (`RhythmScreen.kt:980`), rendu non regardé.
- 36 : relecture neuve de la fusion de 63, 0 bloquant, 0 grave ; un mineur neuf : la tuile « Cymbale » cochée du pad 13 peut désigner la voix du kit et non le son façonné (`KitAndPadSheets.kt:219-222`).
- À voir avant la CI : `I18nCatalogTest#noTranslationIsLeftUnused` devrait être rouge selon les relectures (non lancé) ; `scripts/i18n/purge-orphans.py`.

## Sièges de contrôle

- 36 : self-test vert (343 verts, 0 rouge), balayage 0 grave, sièges a (ch. 1 à 13) et b (ch. 6 à 13) finis, 0 bloqué, 0 grave. Écart : plusieurs gestes enchaînés dans un même appel, 27 fois pour a, 16 fois pour b. Origine des défauts (lot ou déjà là) non cherchée :
  - moyen, vu par les deux : chapitre 12, « Accords » baissé, la consigne redemande « Accords » et « Mélodie » reste hors de l'écran ; « Lire » puis « Y aller » débloquent ;
  - finitions : « réverbe », « caisse claire » et « LUFS » jamais expliqués ; chapitre 3 « les 3 notes » quand une seule reste ; pas de « Bravo, chapitre fini » aux chapitres 2, 7 et 11 ; revoir un chapitre après la fin ne montre rien ; « Écouter mon morceau » joue seulement la boucle au chapitre 8. Le reste est dans les deux rapports.
- 48 (code 68c6c55380) : self-test vert (343 verts, 0 rouge). Siège a (Boom bap, ch. 2 à 13) fini, 0 bloqué, 0 grave. Siège b (Acid house, ch. 1 à 9) fini, mais **3 graves**, tous revus sans le lot :
  1. chapitre 1 : la consigne demande 120 BPM et refuse 120 ; 130 est accepté. Cause lue : `tutos/acid_house.json:26` dit 120, `StyleRecipes.kt` donne 130 à « acid_house ». Les deux fichiers sont identiques dans le paquet 50 sans le lot 48 ;
  2. chapitre 2 : « Montre-moi » pose les 13 notes de la 303 puis les efface, 4 fois sur 4 ;
  3. chapitre 2 : « Écris-moi une ligne », entouré par le tuto, écrit une ligne aussitôt refusée.
  Origine : les trois existaient sans le lot. Un siège témoin, débutant neuf sans indice, a rejoué le même tuto sur 2d6182eeff (sans le lot 48, self-test 341 verts, 0 rouge) : il retrouve 1 et 2 ; pour 3, son écran 45 montre le même refus après le même bouton, sans que son rapport le compte comme défaut. Lignes « controle: » : 0 bloqué, 0 grave neuf. Balayage du robot : 0 grave.
- 53 (code af000d4551) : self-test vert (343 verts, 0 rouge), balayage 0 grave. Siège a (Boom bap) : « Bravo », 0 bloqué, 0 grave. Siège b (Acid house) : **chapitre 2 bloqué, tuto non fini**.
  - **Neuf (V1-256, `TutoChecks.acidMatches`)** : une note de trop sur une case à laisser vide retient l'étape (« cases à vider : 5 10 »), et le débutant ne trouve pas comment vider une case (13 touches, jamais « – »). Le siège 48/b, sans ce lot, finit l'étape avec une note sur la case 5. Le balayage du robot ne voit pas ce blocage.
  - Antérieurs : le tempo, « Montre-moi » qui s'efface, « Écris-moi une ligne » refusée.

## À réparer (pour ROUGES-50 ou un lot neuf)

1. Bloquant, lot 53 : dire ou permettre de vider une case de la 303 pendant le tuto (par exemple, toucher une case en trop la vide), puis rejouer le siège c53/b.
2. Grave, déjà dans l'appli : tempo d'Acid house, 120 dans `tutos/acid_house.json:26`, 130 dans `StyleRecipes.kt:448`.
3. Grave, déjà dans l'appli : « Montre-moi » dit « y écrit la ligne » et l'efface.
4. Grave, déjà dans l'appli : « Je le fais » entoure « Écris-moi une ligne », dont la ligne est refusée.
5. Moyen, vu par c36/a, c36/b et c53/a : chapitre 12 du Boom bap, « Accords » redemandé après avoir été baissé.
