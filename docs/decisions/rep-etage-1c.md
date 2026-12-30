# REP-ETAGE-1C : décisions

- **Page Audio, lettres au-dessus de 130 % : les notes de lecture sous « Partie : A » (boucle, morceau qui joue) ne sont pas affichées, et aucune place ne leur est gardée** (`AppRootTracks.kt`, `WithPartHeader`). Raison : la place gardée prenait 120 dp et la liste tombait à 0 dp au banc, avec le message du moteur (178 dp sans lui, en français). Le haut de l'écran dit déjà l'essentiel (« Intro en boucle », « cette partie » sous ▶). Écarté : le seuil seul (la note arrive avec la musique, pousse la page de 70 dp, et « Enregistrer » sort de l'écran à 200 %) ; une note coupée (le tour 11 la veut entière). Retour arrière : annuler `a320773858`.
- **À 130 % et en dessous, rien ne change** : la place est gardée et la note s'affiche (CMA-89).
- Les autres pages gardent leur note à toutes les tailles, et l'écran couché aussi.
- **La note d'attente (« … arrive à la prochaine mesure ») reste affichée**, même au-dessus de 130 %, où elle pousse la page. Raison : rien d'autre ne le dit sur la page.
