# CHERCHE-18 : zone « tuto » (tuto, guide, aide, accueil)

Code testé : `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160` (branche partie de `3412c571`, même appli). Rapport en cours : miettes au fil de l'eau.

## Défauts prouvés

### C18-tuto-01 : un cours Pro fini est dit « en cours » partout ailleurs (gêne)
- Écran : « J'apprends », « Mes projets », accueil, ligne « Reprendre le tuto ».
- Gestes : finir un cours Pro d'un des 24 styles qui ont l'étape « formats », en partageant le morceau sans faire l'étape de lecture d'avant.
- On voit : le panneau dit « Bravo, fini », les autres écrans proposent encore « Reprendre ».
- Cause : `TutoController.kt:178-189` (`settled`) compte l'étape de lecture comme réglée ; `TutoResume.kt:24-28` (`finished`) et `TutoPanel.kt:762` (`tutoCourseFinished`) ne le font pas.
- Acceptation : quand le tuto me dit « Bravo, fini », aucun écran ne me propose plus de le reprendre.
- Test rouge : `Cherche18TutoNiveauTest#coursFiniSelonLePanneauNestPlusEnCoursAilleurs`, `#coursFiniNeSeReprendPlus`.

### C18-tuto-02 : « Passer en Pro » fait perdre la place (gêne)
- Écran : panneau du tuto, menu du niveau.
- Gestes : cours Facile avancé, tout fait jusqu'à une étape propre au Facile (« basse, 2e morceau »…), puis « Passer en Pro ».
- On voit : retour plusieurs chapitres en arrière, sans un mot (34 styles).
- Cause : `TutoController.kt:387` (`setLevel`) puis `save` (~1072) : étape absente de l'autre niveau = première étape non faite, au lieu du même chapitre.
- Acceptation : quand je change de niveau, je reste dans le chapitre où j'étais.
- Test rouge : `Cherche18TutoNiveauTest#passerEnProGardeLaPlace`.

### C18-tuto-03 : le premier morceau d'une ligne vaut la ligne entière en Pro (gêne)
- Écran : panneau du tuto.
- Gestes : en Facile, écrire le premier morceau de la basse (ou des accords), puis « Passer en Pro ».
- On voit : l'étape Pro, qui demande la ligne entière, est cochée « Déjà fait » (34 styles).
- Cause : `setLevel` et `save` (`TutoController.kt:387`, ~1072) gardent les étapes cochées par leur nom sans les revérifier ; seule l'étape courante l'est.
- Acceptation : une étape n'est cochée que si ce qu'elle demande à mon niveau est vraiment dans mon morceau.
- Test rouge : `Cherche18TutoNiveauTest#unMorceauDeLigneNestPasLaLigneEnPro`.
