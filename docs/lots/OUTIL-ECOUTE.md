# Lot OUTIL-ÉCOUTE (banc, outil) : les outils d'écoute des lots SON-MÉLODIES

Branche `eq/son-outil-ecoute`. Mode d'emploi : `docs/sons/melodies/README.md`.

## Fait
- O1 `packs.sh DIR` : packs publiés rangés `<id>/pack.json` + fichiers ; relancé, 0 téléchargement.
- O2 `rendre.sh` : StyleRecipes.kt régénéré depuis des copies (recettes, catalogues via
  `PS_PACK_CATALOGUES`), jamais `scripts/packs/**` ; remis même sur erreur (trap) ; refus code 3.
  Les packs `sel_*` absents des PACKS du convertisseur sont ajoutés pour le seul rendu.
- O3 `mesurer.py` : LUFS, crête, côtés/centre, écart de timbre (tiers d'octave), alertes FLAG + CSV.
- O4 `extrait.py` : passage de 20 s choisi là où les colonnes diffèrent le plus d'« avant »,
  -16 LUFS ±0,5, crête < -1 dBFS (limiteur si besoin), MP3 192 kb/s.
- O5 `verifier.py` ; O6 `page.py` + `page_template.html` (db `choix/<style>-<colonne>`,
  repli localStorage, « Copier mes notes » sans stockage) ; tests dans `tests/run.sh`.

## Ce qui manque
- Niveau de la mélodie seule : le .pslive ne nomme pas sa piste (seulement `META style`,
  `META bass`) ; il faudrait l'écrire dans LiveSongRecorder.kt (hors de ce lot).
- Machine neuve : les sous-modules du moteur doivent être présents (`git submodule update --init --recursive`).
