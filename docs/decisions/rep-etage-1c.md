# REP-ETAGE-1C : décisions

- **Page Audio, lettres au-dessus de 130 % : la note que ▶ fait venir sous « Partie : A » n'est pas affichée, et aucune place ne lui est gardée** (`AppRootTracks.kt`, `WithPartHeader`). Raison : la place gardée prenait 120 dp et la liste tombait à 0 dp. Le haut de l'écran dit déjà l'essentiel (« Intro en boucle », « cette partie » sous ▶). Écarté : le seuil seul (la note arrive avec la musique, pousse la page de 70 dp, et « Enregistrer » sort de l'écran à 200 %) ; une note coupée (le tour 11 la veut entière). Retour arrière : annuler `a320773858`.
- **À 130 % et en dessous, rien ne change** : la place est gardée et la note s'affiche (CMA-89).
- Les autres pages gardent leur note à toutes les tailles, et l'écran couché aussi.
