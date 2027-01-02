# Relecture neuve : lot T18-05

relu : 9e17e870c774d2fc0aa05ba366da78b62db695de

Relecture du code, des tests, des textes et des captures, contre 5b1bf5b190. Rien n'a été lancé (ni Gradle, ni téléphone). Les zones t18_01 à t18_18 et leur déclaration dans `I18n.kt` sont hors relecture.

## Constats

1. **V2-073 : la phrase n'est pas vraie partout en Simple. Mineur, à corriger en premier.**
   - `mixer/SimpleMix.kt:308` dit « Les ambiances d'effets toutes prêtes sont en Pro. » D'après le code, on les atteint pourtant en Simple par trois chemins :
     - la page Acid 303, permise en Simple (`ui/AppRoot.kt:952`) : elle affiche la carte « Effets » sans regarder le mode (`AppRoot.kt:3971`, `acid/AcidScreen.kt:201`), et cette carte contient les ambiances (`EffectsBox.kt:78`) ;
     - le Guide, « La fiche de la piste », puis « Régler les effets » (`guide/GuidePanel.kt:670`, `guide/TrackSheet.kt:324`, `AppRoot.kt:2530`, aucun filtre de mode) ;
     - « Ce qui joue », sur une piste qui a déjà un effet ou un envoi (`AppRoot.kt:2009` et `2022`, permis exprès en Simple).
   - La phrase d'acceptation est tenue à la lettre : le texte est là, sur le Mix. Mais il envoie en Pro quelqu'un qui n'en a pas toujours besoin.
   - Proposition : parler du Mix seulement, par exemple « Sur le Mix, les ambiances d'effets toutes prêtes sont en Pro. »
   - Classé mineur : aucun geste perdu, aucun réglage touché.

2. **V2-127 : le rapport et les décisions disent plus que le code. Mineur.**
   - Ils écrivent qu'un double toucher à plus de 24 dp de tout point n'enlève rien. Dans `mixer/AutomationCard.kt:942-956`, le point de la case touchée part quelle que soit la distance ; pour les voisins, seule la largeur est mesurée, pas la hauteur.
   - Conséquence rare : doigt loin en hauteur, près du bord droit d'une case, le point de cette case part alors que la poignée voisine est plus proche en largeur.
   - Phrase tenue pour un double toucher sur un point. Corriger le texte du rapport et de la décision suffit.

3. **V2-115 : phrase juste dans le cas courant, pas dans tous. Mineur.**
   - Un volume sans courbe reçoit bien une courbe de morceau dès qu'un morceau existe, et l'enregistrement est refusé en boucle (`rhythm/RhythmViewModel.kt:7310`, `7365-7380`). La condition `songBars > 0` (`AutomationCard.kt:445`) correspond.
   - Le refus dépend du mode de la courbe, pas du réglage : une courbe de volume déjà en mode boucle s'enregistre en boucle, et tout autre réglage dont la courbe est « sur tout le morceau » est refusé sans être annoncé.

4. **V1-122 : curseurs allongés pour rien quand le volume passe au-dessus. Mineur.**
   - `mixer/MixerScreen.kt` (`FitLayout`) : si `gainFirst` et que les volumes des pistes tiendraient seuls, les curseurs grandissent de `whole - lowH`, alors que la carte du dessus les pousse déjà sous le pli. Leur bas descend encore.
   - Le prix « bas des curseurs sous le pli à 360 × 640 » est écrit dans la décision ; cet allongement, non.

5. **V1-122 : cas changés ou ouverts sans test dans ce lot. Mineur.**
   - La hauteur des curseurs change aussi sur deux colonnes à la verticale (tablette), et désormais dans un remix. Aucun test T1805 ne couvre la tablette, le remix couché ni la rotation. Rien de cassé vu à la lecture.
   - Guide ouvert alors qu'on est déjà sur le Mix : le volume général peut sortir de l'écran (`MixerScreen.kt:311-323`). Le rapport le dit, « non mesuré ».

