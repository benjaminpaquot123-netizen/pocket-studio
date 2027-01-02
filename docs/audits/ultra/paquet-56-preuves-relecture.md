# Paquet 56 : relecture neuve des preuves rejouées

Relecteur neuf, lecture seule, sur les 13 dossiers ajoutés à `rouges-constates/` depuis `e37e8dc6e9`.

- **53213d060b, grave** : le juge refuse la preuve. Le vert change `F58ArabicWizardTest.kt` hors d'un `@Test` (« Neurofunk » ajouté à `properNames`). Le rouge est réel, mais ne solde rien. Suite : dossier retiré, jamais compté.
- 02ae0274c5, 2c5c4541e9, mineur : message coupé à 300 caractères dans `rouge.txt` ; le XML garde tout.
- 47e72378ee (4 rouges sur 4), 88af8f7793 (4 sur 6), 2248b6771c (2 sur 9), mineur : `rouge.txt` ne cite que le test nommé ; les autres rouges sont aussi des assertions.

Vérifié sur les 13 : parent exact, test présent des deux côtés, rouge puis vert, même classe, comptes exacts, échec qui colle au sujet du vert, aucune panne de compilation ni d'environnement, aucune donnée privée trouvée. Le juge accepte les 12 autres.
Pas vérifié : les tests n'ont pas été rejoués par le relecteur ; les XML n'ont pas été relus mot à mot.

Verdict : 0 bloquant, 1 grave, réglé par le retrait.
