# L30-TUTO-1 (tuto 4/6) : rapport

Branche `eq/l30-tuto-1`, base 6b5b6fcc0. Rouge puis vert par défaut ; « tenté » tant qu'un testeur neuf ne l'a pas constaté.

## Tentés (corrigés côté code, à constater)
- **TUTOB-33** (Detroit, t9-18 #12) : la Fin dit « la batterie » mais ne gardait ni caisse claire ni ride : `make_fin` garde
  maintenant toute la batterie (`kick,snare,hat,open_hat,perc,ride,pad`). Les repères du mix parlaient de « cordes » et de
  « cloche », pistes absentes de l'écran : ils nomment les pistes « Accords » et « Mélodie » (14 langues).
  L'Intro garde son kit d'avant (sans caisse ni ride, relecture neuve). Test : `L30TutoPartSaysWhatPlaysTest`.
- **TUTOB-34** (t9-06 ko, t9-34 ja, tour 6 #61) : le compte des coups à effacer disait « 4 coups en trop ici (barrés) »,
  comme une faute, et « barré » alors que la grille montre des croix rouges. Il dit maintenant la consigne :
  « Efface 4 coups ici (croix rouges) » (grille de batterie et piano roll, 14 langues, pluriels pl et ar). Les consignes
  ja et nl, qui disaient « cases barrées » (F090 du tour 9), disent « croix rouge » comme l'écran et les 12 autres
  langues ; les tests F090 sont retournés en ce sens. Test : `L30TutoEraseSaysWhatToDoTest`, captures F090 réenregistrées.

## Pas reproduits (test vert gardé)
- **TUTOB-30** : un kit chargé ou « Plus tard » n'est plus jamais proposé (`L30TutoKitOnceTest`, réglé par T15 au tour 9).
- **TUTOB-42** : sur Envoyer, le bouton de retour à l'étape se voit en entier (`L30TutoEndBackOnShareTest`, réglé par F006).

## Laissés
- **TUTOB-31** (nom du kit sur la carte ≠ bouton Kit) : le nom du bouton vient de `KitAndPadSheets.kt` et les mots de la
  carte d'`AppRoot.kt`, tous deux interdits au lot.
- **TUTOB-32** (style à 132 BPM, projet ailleurs) : voulu. Le cours part loin du tempo du style (`TutoTarget.blank`,
  `FAR_TEMPO`) pour que l'étape 2 apprenne à le régler ; changer cela supprime la leçon : décision du chef.
- **TUTOB-33, restes** : t9-17 #170 (pt-BR, « cordas que cantam » quand les accords ont été sautés : le message de partie
  ne sait pas qu'une étape a été passée) ; t9-30 #20 (hi, liste d'instruments de l'Intro), non analysé.
- **TUTOB-34, reste** : `RhythmScreen.kt` (`TutoCrossesSaid`, interdit) garde « coups en trop ici (barrés) » pour des coups
  en trop hors étape d'effacement, où le mot est juste ; ses traductions restent dans `audit1z56.json`.
