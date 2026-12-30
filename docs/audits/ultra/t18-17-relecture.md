# T18-17 : relecture neuve
relu : 73ea5c6cb2cb02d24b0779ee42408255b963fa29

Relecture par un agent neuf, en lecture seule : le code de `dd0573e04..aa28fab29`, puis le rapport et la décision sur la tête ci-dessus, où `app` et `project-model` sont identiques. Aucun test, aucune compilation, aucune capture : les résultats annoncés sont ceux du rapport. Une première relecture, d'un autre agent, avait trouvé deux graves, corrigés ensuite (`4ee02a4b4c`, `aa28fab290`).

## Phrases
- V1-104 : tenue. Un dossier « @… » ouvert d'office ferme encore au retour, comme décidé.
- V2-141 : tenue. Les autres familles restent affichées après.
- V2-108 : tenue ; le tri se fait avant la coupe.
- V2-142 : tenue dans la bibliothèque ; pas dans le choix d'un pad du Live, ni dans l'assistant.
- V2-065 : tenue, aussi au deuxième toucher.
- V2-064 : tenue dans le cas courant ; deux exceptions ci-dessous.
- V2-099 : tenue pour les pads de batterie. Le test passe par la vraie appli et trouve un son sur les pads ; il ne contrôle ni que ce sont ceux du pack, ni Annuler (lu dans `RvmPutKit.kt`, pas testé), ni un pack tout juste arrivé.
- V2-070 : tenue dans la bibliothèque ; pas dans le choix d'un pad du Live.
- V1-018 : tenue dans la liste et la corbeille.

## Gênes, non prises
- `ui/AppRootPadLivePick.kt` (hors de la liste du lot) : destination en petit gris, favori d'une autre famille non dit. L'assistant ne le dit pas non plus.
- Assistant, sons de synthé, pad du Live : ouverts dans le dossier d'un pack, il y faut deux retours. La décision nomme les deux premiers, pas le pad du Live.
- Recherche : tous les sons triés à chaque lettre, sur le fil d'interface. Saccade possible avec beaucoup de packs, non mesurée.
- « C'est prêt » n'est plus sous le doigt quand le dernier pack à prendre arrive depuis la recherche. Le test garde exprès un autre pack à venir : il ne couvre pas ce cas.

## Détails, non pris
- Un second téléchargement efface le « C'est prêt » du premier ; s'il échoue, la ligne ne revient pas.
- Pack pas encore relu après 5 s : bibliothèque fermée, rien de posé, sans message.
- Le bouton du kit remplace les 16 pads, comme « Kit ▾ » : une voix posée sur un pad s'en va, sans question (Annuler est prévu). Oublié dans les limites du rapport.

Traductions : la phrase ajoutée relue en 14 langues, aucune erreur vue (pas de relecteur natif).

Verdict : 0 bloquant, 0 grave
