# Paquet 48 (réparer la base rouge) : BLOQUÉ à la porte, pré-vol non joué

Branche `eq/paquet-48`, partie de `eq/paquet-44` (`9c89df1ad399b55f27ec8db8c94f9ee8b7d4808f`).

## Lots

| Lot | Sha | État |
|---|---|---|
| REP-TESTS | `f1ef782818474e0d9659f290c225cddeb56b430e` | déjà dans la base, passé par le portail au paquet 44 |
| REP-ACID-COREEN | `836b6fc45ea490f0dde614a6c07ac6b5cb0e4dfd` | **refusé par la porte, pas entré** |

Intégration `27794fe5700987394f8ed22bb2ca3caa52f0d187` fusionnée : `72c9754c1c37a0d1ed1caefd347d164d115858f6`, sans conflit, quatre fichiers de `docs/` seulement.

## Le refus

`PS_JUGE_BOOST=1 scripts/bench/porte-paquet.sh --limite 120 rep acid-coreen`, code 2 en 14 s, au pré-contrôle ; rien n'a été fusionné :

> RECALÉ  deux lots ouverts touchent « scripts/bench/garde-classes.txt » : eq/rep-acid-coreen et eq/rep-banc-etiquette ; un fichier = un seul lot ouvert, le second attend l'entrée du premier

Tous les autres contrôles qui refusent sont « ok » : relecture, verdict, rapport, corrections, fusion sans conflit.

Le constat de l'outil est exact : les deux branches changent ce fichier, et aucune n'est dans cette tête. ACID-COREEN y ajoute une ligne ; BANC-ETIQUETTE en retire la plupart. L'outil s'arrête à la première paire. Relevé à la main par git, d'autres branches absentes de cette tête partagent aussi un fichier avec ACID-COREEN, donc d'autres refus sont probables derrière :
- `garde-classes.txt` : `eq/rep-banc-partage`, `eq/rep-banc-restes`, `eq/rep-banc-restes-2`, `eq/rep-banc-traces` ;
- `AcidScreen.kt` : `eq/rep-synthe`.

Faire entrer BANC-ETIQUETTE d'abord ne suffit donc pas, et l'outil la refuserait de même à cause d'ACID-COREEN.

## Écart avec `eq/paquet-47` (`d1ac28afe8234921469ebd874090ca4037552903`)

Fusions d'essai en mémoire (`git merge-tree`), rien de commité : cette tête + ACID-COREEN sans conflit ; le résultat fusionné dans `eq/paquet-47` sans conflit, et **aucun écart hors `docs/`**. BANC-ETIQUETTE et SYNTHE sont déjà dans `eq/paquet-47`, avec ACID-COREEN.

## Durées

Historique complet du dépôt téléchargé : environ 3 min. Porte : 14 s.

## Ce qui n'est pas vert

- ACID-COREEN n'est pas entré : `Tour11SAcidHeaderTest#wholeWithThePhonesFontAt200` n'est pas réparé dans cette tête.
- Rien du pré-vol n'a été joué, ni les deux tests rouges par leur nom : la tête à vérifier n'existe pas encore.
- Aucune fusion à la main, aucun pardon, aucun outil touché, aucune CI lancée.
