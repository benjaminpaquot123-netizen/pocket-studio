# Robot de BenStudio Test : il écoute dans la durée et son rapport parle français (lot REP-ROBOT, 2026-12-22)

État : tenté. Retour arrière : annuler les commits « vert: » du lot (aucune donnée ni aucun format de projet touché).

## Choix
- **V25-07** : l'accueil du robot et la liste « à retester » nomment, avant le départ, chaque test qui demande la grande police. Raison : un gris annoncé n'est pas une surprise.
- **L-B1, L-R7** : après chaque « sonne » du Remix, une écoute (`ecoute=<ms>`) lit le niveau 4 fois par seconde. Rouge si le son s'éteint, saute, ou reste plus bas d'au moins 12 dB pendant les 4 dernières secondes. Durées : de 3 s (scénario du morceau court) à 30 s (morceau long), 8 à 12 s ailleurs.
- **Une piste seule** (`@seule`) : une voix se tait normalement entre deux phrases ; rouge seulement après 6 s de silence jusqu'à la fin.
- **L-B2** : « Boucle » de la Découpe est une pré-écoute, sans transport en marche. Elle est jugée au son (`@bout`), puis le second appui doit donner le silence : 2 s de calme, attendues 5 s au plus.
- **L-B4a** : la phrase d'Android sur la fermeture est anglaise ; le rapport garde seulement la raison en français. On perd le détail anglais (exemple : « installPackage »), Android le garde de son côté.
- **L-B4b** : au retour après un arrêt en plein test, le journal d'avant (`applog-previous.txt`, 40 dernières lignes, noms de chansons masqués par `AppLog.previous`) est mis de côté dans le dossier du robot, puis joint à `rapport.md`. Raison de la copie : le démarrage suivant de l'appli l'écraserait. Il est joint dans `rapport.md`, pas comme fichier du zip : `Robot.kt`, qui compose le zip, est hors de la fiche.

## Limites connues
- Une vraie chanson qui finit doucement pendant les 4 dernières secondes d'une écoute peut être notée rouge.
- Une baisse de moins de 12 dB, ou qui remonte avant la fin de l'écoute, n'est pas notée.
- Journal joint : les lignes de l'appli qui écrivent un nom de piste, de pack ou de son sans « » sont coupées après leur libellé (`Reprise.NOMS`). Limite : une ligne neuve de l'appli qui écrirait un nom sans « » est à ajouter à cette liste. Un essai arrêté exprès sans ligne de fin joindrait un journal sans rapport avec lui.
- `p_batterie_basse` : le pad posé en live est écouté 8 s (« @bout » : la lecture du morceau n'y tourne pas forcément).
- Limites de l'écoute (vraie musique) : une intro presque muette de 2 s, une boucle très percussive ou une fin de morceau très douce (4 s) peuvent donner un faux rouge ; un bout de plus de 8 s environ, joué une seule fois au lieu de tourner, passe encore au vert.
- Un morceau plus court que l'écoute s'arrête seul (la boucle du morceau est éteinte par défaut) : faux rouge possible. `p_batterie_basse` écoute le premier pad live ; si la basse s'est posée sur un autre pad, c'est un autre son qui est entendu.
