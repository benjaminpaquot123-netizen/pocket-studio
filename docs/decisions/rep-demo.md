# Restes de « Montre-moi », de la découpe et du choix d'un son (lot REP-DEMO, 2026-12-31)

Phrases d'acceptation : celles du tableau de `docs/audits/ultra/rep-demo-rapport.md`.

## Choix

- 2026-12-31 · **Pendant « Montre-moi », le sens d'un trait se lit sur mon projet, pas sur l'écran** (C18-rythme-313) : la première case touchée décide. Raison : l'écran montre encore les coups de la démonstration. Retour : `Stroke` dans `RvmDrumPattern.kt`.
- 2026-12-31 · **« Vider · Mesure n » laisse le triolet commencé dans la mesure d'avant** (C18-rythme-313), pendant une démonstration ou non. Raison : ce coup n'est pas écrit dans la mesure vidée. Retour : `hitsOnly` dans `RvmDrumPattern.kt`.
- 2026-12-31 · **Une coupe enlevée pendant la recherche reste enlevée même si la recherche la retrouve à 0,2 % près.** Raison : la recherche ne retombe pas toujours au même endroit ; c'est l'écart que la découpe tient déjà pour « la même coupe ». Retour : `SAME_CUT` dans `RvmSlicer.kt`.
- 2026-12-31 · **L'appui long sur une piste n'ouvre que son menu** (V2-135) ; l'appui court la choisit toujours. Raison : phrase de la fiche. Retour : `onLongClick` dans `TrackBar.kt`.
- 2026-12-31 · **Un geste sur la grille pendant « Montre-moi » garde la mesure montrée** : la page ne suit plus cette démonstration. Raison : elle tournait sous le doigt et coupait le trait. Retour : `putDemoAway` dans `RhythmScreen.kt`.
