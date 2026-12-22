# Relecture neuve du lot REP-APPROOT

Relu : e0869771a15b6ce0aeb32031fcd7e2bbafc6b8a9

Relecture neuve par un sous-agent, en lecture seule (aucun test lancé par lui). Deux passages :

1. `acad9445`, le lot entier : 0 bloquant, 0 grave, 7 mineurs. Deux corrigés, rouge puis vert (`RepApprootKeptPlaitsTest`) : un son Plaits gardé ne remplaçait pas l'instrument de la piste ; un son refusé changeait quand même le moteur.
2. `e0869771`, après la fusion de l'intégration (3412c571) : les deux mineurs sont fermés, aucun conflit de sens avec le code entré, fichiers conformes à la fiche.

Mineurs restants, laissés tels quels :

- T17-75 : si le réglage Plaits dormant de la piste est déjà celui du son touché et que ses effets sont refusés, le moteur change quand même (le bon son, sans ses effets, avec l'avis de limite).
- T17-75 : poser un son Plaits sur un autre moteur fait deux modifications, et la question « réglages non gardés » est sautée.
- T17-66 : le choix « une partie / tout le morceau » manque avant la première prise.
- T17-50 : page Remix de l'accueil après un sauvetage au premier lancement (soupçonné) ; notification touchée pendant Pad Live (antérieur au lot).
- T17-49 : TalkBack n'annonce plus la moitié grisée comme désactivée.
- T17-21 : Retour remonte d'un cran si le dossier de départ disparaît pendant la lecture (soupçonné).

Self-test rejoué sur `e0869771` : 391 verts, 0 rouge, 168 sautés.

Verdict : 0 bloquant, 0 grave
