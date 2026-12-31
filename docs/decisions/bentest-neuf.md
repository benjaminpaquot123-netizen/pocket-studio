# BENTEST-NEUF : BenStudio Test en paquets (2026-12-29)

Demande de Benjamin (2026-12-29) : « j'aimerai que benstudio test fasse peaux neuve. […] Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. Et quand on clique en bas sur générer rapport il prend uniquement les vert. »

- **Aucun contrôle retiré comme « sûr »** : 91 contrôles ont réussi au moins une fois sur son téléphone (dont 9 annulés par un échec ou un signalement ensuite, et 3 douteux), mais le code de chacun a changé depuis. La fiche demande les deux conditions. Retirés : 24 doublons seulement, écrits dans `docs/audits/ultra/bentest-neuf-retires.tsv`. Les 86 déjà sortis avant ce lot (`PASSES_V23`, `VERTS_ROBOT_V23`) restent sortis. Retour arrière : remettre l'id dans `PaquetsListe.kt`.
- **Toucher un paquet joue d'abord le robot**, puis demande ce qu'il lui faut (chansons d'exemple, grande police, sa présence, micro), puis pose les questions. Raison : Benjamin peut poser le téléphone, et ses questions viennent d'un bloc.
- **« Passer ces N contrôles »** sur chaque préparation : sans cela un paquet ne pourrait jamais devenir vert sans ses chansons d'exemple. Un passé reste écrit « passé », avec sa raison, dans le rapport.
- **Un contrôle que le robot n'a pas su juger devient une question**, jamais un ✅ d'office.
- **La réponse de Benjamin gagne toujours** : un nouveau passage du robot ne la remplace pas.
- **Paquet vert touché** : on demande « Le refaire » ou « Le garder ». Le refaire efface seulement ses réponses.
- **« Générer le rapport » reste fixé en bas** de l'accueil, visible sans défiler, même en grande police.
- **Journal d'un plantage** : joint au rapport seulement si le contrôle interrompu appartient à un paquet vert, puisque le rapport « prend uniquement les vert ». Retour arrière : le joindre toujours, dans `Robot.writeReport`.
- **« Moteur seul », l'essai éclair, le retest et la liste à la main n'ont plus de bouton.** Leurs fichiers restent, car des tests et des contrôles des paquets s'en servent. Retour arrière : remettre leur carte dans `BenTestActivity.kt`.
- **Un nouveau numéro de version efface les réponses**, comme avant (2026-12-15) : à envoyer avant d'installer la version suivante.
- **Les 10 contrôles où le robot pose une question minutée attendent « Je suis là, on y va »** (relecture M2). Raison : l'écran disait de poser le téléphone, et les questions passaient toutes seules. Restée sans réponse, une question est « passée », jamais ❌ (M1). Retour arrière : retirer `PRESENCE` de `manque` dans `BenTestActivity.kt`.
- **Une réponse donnée sur une autre version le dit dans le rapport** (M3), au lieu d'être effacée : Benjamin ne perd pas son travail pour une correction du même numéro.
- **Code sans bouton gardé** (`Robot.candidats`, `Robot.retourMenu`, `Retest.controlerPuisDecouvrir`, `aRecontroler`, `texteControler`, `versionMoteurSeul`, `Recette.rapport`) : leurs tests s'en servent, et la carte peut revenir. Retour arrière : les retirer avec leurs tests dans un lot à part.
- **« Le refaire » laisse une marque « refait » dans le carnet du robot** : le rapport ne montre que ce qui suit cette marque. Raison : garder seulement le dernier passage effaçait aussi la trace d'un plantage quand le contrôle réussissait plus tard. Retour arrière : `Paquets.derniersEssais`.
- **Un nouvel écran ignore les touchers pendant une demi-seconde** (D1 de la simulation) : un double toucher ne répond plus qu'au contrôle affiché. Les fenêtres suivent la même règle, et un doigt posé sur l'écran d'avant ne répond à rien. TalkBack n'est pas concerné. Retour arrière : `unToucherParEcran` dans `BenTestActivity.kt`.
- **Un seul bouton demande tout ce qui manque** (micro et notifications) ; il nomme ce qui manque encore. Le micro d'un paquet reste demandé à part, au moment de l'écoute. Retour arrière : `Accueil` dans `BenTestActivity.kt`.
- **`recette.hi.json` ne bouge pas** : aucune des consignes corrigées n'y est, elles sont dans `RecetteReprise.kt`, jamais traduites.
- **`check-apk.sh` attend `bentest_generer_rapport`** et refuse les huit anciens menus. Prouvé par `CheckApkTest` sur une fausse APK.
- **✅, ❌ et « Passer » dans une barre fixe en bas** ; seul le texte défile. En police 200 % sur petit écran, la barre prend près de la moitié de l'écran, mais aucune réponse n'est cachée. Retour arrière : `BarreReponses` dans `BenTestActivity.kt`.
- **CMA-47 garde son chapitre 9 ouvert directement**, et la consigne dit de ranger le Drop dans le morceau. Raison : demander de finir huit chapitres avant serait trop long. Le robot ne sait pas dessiner la courbe : il laisse la question à Benjamin.
- **CMA-39 se joue avec « Supersaw »** au lieu de « Marimba », absent de la liste de cette piste. Ce que le contrôle vérifie (le son choisi est celui enregistré) ne change pas.