6. **V2-128 : la courbe reste tenue si on arrête puis relance la lecture depuis un autre onglet. Mineur**, déjà écrit dans le rapport.

7. **Preuve du remix. Mineur.** `v1_122_theVolumeShowsOnARemix` était vert d'emblée et ne prouve rien (le rapport le dit). La vraie preuve est dans `T1805MixInSightTest`.

## Phrases d'acceptation

- **V1-122** : tenue, remix compris. Sur les six captures regardées (640, 640 à 130 %, 780 à 130 %, remix 640, remix 640 à 130 %, remix 780), le volume général est entier. À 640 et 130 %, il ne reste que le titre « Volumes » dessous.
- **V2-133** : tenue. Noms entiers avec leur curseur à 640 × 360 et à 360 de haut ; à 130 %, on ne voit que la moitié haute des curseurs.
- **V2-127** et **V2-128** : tenues à la lecture du code et des tests.
- **V2-115** et **V2-073** : tenues à la lettre, avec les réserves 3 et 1.
- **V2-074** : tenue et vraie. `freeInsertSlot` (`Effects.kt:536-544`) prend la place après la dernière utilisée, sinon la première libre.
- **V2-029** : tenue et vraie. Le pad ne se glisse qu'en partant du point.

## Vérifié

- La réponse au refus précédent (4f21799b9f rouge, 0ae291b0ba vert) : les curseurs se règlent maintenant aussi dans un remix, et les pistes de la chanson passent sous le volume général.
- Valeurs lues par les gestes de la courbe : tenues à jour, pas de valeur périmée vue. Le `!!` suit un filtre non nul dans le même appel. Pas de division par zéro vue.
- Tuto actif : les remises en vue automatiques concernées s'abstiennent.
- Traductions de `t18_05.json` : 4 phrases, 14 langues, toutes présentes, sens fidèle. L'ancienne phrase du pad n'est plus utilisée dans le code.
- Aucun fichier hors liste, aucun secret, aucun nom de chanson vu. L'ordre rouge puis vert du journal git correspond au rapport.
- Garde transverse : les 48 classes présentes en XML (24/12, 11:20 à 11:33) sont à 0 échec, comme l'annonce le rapport.

## Pas vérifié

- **Le vert des deux classes T1805** : leurs XML sont absents et leurs dossiers de rapport HTML sont vides. Il reste seulement des captures datées de 11:19. À confirmer par la CI du paquet.
- Le rouge avant correction : lu dans le journal git, pas rejoué.
- Les trois chemins du constat 1 : suivis dans le code, pas joués à l'écran.
- Captures non regardées : 640 sans courbe, 780 avec Guide, remix 780 avec Guide, V2-133 à 360 avec Guide, V2-133 à 411.
- Aucun essai sur téléphone ni sur tablette.

## Relecture neuve pour le paquet 53 (2026-12-29)
Relecture d'un sous-agent neuf, par lecture seule (aucun test joué). Tête relue `9e17e870c7` : le lot avec T18-04 fusionné dessous.
- Textes : comparaison par script de tous les JSON des 14 langues avec la base et les deux parents, 0 écart ; `t18_04.json` 9 clés et `t18_05.json` 4 clés partout.
- Kotlin : un seul fichier touché des deux côtés, `I18n.kt:236`, mêmes lignes présentes une seule fois ; aucune retouche cachée.
- Moyen : le rapport (ligne 3) dit « intégration déjà dedans », ce n'est plus vrai (185 commits de plus), et ne dit pas l'empilement sur T18-04. Fusion d'essai avec l'intégration : sans conflit.
- Moyen : ses résultats (garde, modèle, self-test) datent d'avant la fusion ; à rejouer sur la tête fusionnée, avec les deux classes T1805.
- Petit : `SimpleMix.kt:308`, « Les ambiances… sont en Pro » reste inexact.
- Petit : `AutomationCard.kt:445`, le refus d'enregistrer dépend du mode de la courbe, pas du volume.

Verdict : 0 bloquant, 0 grave
