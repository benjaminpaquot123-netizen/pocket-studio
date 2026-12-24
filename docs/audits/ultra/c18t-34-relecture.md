# C18T-34 : relecture neuve

relu : 04f3f286fa1938ea7cc00816e68a0ab06a51afd6

## Méthode
Lu, pas joué. Aucun Gradle, aucun test ni aucune compilation lancés par moi.
- Relu en quatre fois : de c436223d0 à 02c018451 en entier, puis jusqu'à 16d828646, puis jusqu'à adb08f278, enfin f3f1f9a07, qui n'ajoute que le rapport du lot. Le rapport du lot est relu contre le code.
- « Prouvé » veut dire « le chemin se lit en entier dans le code », pas « rejoué ».
- Dernière lecture : la section « Vérifications sur `adb08f278` » du rapport, contre les résultats laissés par l'équipe. Le détail est plus bas. Je n'ai pas vu les rouges d'avant correction : je les reprends du rapport.
- Les 14 tables de traduction : 9 textes chacune, `%s` au bon nombre, la phrase changée relue dans toutes les langues.
- Je n'ai pas regardé de captures.

## Nouveau morceau (V1-048 et double toucher)
- La page défile jusqu'aux choix ouverts. La garde n'avale qu'un second toucher, une seule fois, de 40 à 500 ms après le premier et tout près de lui.
- Phrases tenues. Le test de V1-048 mesure la place du repli, pas celle de chaque choix.

## Mes projets
- Boutons côte à côte, carte « Remettre le morceau », message à toucher après une copie, lignes de la corbeille : lus, corrects.
- Phrases tenues.

## Morceau abîmé (C18-fichiers-35)
- Un morceau abîmé de la liste revient maintenant lui aussi de sa copie, ses fichiers abîmés gardés à côté. Si on ne peut pas les garder, la liste n'écrit rien.
- Le morceau courant reste laissé à son ouverture : la liste n'y touche pas.
- La phrase attend maintenant sur le téléphone que « Mes projets » l'ait affichée. Elle survit à l'ouverture d'un autre morceau et à la fermeture de l'appli, puis ne revient plus. La page « Nouveau morceau » ne la compte pas comme lue.
- « Mon morceau revient » et « l'appli le dit » : tenus.

## Reprise de la sauvegarde du téléphone (C18-fichiers-14)
- Une reprise coupée en pleine écriture est retentée. Un fichier provisoire entier compte toujours comme un morceau : rien n'est écrasé.
- Phrase tenue, message compris, tests compris.

## Prises gardées (AIL-37)
- Une phrase par prise oubliée, et la prise Live se dit à la suite. Phrase tenue.

## Mise à jour (C18-fichiers-32, 08, 09)
- « Annuler » est regardé à chaque morceau copié vers Android et juste avant la demande. La session est abandonnée et l'annulation n'est pas avalée. Il ne reste que l'instant même de la demande, qui ne peut pas s'éviter.
- Chaque cause d'échec a sa phrase avec quoi faire, et un test les joue toutes.
- Au retour, le test demande maintenant le message et la confirmation.
- Phrases tenues, sans essai sur un vrai téléphone.

## Fichiers et secrets
- Seuls des fichiers permis sont touchés. Aucun audio, secret, nom de morceau privé ni lien vu dans la différence.

## Vérifications du rapport
- Tests de l'appli : 88 classes, 545 tests, 2 rouges, 3 sautés, les mêmes que ceux nommés. Les neuf classes du lot : 35 tests, 0 rouge, 0 sauté. Exact.
- `:project-model:test` : 1 944 tests, 1 rouge, 13 clés sans usage, dont une seule vient du lot. Exact. Un test y est aussi sauté (`VoiceNotesFileCheck`), le rapport ne le dit pas : sans suite.
- Garde transverse : 48 classes, 757 tests, vert ; partie « langues » rouge, sortie 1. Exact.
- Self-test : 401 verts, 0 rouge, 168 sautés. Exact. Son tampon nomme adb08f278, et le code qu'il a joué est celui de ce commit, documents à part.
- Les deux rouges d'Oracles1215Test sont déjà notés dans le rapport de C18T-13, avec un code d'avant ce lot-là : « hérités » se tient. Je ne les ai pas rejoués sur la base.
- Non vérifié : la passe large de 2 469 tests sur 02c018451 et le rejeu de Coquille2SeatTest#a4 seul. Je n'en ai pas eu les résultats. Ce test est bien vert dans la passe finale.

## Constats de la première relecture
1. Morceau abîmé de la liste : **fermé** pour le retour du morceau ; et pour le message, constat A.
2. « Annuler » pendant la remise à Android : **fermé**, avec test et témoin.
3. Tests qui ne gardaient pas « l'appli le dit » : **fermé**.
4. Fichiers abîmés écrasés sur un téléphone plein : **fermé en partie**. Fermé pour la liste et pour la comparaison par longueur ; reste l'ouverture, constat B.
5. Prise oubliée effacée par la prise Live : **fermé**, avec test.
6. « Abîmé » dit à tort : **fermé**, avec test.
7. Reprise coupée jamais retentée : **fermé**, avec test.
8. Plusieurs prises dans une phrase au singulier : **fermé**, avec test.
9. Échecs de mise à jour peu testés : **fermé**.
10. Limite de la notification : **fermé**, écrite dans le rapport.
11. « Mes exports » : **fermé**.

## Constats
- A. **Fermé** (était moyen). Le message des morceaux revenus se perdait si un autre morceau s'ouvrait d'abord. Il est gardé par `RepairedSongs` (`ProjectsViewModel.kt:614`) et effacé quand la page l'affiche (`ProjectsScreen.kt:284`). Le test refait un second modèle, affiche la page, puis vérifie que la phrase ne revient pas. Il ne couvre pas l'ouverture réelle d'un autre morceau depuis l'accueil.
- B. **Mineur, prouvé par lecture**. `ProjectOpening.kt:86-94`. À l'ouverture, si les fichiers abîmés n'ont pas pu être gardés à côté, la copie n'est pas écrite tout de suite. Mais une prise en attente (l. 116 et 176) ou le premier changement écrit quand même par-dessus. Il faut un téléphone presque plein. Les décisions ne promettent « rien n'est réécrit » que pour la liste. Aucun test de ce cas. Gardé comme limite, dite telle quelle dans le rapport.
- C. **Fermé** (était mineur). Les sons absents se disent en une seule phrase, avec le nombre de morceaux ; le test le vérifie.
- D. **Mineur, prouvé par lecture, neuf**. `ProjectsViewModel.kt:511-519`. Si un premier morceau revenu est déjà dans le message, pas encore lu, et qu'un second est réparé avant la lecture dans la même séance, la phrase du premier est écrite deux fois. Il faut qu'un morceau s'abîme pendant que l'appli tourne : très rare, et rien n'est perdu. Aucun test de ce cas.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de f3f1f9a07b à 04f3f286fa. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-34-rapport.md`).

Verdict : 0 bloquant, 0 grave
