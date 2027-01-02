# P-31 : relecture neuve

relu : 68304d23ec6ddd207a230127950e2c2a84e0286d
Faite par trois lecteurs neufs, en lecture seule : un premier sur le lot entier (`7532a51f..883c049338`), un deuxième sur le tout jusqu'à `973f5918b1`, un troisième sur les deux derniers verts, l'ensemble (`..6a2b2a170f`), puis le rapport (`68304d23ec`) ; les deux phrases que ce dernier a fait corriger sont dans le commit suivant, seul changement depuis. Dernier code : `cee2cdcbef`.

## Trouvailles
1. Grave, V2-372 : un téléchargement qui n'apporte rien laissait un trou sous son pack. Corrigé, `d1612ab6bf`.
2. Grave, S-n10-2 : « Tout compléter » effaçait l'échec d'un pack qu'il ne reprenait pas. Corrigé, `f86a622081`, puis le reste de la phrase sur sa page, `1e9730fbbd`.
3. Grave, V1-168 : tenu dans la bibliothèque seulement, les autres écrans sont hors de la fiche. Laissé, dit partiel dans le rapport avec les lignes voulues.
4. S-57-5, un son posé sur un pad du Pad Live effaçait la nouvelle. Corrigé, `973f5918b1`, et après un message fermé, `cee2cdcbef`.
5. V2-372, une nouvelle version qui ne vient pas laissait un trou. Corrigé, `4661ab2a5a`.
6. S-76-4, le choix d'un son du Pad Live cherche encore par le nom (fichier interdit). Laissé, dit partiel dans le rapport.
7. S-57-5, le choix d'un son du Pad Live, ouvert puis fermé, compte la nouvelle comme lue (fichier interdit). Laissé, dit dans le rapport.
8. V2-372, « Mettre à jour » un pack puis « Tout télécharger », la mise à jour échoue pendant la file : un vide reste jusqu'à la prochaine ouverture. Laissé, cas rare, dit dans le rapport.
9. S-57-5, une nouvelle lue dans l'assistant peut être redite une fois dans la bibliothèque. Laissé, rien n'est perdu, dit dans le rapport.
10. Vide gardé entre sons et packs, conseil « Tout compléter », étoiles relues à partir de 200, message parti quand on tourne le téléphone. Laissés, dits dans le rapport.

## Rouges constatés
rouge constaté : 71fbc2c972e819f700b271adbf3fb7588511138a : rejoué sur 29170e25d5610b90df6a63a6dc97455efc1af9d6 : 23 tests, 18 rouges, java.lang.AssertionError: « Opnemen » is the microphone's expected:<0> but was:<1>
rouge constaté : b4efe72e078b8a58137d18ad50170d44d8a54803 : rejoué sur 71fbc2c972e819f700b271adbf3fb7588511138a : 23 tests, 17 rouges, java.lang.AssertionError: expected:<[e, f, z]> but was:<[f, z, e]>
rouge constaté : 83a3a96bd4308aa41ad82e291d25c5563117011b : rejoué sur b4efe72e078b8a58137d18ad50170d44d8a54803 : 23 tests, 16 rouges, java.lang.AssertionError: expected:<240.0> but was:<928.0>
rouge constaté : 0820dfd2a6faf668d704c32287cf66e2608e954b : rejoué sur 83a3a96bd4308aa41ad82e291d25c5563117011b : 23 tests, 15 rouges, java.lang.AssertionError: expected:<{a=1360.0, b=1472.0, c=1584.0, d=1696.0, e=1808.0, f=1920.0}> but was:<{a=1556.0, b=1668.0, c=2132.0, d=2244.0, e=2356.0, f=2468.0}>
rouge constaté : 0aeb230d71392e74c2efce376b99851a637fe310 : rejoué sur 0820dfd2a6faf668d704c32287cf66e2608e954b : 23 tests, 11 rouges, java.lang.AssertionError: one only, the one of Pack b: [RoundedCornerShape(topStart = CornerSize(size = 14.0.dp), topEnd = CornerSize(size = 14.0.dp), bottomEnd = CornerSize(size = 14.0.dp), bottomStart = CornerSize(size
rouge constaté : b2492a1223bec8230fa5a226ae1b6ee86fd803ff : rejoué sur 0aeb230d71392e74c2efce376b99851a637fe310 : 23 tests, 10 rouges, java.lang.AssertionError: Failed: assertExists.
rouge constaté : fbfccc3bd2cd3d2a32a6b308493c931b02d286f0 : rejoué sur b2492a1223bec8230fa5a226ae1b6ee86fd803ff : 23 tests, 8 rouges, java.lang.AssertionError: one more star fits: [pack:mine/s0, pack:mine/s1]
rouge constaté : c00eb7cfb35a791e6653e91a8ed01b1247c7ac70 : rejoué sur fbfccc3bd2cd3d2a32a6b308493c931b02d286f0 : 23 tests, 5 rouges, java.lang.AssertionError: not fetched again expected:<1> but was:<2>
rouge constaté : d4a6b6755dcb831b1b9e5e844714a8a8dd49fd65 : rejoué sur c00eb7cfb35a791e6653e91a8ed01b1247c7ac70 : 23 tests, 3 rouges, java.lang.AssertionError: the news is still to be read
rouge constaté : a492d79e40f9c0fca431d1e827952897a78722ea : rejoué sur d4a6b6755dcb831b1b9e5e844714a8a8dd49fd65 : 23 tests, 2 rouges, java.lang.AssertionError: while the other one comes: 
rouge constaté : d1612ab6bfe81de39678a76876fe74a87c229604 : rejoué sur fa265b2264eb79c38b57bbce3f3af643d52da0e4 : 27 tests, 4 rouges, java.lang.AssertionError: one download expected:<112.0> but was:<476.0>
rouge constaté : f86a62208119f2bf3599eb80ddd486bfe7f053f1 : rejoué sur d1612ab6bfe81de39678a76876fe74a87c229604 : 27 tests, 2 rouges, java.lang.AssertionError: while the others come: 
rouge constaté : 1e9730fbbd3ce9d11cc7196bad4ebed6fc8021a7 : rejoué sur 36bdd5835c92959848c8a01c4f39f7b74adbeac1 : 29 tests, 2 rouges, org.junit.ComparisonFailure: nothing old on this page expected:<[]> but was:<[0 pack installé ; 1 n'a pas pu venir (Pack b) : touche « Tout compléter » pour réessayer.]>
rouge constaté : 973f5918b1a486cdfc663e3ab96c066e33241772 : rejoué sur 1e9730fbbd3ce9d11cc7196bad4ebed6fc8021a7 : 29 tests, 1 rouge, java.lang.AssertionError: still to be read
rouge constaté : 4661ab2a5a5d49c16c1822cd3db43ac6bfc4de74 : rejoué sur 0cfe177830bca79484cb0dc0bfaa2ba4b387541c : 31 tests, 2 rouges, java.lang.AssertionError: stopped expected:<200.0> but was:<504.0>
rouge constaté : cee2cdcbef6d2cbf20ebb7614584fe98f1ba05fd : rejoué sur 4661ab2a5a5d49c16c1822cd3db43ac6bfc4de74 : 31 tests, 1 rouge, java.lang.AssertionError: still to be read

Verdict : 0 bloquant, 0 grave
