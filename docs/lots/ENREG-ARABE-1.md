# Lot ENREG-ARABE-1 (S3)

Branche `eq/lot-enreg-arabe-1`, base 60f10048.

| Défaut | État | Preuve |
|---|---|---|
| SONS-73 | fait | Sons73RecordChoiceOrderTest (remplace le tour 2 n° 21 « la source de l'onglet en haut ») |
| SEA-12 (reste) | fait | Sea12VersionsPartCountTest ; Sea12ChordsStripPartCountTest vert d'emblée (SongChords déjà juste) |
| DIALOG-19 (poignée) | fait | Dialog19HandleNameTest |
| SONS-37 (reste) | fait en anglais | Sons37LegatoHumanizeLabelsTest ; le français demande PianoRoll.kt:699-700 (hors lot) |
| SONS-23 | déjà fait | Sons23ArabicLoopButtonTest |
| DIALOG-116 | fait | Dialog116SoundLineDescribesTest ; SoundTileNameOnceTest reste vert |
| TUTOB-34 (ar) | déjà fait pour ar/plurals.json | Tutob34ArabicErasePluralsTest ; 1 et 100 viennent de ar/tuto.json:211-212 (hors lot) |

Notes
- SEA-12 : `versionSizeWords` reprend les mots de la feuille de partage (CS-8) ; TimelineScreen a la même logique sur la branche MORCEAU-7, doublon voulu.
- DIALOG-116 : la ligne sous un son Plaits dit l'aide du modèle (PLAITS_HINTS) moins les mots du nom en tête ; la clé « Analogique » reste celle du panneau Plaits. Les captures de l'assistant qui montrent un son Plaits changent de sous-titre.
- TUTOB-34 : « امسح 1 ضربة » (n = 1) et « امسح الضربات هنا …: 100 » (catégorie other) sont dans ar/tuto.json:211-212.
