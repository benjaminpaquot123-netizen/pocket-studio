# REP-ETAGE-1B : décisions

- **« Retour » gardé pendant « Ouverture du projet… »** (`ProjectGate.kt`, `BackWhileOpening`) : quand un morceau vient d'être créé ou choisi dans l'appli, un Retour donné pendant sa lecture est retenu, puis rendu une seule fois aux écrans dès que l'un d'eux le prend. Raison : pendant la lecture aucun écran n'écoutait Retour, et Android fermait l'appli. Écarté : ignorer ce Retour (l'utilisateur devrait le refaire) ; faire attendre les tests (le défaut est réel). Retour arrière : annuler `5fea663a16`.
- **Au démarrage de l'appli, rien ne change** : Retour pendant la première lecture quitte l'appli tout de suite, comme avant.
- **Plusieurs Retours pendant la lecture n'en font qu'un.** Raison : on appuie plusieurs fois parce que rien ne bouge, pas pour quitter.
- **Après 60 images sans écran qui prenne Retour, celui qui était gardé est abandonné.** Raison : mieux vaut un Retour à refaire qu'une appli fermée.
