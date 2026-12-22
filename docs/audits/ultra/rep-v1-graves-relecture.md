# Relecture neuve du lot REP-V1-GRAVES

relu : 15d209e17333d5d46cf66b2cb57d271142cda15b

Relecteur neuf (sous-agent, lecture seule, aucun test lancé par lui), sur tout le lot depuis `0b6cea0e`. Ses trouvailles sont recopiées ici par l'équipe, sans changer leur gravité ni le verdict. Une relecture neuve de `48a3ec76` avait trouvé un autre grave (passage posé dans la brique ouverte) : corrigé en `2259e325`, relu ici.

## Vérifié

- Aucun fichier interdit touché ; `RecetteReprise.kt` : ligne 41 seule ; `LiveRemixCellTest.kt` : la dernière assertion et les commentaires qui la décrivent. Aucun texte neuf, format des projets inchangé. Ce que le rapport affirme sur le code correspond au diff.
- V1-002 tenu, V1-001 tenu, V1-003 tenu (par lecture) : les trois phrases d'acceptation prises à la lettre. Exception pour V1-003 : la variante du point 1.

## Trouvailles

1. **Grave, ouvert, antérieur au lot** (établi par lecture, non rejoué) : `Scenes.kt` (`syncScenes`, `scenesInUse`). La dernière brique, sans nom, a seulement une batterie de longueur standard ; on met un passage dans sa case Remix, puis on vide sa batterie (brique non affichée, ou quittée ensuite) : la brique est rangée, la case dit « vide » et un toucher ouvre le menu au lieu de jouer le passage. Le passage n'est pas perdu : ↶, ou « Toute la chanson ici », fait revenir la brique. Variante : « Toute la chanson ici » sur une brique sans nom qui a des notes, puis vider ses notes. Piste : compter les cases Remix dans `scenesInUse` (règle le premier cas, pas la variante). Note de l'équipe : bloqué, `Scenes.kt` est dans le lot ouvert `eq/rep-morceau`, qui ne touche pas à ces fonctions.
2. Mineur, créé par le lot : une brique vide nommée par l'utilisateur exactement comme le passage prend le nom de la chanson (avant, son nom était effacé).
3. Mineur, déclaré : nom de brique périmé après un second passage, ou une chanson renommée ; la case dit juste.
4. Mineur, créé par le lot : chanson sans nom, « Chanson » est enregistré dans la langue du moment.
5. Mineur, déclaré : commentaires périmés dans `LiveScreen.kt` (431, 1279, 1282), fichier interdit.
6. Mineur : les tests d'annulation regardent le projet, pas la commande envoyée au moteur ; aucun test d'un passage envoyé dans une ligne lointaine (D avec seulement A).
7. Mineur, soupçonné : `VideoSheet.kt:113-118`, retour par geste (Android 14 et plus), le panneau pourrait rester légèrement rétréci après le refus. À voir sur téléphone.

## Pas pu vérifier

Les résultats de tests annoncés, le rendu à l'écran, le téléphone.

Verdict : 0 bloquant, 1 grave
