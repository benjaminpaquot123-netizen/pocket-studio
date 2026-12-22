# Relecture neuve : lot REP-PLANCHE

relu : f5cb0858

Relecteur : sous-agent neuf, n'a pas écrit le code ; lecture seule, aucun test lancé par lui. Trois passages : 940541eb, 6bc9d2aa, puis f5cb0858 (notes seules).

- Premier passage : un défaut de rang grave, les boutons « Voir » et « OK » écrasés à 200 % sur la planche courte. **corrigé** : rouge fee67563, vert f6f58c33, constaté au deuxième passage.
- « Voir » restait après une écoute ratée. **corrigé**, même commit, avec son test.
- Fichiers d'appli : aucun hors de la fiche. Ni audio, ni secret, ni donnée privée. 14 langues : l'onglet porte bien le nom de la clé « Rythme ».
- Tests honnêtes : ceux de la planche, de l'import et du chemin en Simple échoueraient sans le correctif ; aucun test ancien affaibli.

Mineurs (notés, pas corrigés) :
- À 200 %, planche courte, le message défile sans flèche ni fondu : le numéro du pad peut rester caché, « Voir » marche.
- Les seuils du test à 200 % sont larges (16 dp de message, 36 dp de bouton).
- « → Pad » après « OK » dit « déjà sur le pad live » sans « Voir » ; le second appui n'a pas de test.
- Pad de batterie choisi : pas de « Voir » (déjà ainsi avant le lot).
- Tempos comparés arrondis : 112,4 contre 112,6 pose encore la question.
- `GuideDialog.kt:82` dit encore « Sons › Batterie » (hors de la fiche).
- `RepPlancheStemsTest` pose les courbes par réflexion : il ne prouve pas leur chargement réel.

Verdict : 0 bloquant, 0 grave
