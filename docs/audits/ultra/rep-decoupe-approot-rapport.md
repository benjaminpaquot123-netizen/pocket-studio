# Rapport du lot REP-DECOUPE-APPROOT (découpe d'AppRoot.kt à l'identique)

Lot technique : rien ne change pour l'utilisateur, sauf la réparation du test rouge hérité `ArchitectureRulesTest#oneSoundBrowser`.

## Faisable : oui. Le plan

- Base mesurée (`6e72810763`) : `AppRoot.kt` 6 742 lignes ; `AppRoot()` 64 018 octets sur 65 535 (`javap`, compilation debug).
- Fichiers neufs `app/src/main/java/com/pocketstudio/app/ui/AppRoot*.kt`, un par zone (même idée que `Rvm*.kt`).
- Fonctions de haut niveau : déplacées telles quelles, `private` devient `internal`.
- Morceaux d'`AppRoot()` : chacun devient une fonction de son fichier, corps recopié mot pour mot. L'état partagé passe par un
  objet `Shell` (refait à chaque passage d'`AppRoot()`) ; en tête de chaque fonction, les noms utilisés sont repris en variables
  locales, le corps ne change donc pas d'un caractère. Les fonctions portent `@NonRestartableComposable` : une lecture d'état y
  redessine exactement ce qu'elle redessinait avant (même portée qu'un code écrit sur place).
- Pourquoi l'objet `Shell` et pas des paramètres : un lot qui a besoin d'un état de plus ajoute une ligne dans son fichier, sans
  revenir dans `AppRoot.kt`.
- Coupures choisies d'après les fiches en attente : accueil, projets, bibliothèque, import de chanson, sons, Pad Live, Live,
  barre du haut, barre du bas, chaque onglet, guide, tuto (kit, démarrage), avis, micro, export.
- Preuve : `scripts/bench/approot-identique.py` compare chaque ligne et chaque corps d'avant avec les fichiers d'après.
