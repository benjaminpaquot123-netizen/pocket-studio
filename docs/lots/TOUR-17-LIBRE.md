# Tour 17 : vague de 12 testeurs IA en action libre (navigation), feuille de route relue (v2)

Demande de Benjamin (2026-12-21) : « Lance des testeurs ia qui vont uniquement être en libre action et essayer plein de choses. Voir si la navigation tiens la route et intuitif etc. Fait en un lot de 12 et corrige. »
Rôle : BANC + coordinateur de sièges (ni tri ni correction). Branche `eq/tour-17-libre`. Code testé : `3cae7f63c` (v37.7), figé ; les commits d'après ne touchent que `docs/`. Dossier : `docs/audits/ultra/sieges/tour-17/`.
Outils : `scripts/bench/selftest.sh`, `fabrique-sieges.py`, `seat-metrics.py`, `sortie-de-siege.py`. Modèles : `git show origin/eq/tour-16-tutos:docs/audits/ultra/sieges/tour-16/` + `RAPPORT.md`, `consignes-testeur.md`, `sieges-proposes.tsv`.
Déroulé
1. selftest vert, sinon « bloqué ». Puis `consignes-testeur.md` (copie du tour 16 plus les ajouts ci-dessous), `sieges-proposes.tsv`, fabrique.
2. Un siège = un sous-agent neuf, `human-act` seulement, mission `libre`, niveau X (dérogation voulue par Benjamin), 150 gestes. Lots G à J de 3 sièges, un lot à la fois ; `flock` pour les compilations.
3. Après le lot G : lire `seat-metrics.py` et les incidents. Deux sièges sur trois arrêtés par le banc = « bloqué », pas de lot H. Un siège coupé par le banc avant 100 gestes se rejoue une fois.
4. À chaque lot fini : commit par chemin, push. Rapport à la fin.
Ajouts aux consignes des testeurs
- Partir de sa zone de départ (60 gestes environ), puis aller où on veut. Pas de but imposé, pas de liste d'écrans donnée au testeur. Ne pas lui dire ce qu'on soupçonne.
- À chaque écran neuf, avant de toucher : dire en une ligne ce qu'on croit pouvoir y faire et comment en sortir ; puis vérifier.
- Carnet `perdu:` sans limite de nombre (il remplace les 3 `hesitations:`) : geste | écran | je voulais | j'ai touché | attendu | obtenu | gestes pour m'en sortir | genre (perdu, cul-de-sac, retour surprenant, bouton ambigu, introuvable, trop de pas).
- Deux maladresses au moins : mauvais bouton puis revenir ; quitter au milieu d'une action.
- Cinq promesses « libre: » pour tous, oui ou non avec le geste en preuve : je sais toujours où je suis ; ← me ramène d'où je viens ; je retrouve mon morceau après être parti ailleurs ; chaque bouton touché a fait ce que son nom disait ; rien n'est perdu sans qu'on me prévienne.
- En fin de siège : note de navigation sur 5, le meilleur écran, le pire, une phrase.
Sièges (lot siège, langue, mode, device, options ; profil ; zone de départ)
- G a fr simple phone `fresh=reel` ; 14 ans, jamais fait de musique ; premier lancement et accueil. G b en pro phone ; producteur pressé ; atelier et pistes. G c es simple phone police 130 ; débutante ; J'apprends et tutos.
- H a de pro tablet11Land ; musicien du dimanche ; atelier et table de mixage. H b fr simple phone `main=une` ; 60 ans, peu à l'aise ; Mes morceaux (ouvrir, renommer, copier, supprimer). H c ja pro phone ; confirmé ; synthé et sons.
- I a pt-BR simple phone ; tape vite partout ; Pad Live. I b it pro phone ; veut remixer deux chansons ; Remix. I c fr pro phone ; essaie ← sur chaque écran ; tous les menus.
- J a ar simple phone (droite à gauche) ; curieux ; export et partage. J b ko pro foldable ; cherche les réglages cachés ; réglages et aide. J c fr simple phone360 ; petit écran ; premier morceau, puis passage Simple vers Pro et retour.
Le banc ne sait pas tourner l'écran ni quitter l'appli : aucun siège ne le teste, le rapport le dit.
Incidents du banc déjà connus, jamais comptés comme défauts : outils hors human-act (T12-47), texte d'écran incomplet (T12-48 : vérifier sur l'image), export figé à 100 % et feuille de partage en retard d'environ 10 s (T12-49).
Rapport `tour-17/RAPPORT.md`
1. « Navigation » d'abord : un problème = une ligne, sans doublon, avec sièges touchés (n sur 12), écran, gestes perdus, preuve (siège #geste), gravité, phrase d'acceptation ; classé par gravité puis par nombre de sièges. Les 5 promesses et les notes sur 5, par mode.
2. Tableau écran par siège (vu ou pas) : les écrans que personne n'a trouvés sont un résultat, pas un oubli.
3. Autres défauts dédoublonnés, textes faux, incidents du banc, puis sièges (gestes, buts son/trace/partage) et coût. « Déjà vu au tour 16 » quand c'est le cas ; le reste du « déjà connu » revient au tri.
Interdits : aucun fichier de l'appli ni du banc modifié (dossier tour-17 seulement) ; push sur `eq/tour-17-libre` seulement ; pas de PR ; aucun audio, chanson ou projet de Benjamin ; `git add` par chemin.
Silence total ; seul message permis : « fini <sha> » ou « bloqué : … » au chef (session_01NqonxZBBysqqWBbnsC2VTP) par send_message ; en cas de doute, l'option recommandée.
