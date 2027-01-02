# Tour 18 : la note de chaque fonction

Une seule grille pour toutes les fonctions et tous les sièges. Un siège note les 3 à 6 fonctions de son brief, et rien d'autre ; un défaut vu ailleurs reste une ligne `defauts:`. Une note sans preuve (`#N` du geste) ne compte pas.

## Ce que le siège écrit (une ligne par fonction, dans `rapport.md`)

`- fonction: <id> | trouvee: <seul|aide|non> | gestes: <n> | marche: <oui|en partie|non|pas jugé> | facile: <0-5 ou -> | faite: <0-5 ou -> | preuve: #<n> | pourquoi: <une ligne>`

| Note | Ce qu'elle dit | Comment la donner |
|---|---|---|
| `trouvee` | trouvée sans aide ? | `seul` : en regardant l'écran. `aide` : après trois essais, grâce à l'aide de l'appli (Guide, « ? », tuto, recherche). `non` : pas trouvée, même avec l'aide. |
| `gestes` | combien de gestes | du moment où l'on décide de la chercher à celui où elle s'ouvre ou agit ; les `regarde` ne comptent pas. |
| `marche` | fait-elle ce que son nom promet ? | `oui`. `en partie` : il manque un bout, ou il faut s'y reprendre. `non` : rien, ou autre chose ; à refaire une fois avant de l'écrire. `pas jugé` : pas trouvée, ou le banc ne peut pas le montrer. |
| `facile` | facile d'accès et à comprendre, sur 5 | 5 du premier coup ; 4 une hésitation ; 3 un ou deux mauvais écrans ; 2 trouvée grâce à l'aide ; 1 trouvée par hasard ou après plus de 15 gestes ; 0 pas trouvée. |
| `faite` | bien faite, sur 5 | 5 rien à redire ; 4 un détail ; 3 marche mais ne dit pas ce qu'elle a fait, ou un mot obscur ; 2 pénible ; 1 surprend ou fait perdre quelque chose ; 0 ne marche pas. `-` si `marche` vaut `pas jugé`. |

## Le verdict d'une fonction (calculé par `verdicts.py`, jamais à la main)

Une note compte si elle a une preuve et si `marche` n'est pas `pas jugé` pour cause de banc. On regarde les règles dans l'ordre, la première vraie gagne.

1. **pas jugée** : moins de 2 notes qui comptent. Elle repasse au paquet suivant ; ce n'est pas un bon point.
2. **cassée** : `marche: non` chez au moins 2 sièges, ou chez au moins la moitié des sièges qui l'ont trouvée.
3. **bonne** : aucun `non`, au plus un `en partie` sur quatre, au moins deux sièges sur trois l'ont trouvée `seul`, médiane de `facile` ≥ 4 et médiane de `faite` ≥ 4.
4. **à améliorer** : tout le reste. Le script dit pourquoi : `accès` (introuvable ou `facile` < 4), `façon` (`faite` < 4), `marche` (un `non` isolé ou des `en partie`).

- Un `marche: non` isolé est toujours rejoué au tri avant d'être cru : le banc a déjà menti.
- « cassée » reste une présomption tant que le tri ne l'a pas rejouée. Le tri écrit alors la phrase d'acceptation.
- Une fonction de niveau Pro ratée par les seuls niveaux 0 et 1 est classée `accès`, jamais cassée.
- Incidents du banc connus, jamais comptés : outils hors `human-act` (T12-47), texte d'écran incomplet (T12-48, vérifier sur l'image), export figé à 100 % et feuille de partage en retard d'environ 10 s (T12-49), siège fermé après « rien ne change » sur le ✕ d'un panneau de tuto.

## Le son n'est pas noté par les sièges

Le moteur du banc est une doublure : il dit qu'un son joue, jamais comment il sonne. Une fonction dont le résultat s'entend est notée sur l'accès, l'écran et l'effet visible. Son oreille, c'est l'outil ci-dessous.

| Ce qui s'entend | Outil |
|---|---|
| Un morceau entier comme sur le téléphone : niveau, fondu, silence, saut | `scripts/live-bench.sh` (`ps_live`) |
| Le moteur : justesse, timing, ni NaN ni saturation, effets, master | `scripts/host-tests.sh` |
| Les morceaux de l'assistant, par style | `scripts/song-bench.sh` |
| De vrais projets rejoués | `scripts/real-projects.sh` |
| Micro, latence, chauffe, casque, clavier MIDI | BenStudio Test sur le téléphone, par Benjamin |
