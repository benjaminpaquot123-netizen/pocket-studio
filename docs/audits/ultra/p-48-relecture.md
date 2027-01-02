# P-48 : relecture neuve
Relu : 65cfef8bda77c6b28e1f534c30dabd1177ab5c57

Faite par un lecteur neuf, en lecture seule, en quatre passages : le lot entier (`bf1869b8b8..80b2b3e8ee`), les corrections (`80b2b3e8ee..bb828830ee`), la dernière correction et le rapport (`bb828830ee..a979cda769`), puis les derniers détails du rapport (`a979cda769..65cfef8bda`). Dernier code : `dc9a7f00b3`. Depuis `a979cda769`, tête du self-test vert, seuls le rapport et cette relecture ont changé.

## Trouvailles
1. Moyen, S-49-3, un envoi coupé depuis l'atelier n'était ni marqué ni dit : corrigé, `781d127cc9`.
2. Moyen, « L'appli s'est fermée » était faux après un changement de projet : texte juste dans les deux cas, `781d127cc9`. Le changement de projet pendant un envoi n'a pas son propre test.
3. Mineur, S-39-6, « Aucune coupe trouvée » effacé au retour par les premières coupes : corrigé, `781d127cc9` puis `dc9a7f00b3`.
4. Mineur, S-39-7, premières coupes arrivées après le départ jetées : corrigé, `781d127cc9`.
5. Mineur, petits fichiers laissés par un projet supprimé : laissé, dit dans le rapport.
6. Mineur, courte lecture sur le fil de l'écran à l'ouverture : laissé, dit dans le rapport.
7. Mineur, deux commentaires de suite au-dessus de `launchWork` : corrigé, `781d127cc9`.
8. Mineur, le test de l'envoi depuis l'atelier pose la marque à la main : laissé, le lien entre envoi et marque est couvert par `P48UpdateTest`.
9. Mineur, trois détails du rapport (marque laissée, chemin manquant, captures) : corrigés, `3d330472fc`.
10. Mineur, rapport et décisions pas encore à jour au deuxième passage : corrigé, `a979cda769`.

## Rouges constatés
rouge constaté : 8cc65efcd06bfd4d6702369547fffab3696065f6 : rejoué sur 9e2f68dea036e0aa6720c931cf4a77ebfc05e57e : 13 tests, 8 rouges, java.lang.AssertionError: the attacks asked for wait on their stem expected:<[(0, 48000), (48000, 96000), (96000, 144000), (144000, 192000), (192000, 240000), (240000, 288000)]> but was:<[(0, 192000),
rouge constaté : b0d494a2a3dfeb44bc34edbbfc31bab99265f089 : rejoué sur 42ae4ddedaabb2883530af5896599d8d7e6675b7 : 6 tests, 6 rouges, java.lang.AssertionError: still on drum pad 3
rouge constaté : 55a99c44945dd49fb46b14e056045de2759672ba : rejoué sur 6f8486b385c2e8f2035950846db7cc8d182d125a : 9 tests, 8 rouges, java.lang.AssertionError: ↶ has nothing to take back
rouge constaté : 781d127cc97d9feff34e17cd14483b51a0bc4238 : rejoué sur 8181abb099169988321132a73bb5a9fc4b5a65a3 : 22 tests, 6 rouges, java.lang.AssertionError: Failed to assert the following: (Text + InputText + EditableText contains 'Aucune coupe trouvée' (ignoreCase: false) as substring)
rouge constaté : dc9a7f00b34751dfe67d8a332d2532edbe159180 : rejoué sur 4b6df587fb116ad4c24a80e1d8f52580ce337f0b : 12 tests, 1 rouge, java.lang.AssertionError: Failed to assert the following: (Text + InputText + EditableText contains 'Aucune coupe trouvée' (ignoreCase: false) as substring)

Verdict : 0 bloquant, 0 grave
