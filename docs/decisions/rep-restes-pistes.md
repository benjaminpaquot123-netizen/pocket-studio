# Décisions du lot REP-RESTES-PISTES (2026-12-29)

- **Écoute seule d'une prise du morceau, puis une partie lancée** : la musique suit la partie lancée ; la boucle de la prise lâche le morceau, l'écoute seule reste allumée. Raison : le dernier geste gagne. Retour arrière : annuler `029792c2a8`.
- **Autre prise choisie pendant son écoute seule** : si elle est posée ailleurs dans le morceau, elle repart aussitôt de sa place. Raison : la boucle restait sur les mesures de l'ancienne, en silence. Retour arrière : le même.
- **Pad sans aucun coup (191)** : « Écouter seul » dit quoi faire au lieu de tourner dans le silence. Un coup au-delà de la longueur jouée ne compte pas. Retour arrière : le même.
- **Prise de mélodie à huit pistes (V2-056)** : si la piste jouée porte un nom de mélodie, ses notes vont aussi dans les autres parties. Une piste nommée autrement ne change pas. Retour arrière : annuler `ebeb33a113`.
- **Brique dupliquée (AIL-13)** : sa voix est copiée avec elle, comme le faisait déjà la copie d'une partie du morceau (`copySceneWithVoicesTo`). Sans piste audio libre, l'appli le dit. Retour arrière : annuler `69fc208c41`.
- **Filtre d'un balayage après « Annuler » puis « Rétablir » (420)** : un filtre qui revient avec sa courbe est encore celui du balayage ; un filtre vu sans courbe est tenu pour posé à la main et n'est jamais enlevé. Raison : dans le doute, on garde le réglage de l'utilisateur. Retour arrière : annuler `4841d944a8`.
- **Projet rouvert (420)** : laissé. Rien dans le projet enregistré ne dit d'où vient un filtre ; il faudrait un champ de plus dans le modèle.
