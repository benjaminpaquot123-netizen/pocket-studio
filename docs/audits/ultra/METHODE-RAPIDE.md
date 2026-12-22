# Méthode rapide : réparer beaucoup plus vite, sans compter le quota

Demande de Benjamin (2026-12-22) : « Trouve une méthode pour qu'on sache réparer beaucoup plus rapidement j'ai pas de limite de quotat ».

État : **en cours d'écriture** (Petit Poucet : les trouvailles s'écrivent ici au fur et à mesure). Ce fichier est une proposition : il ne devient une règle que quand le chef l'écrit, datée, dans `CLAUDE.md` ou `docs/REGLES-CHEF.md`.

Code lu : tête de l'intégration `17c2afc68` (2026-12-22 06 h 23 UTC). Rien n'a été lancé, compilé ni modifié dans l'appli ou le banc.

## 1. Miettes (constats bruts, dans l'ordre où ils tombent)

### 1.1 La nuit du 21 au 22 décembre, lue dans la liste des discussions et dans git

Heures UTC, lues par `list_sessions` (création et dernière activité de chaque discussion) et par `git log` de l'intégration.

- Un lot de réparation dure de 1 h 17 à 3 h 27 : REP-MIX 23 h 45 → 01 h 02 ; REP-GUIDE 23 h 32 → 01 h 33 ; REP-COUPE 23 h 57 → 01 h 54 ; REP-TUTO-1 00 h 09 → 02 h 07 ; REP-PARTAGE 23 h 57 → 02 h 27 ; REP-RVM 23 h 45 → 03 h 01 ; REP-ROBOT 00 h 09 → 03 h 36.
- Seize lots étaient finis entre 01 h 02 et 04 h 22. À 07 h 07, **aucun** n'était dans l'intégration : depuis le 21 à 20 h, le seul code entré est le paquet 41 (trois lots, 01 h 57) ; tous les autres commits de l'intégration sont des textes.
- Cinq paquets (42 à 46) se préparent en même temps. Le 42, ouvert à 01 h 59, travaillait encore à 06 h 41 ; le 43, ouvert à 02 h 28, encore à 07 h 07 ; le 44 a un pré-vol rouge (06 h 23, remonté au lot du Pad Live).
- Donc : les réparateurs vont vite, **la porte d'entrée est le goulot**. Un défaut réparé à 01 h attend encore à 07 h.

### 1.2 Ce que la porte coûte, d'après les textes du dépôt

- `docs/DECISIONS.md:2119` (2026-12-22) : « un lot seul prend environ 2 h au portail, trois ensemble à peu près autant ».
- `docs/DECISIONS.md:2117` : « le self-test entier dure 32 min ».
- `docs/DECISIONS.md:2116` : « le portail prend environ 30 min par lot ».
- `scripts/bench/porte-paquet.sh:4` : le portail prenait 46 à 75 min par lot, presque tout dans le self-test du banc et les rejeux, rejoués pour chaque zone.
- `docs/audits/ultra/META-AUDIT-3.md:73` et `:76` (mesure du 2026-12-12, avant les réglages 3 et 5) : un lot = 30 min de travail, puis environ 118 min jusqu'à l'entrée ; « ce sont les entrées, pas les équipes, qui bouchent ». Débit : 8,2 défauts par heure à trois équipes, 18,8 à cinq ou six.

### 1.3 Pourquoi les paquets rougissent (inventaire des rapports existants)

- `docs/audits/ultra/META-AUDIT-3.md:82` : sur 33 paquets rouges, 17 viennent d'un test transverse que le lot n'avait pas joué, 11 d'un test instable, 4 d'une erreur de méthode, 1 d'une fuite d'état du banc. Aucun ne vient d'un conflit de fusion (`:87`).
- `docs/audits/ultra/META-AUDIT-3.md:98`, `:99`, `:108` : la relance automatique dans le job (V1) et la garde par étiquette (V2) feraient passer les paquets verts d'emblée de 36 % à environ 75 %. Les deux sont encore « à livrer » (`docs/REGLES-CHEF.md:67` et `:69`) ; la relance est éteinte dans `.github/workflows/ci.yml:271`.
- `docs/audits/ultra/ERREURS-PASSEES.md` : 21 des 40 dernières lignes sont des fusions à la main hors portail (pardonnées d'office, mais chacune coûte son rouge de garde) ; 8 sont un contrôle oublié au pré-vol.

### 1.4 Règles qui coûtent du temps et qui n'existent que pour le quota

- `CLAUDE.md:13` : « Mode économie de quota (par défaut, permanent) » et « une seule relecture par version ».
- `docs/REGLES-CHEF.md:35` : « on reste économe : une discussion à la fois » (au-dessus du ratio, ou gain de moins de 30 minutes).
- `docs/REGLES-CHEF.md:33` et `:34`, `CLAUDE.md:33` : seuils de coût et « rends la main ».
- `docs/REGLES-CHEF.md:25` : lots pleins de 6 à 15 défauts (frais fixes partagés).
- `docs/REGLES-CHEF.md:24` : Fable seulement après l'accord de Benjamin, à chaque fois.

### 1.5 Machines

- Environnement des discussions : `pocket-studio-android`, **sans script de préparation**. Chaque discussion neuve part avec un Gradle vide (ni dépendances ni SDK Android sur la machine), d'où la règle « deux par deux » (`CLAUDE.md:53` : au-delà, Maven Central répond 429).
- Une machine : 4 processeurs, 15 Go. `scripts/bench/gradle-file.sh` n'autorise qu'un Gradle à la fois par machine.
