# Relecture neuve : lot C18T-07

relu : a37329f2e6bae8e65159507cfd26bb451509f4ca

## Relecture à la porte du paquet 50

Lecture seule du code, aucun test joué par le relecteur.

- Fusion : la tête du paquet (78bd264476) est bien absorbée. Seuls conflits : I18n.kt et des catalogues, résolus en gardant le côté rempli. Les 91 catalogues sont valides et ont les mêmes clés dans les 14 langues ; aucune phrase perdue.
- Depuis l'ancienne relecture, hors fusion : des textes seulement, aucun code.
- Code : le morceau est sauvegardé avant d'ouvrir le Live, et un refus est dit ; quitter l'assistant n'efface que le morceau qu'il vient de créer ; une prise en cours est gardée avant la copie ou l'envoi.
- Gêne : l'attente de la prise s'arrête à 30 s ; au-delà, la copie peut partir sans elle.
- Gêne (dite au rapport) : une pièce de Remix de plus de 30 s manque dans la copie, sans un mot.
- Gêne (dite au rapport) : à la bienvenue, si l'ouverture est refusée après la création, les cartes ne répondent plus ; « Plus tard » marche. L'attente du Pad Live n'y est pas visible.
- Gêne (point laissé au chef) : « ← » de « Simple ou Pro ? », depuis « Mes missions », montre encore le studio.
- Détail : l'effacement du morceau abandonné n'a pas de test propre ; « fichiers: » couvre tout, mais cite en trop des fichiers déjà dans le paquet.
- Textes neufs : tous retrouvés dans les catalogues anglais, arabe et hindi.
- Dépôt public : aucun secret, audio, fichier binaire, nom de chanson, de pack ou de vendeur, ni lien symbolique trouvé.

## Relecture d'avant l'absorption
relu alors sur 88185d45b0cbd533414718048b16dcfa118bd330

Seconde lecture du lot C18T-07 (suite 7b18b5b1..88185d45, code voisin compris). Lecture du code seule : aucun test lancé, les nombres de tests du rapport ne sont pas vérifiés.

## Par défaut
- C18-parcours-01 : tenu (création refusée, et sauvegarde de mon morceau refusée).
- C18-parcours-15 : tenu.
- C18-parcours-03 : tenu.
- C18-parcours-13 : tenu.
- C18-parcours-07 : tenu, sauf cas rare d'anciennes copies (constat 2).
- V1-034 : tenu.
- C18-remix-199 : tenu (réserve : constat 6).
- C18-fichiers-20 : tenu.
- C18-tuto-10 : tenu.
- C18-parcours-12 : tenu, sauf « ← » de « Simple ou Pro ? » ouvert depuis « Mes missions » (limite écrite au rapport, au chef de trancher).
- C18-fichiers-39 : tenu.

## Réglés depuis la première lecture
- Grave, **corrigé** (aabf8755) : Pad Live s'ouvrait sur mon morceau quand « Live » existait et que mon morceau ne se sauvegardait plus. Réglé sur tous les chemins : accueil, bienvenue et « Défis » passent par `padLiveSong`, qui sauvegarde avant de fermer l'accueil ; sans projet, la sauvegarde est sans effet ; « Continuer », « Mes projets » et la page Live exigent `padLive.home`.
- Moyen : une ancienne copie « Live (copie) » plus récente était prise pour « Live ». Réglé pour ce cas (reste : constat 2).
- Commentaire faux du test de prise : corrigé.
- Tests : les deux neufs prouvent leur défaut (à la lecture, l'ancien code les fait échouer). Bienvenue et « Défis » n'ont pas le leur, mais partagent la même fonction.
- Courses examinées, aucune neuve qui soit grave : double toucher, prise en cours, sauvegarde du retour à l'accueil en même temps, erreur de sauvegarde périmée.

## Constats ouverts
1. Mineur. AppRoot.kt, `padLiveSong` : « Défis » touché, puis « Continuer » ou une autre carte pendant l'attente : la fonction sort par `!asked()` sans `refused()`, `padLiveChallenge` (sauvé) reste vrai. Entrer plus tard dans Pad Live par « Continuer » ou « Mes projets » tombe sur les défis. La carte Pad Live, elle, le remet à faux.
2. Mineur. AppRoot.kt, `padLiveSong` : choix par le nom. Si le vrai « Live » a été renommé, ou si deux anciens s'appellent « Live », le mauvais peut s'ouvrir.
3. Mineur. Appli tuée pendant l'assistant de « Mes missions » : le retour vers l'accueil survit et peut servir plus tard depuis le studio, sans arrêter la musique.
4. Mineur. Bienvenue : l'attente de Pad Live ne se voit pas (elle comprend désormais la sauvegarde) ; une autre carte touchée aussitôt lance une seconde création, la dernière gagne.
5. Mineur, très rare. Bienvenue : morceau créé mais ouverture refusée ensuite : les cartes restent muettes, « Plus tard » marche.
6. Mineur. SaveProjectZip.kt, `savedWithTake` : une pièce de Remix qui met plus de 30 s à se poser manque à la copie, sans un mot.
7. Mineur, tests. Rien sur `discardNew`, ni sur la version d'avant la séance d'un « Live », ni sur l'arrêt de la prise par la copie (`stopAudioRecording` est maintenant sans effet dans `control_theOpenSongKeepsTheVoice`).
8. Mineur, documents. Le rapport ne liste pas les restes 1 et 2. Décisions : « sans passer par la corbeille » est inexact (`discardNew` y passe et en sort aussitôt, même résultat pour l'utilisateur) ; « 30 s au plus » ne vaut pas pour la prise de micro, attendue sans limite.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
