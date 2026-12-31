# Relecture neuve : lot P-38

relu : e65629bf094e310be22fd6395ebb9c98533b0dc8

Avant le relais du paquet 54, le lot seul avait été relu sur 0692e8228cb2bd27e4ad3c766ff81e4c55dc5f81.

Les mesures ont été faites sur `8bb89b9dcc` ; depuis, seul le rapport `docs/audits/ultra/p-38-rapport.md` a changé (un commit de texte, diff relu, aucun code, aucun test relancé).

- Relu : les deux diffs du lot (`d1edf09144..0d9a47372a^1` et `0d9a47372a..HEAD`), `MidiFile.kt`, `RvmImportMidi.kt`, `ShareSong.kt` (diff), `p_38.json` (14 langues), les tests `P38*` du modèle, `P38ShareNoLimiterTest`, `P38MidiImportTest`, le rapport et les décisions. Régressions jugées contre `416929e213`, dont l'ancien lecteur a tourné à côté du nouveau sur les mêmes tirages.
- Lancé : tous les `P38*` de `:project-model` (verts), et des tests jetables, supprimés depuis (`git status --short` vide) :
  - 147 368 fichiers abîmés (octets changés, fichiers coupés) ;
  - 60 000 allers-retours de projets en 3/4, 4/4 et 5/4, puis 20 000 avec les mélodies sur les pas ;
  - 12 000 projets avec 808 décalée à la main, deux pistes, 303 et parties répétées ;
  - 12 000 fichiers écrits par l'ancien export ;
  - 1 500 fichiers d'ailleurs par sorte pour 18 sortes de batterie, 1 200 par cas pour 22 cas de mélodies, tous sur la grille.
- Pas lancé : aucun test `:app` (hors consigne). `P38MidiJourneyTest` pas lu. Les pourcentages du jeu à la main du rapport n'ont pas été remesurés. Traductions non jugées par des locuteurs. Ni téléphone, ni vrai logiciel de musique.

## Constats

1. **moyen**, `MidiFile.kt:568` avec `:573` : au retour d'un fichier de l'appli, des notes de 808 disparaissent sans être comptées. Les notes de 808 tombées après la fin de la boucle sont toutes ramenées à son dernier vingt-quatrième ; celles de même hauteur s'y confondent, et `cutFrom` ne compte pas les doublons.
   - Cas : une mesure à 174, 808 sur le pad 1, roulement sur le tout dernier pas, retardé à la main.
   - Mesure, retard de 40 ms : sans swing, roulement de 4, 1 note perdue ; swing 0,5, roulement de 3, 1 perdue ; roulement de 4, 2 perdues. Retard de 20 ms, swing 0,5, roulement de 4 : 1 perdue. `leftOut.notes` vaut 0 à chaque fois. Dans le tirage large : 5 projets sur 12 000.
   - Avant le lot : aucune note perdue, mais la boucle s'allongeait. C'est donc nouveau, et ce n'est pas réparé. Pas grave : il faut à la fois une 808, un roulement de 3 ou 4, le dernier pas et un fort retard.
   - Dit au rapport (« À savoir », deuxième point). Nuance : la perte dépend aussi du swing ; à 20 ms, seul le roulement de 4 avec swing 0,5 a perdu une note dans mes mesures. La phrase donne la plage, pas une perte à chaque fois.
2. **mineur**, `MidiFile.kt:630` : une 808 jouée en avance sur une double croche swinguée perd son avance au retour ; elle revient pile sur le pas.
   - Mesure, swing 0,5 à 120 : avances de 10, 20 et 40 ms, notes aux ticks 82, 80 et 76 du fichier ; toutes reviennent sur le pas (72 dans l'appli, joué à 84).
   - Dit au rapport (« À savoir », troisième point), exact. Avant le lot : même place dans l'appli, avec en plus le swing perdu ; ce n'est pas une régression.
3. **mineur**, `docs/audits/ultra/p-38-rapport.md`, « À savoir », premier point : « peut bouger d'un vingt-quatrième quand le swing est fort » était inexact au swing le plus fort.
   - Mesure : swing 0,75, note de mélodie au vingt-quatrième 78, revenue à 80, soit 2. Autant de projets touchés avant le lot (1 648 sur 60 000 des deux côtés). Phrase corrigée : dit au rapport, exact.

## Vérifié sans constat

- Fichiers abîmés : aucune autre exception que l'erreur de lecture prévue, aucun compte négatif, 9 ms au plus lent. Aucune boucle sans fin trouvée à la lecture.
- Aller-retour, mélodies sur les pas : 0 case de batterie changée, 0 note de mélodie bougée ou perdue sur 20 000 projets, aux swings 0, 0,17, 0,33, 0,5 et 0,75. Le swing revient toujours (perdu dans 42 759 projets sur 60 000 avant). Un projet en 3/4 ou 5/4 importé dans un projet en 4/4 prend des mesures entières de 4/4 ; c'est la règle écrite dans le code.
- Deux pistes, 303, parties répétées : 0 écart hors 808. Avec la 808, tous les écarts viennent de coups décalés à la main avec du swing (constats 1 et 2 ; je n'ai pas classé chaque écart un par un).
- Fichiers de l'ancien export : même résultat qu'avant, swing mis à part, sur 12 000.
- Batterie d'ailleurs sur la grille (droit, triolets, triples croches, ornements, roulements, montées, swings de 4 et de 8) : 0 coup principal sur une mauvaise case, 0 mesure de trop. Les roulements étaient faux avant dans 604 à 641 fichiers sur 1 500.
- Mélodies d'ailleurs (droites, triolets, mélanges, swings de 8, 12 et 16, 20 mesures) : toutes s'entendent à leur temps, à un vingt-quatrième près.
- Comptes sur ces fichiers d'ailleurs : notes entrées plus notes annoncées égalent les notes du fichier, partout.
- Message de swing : jamais sur les rythmes droits ordinaires. Il paraît sur certains rythmes de triolets seuls et d'ornements ; cette famille est décrite au rapport.
- `RvmImportMidi.kt` et `ShareSong.kt`, à la lecture seulement : garde du projet encore là, nombre annoncé avec les coups de batterie, « sans limiteur » pour le WAV seul.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### p-38 : relecture de la fusion de relais

Tête lue : e65629bf09 (fusion ; parents 4a8056d4e7 = origin/eq/p-38, et 88cd40433b). Pas de commit de compte rendu ajouté.

#### Lu et vu
- Conflits : les mêmes i18n ajoutés des deux côtés que p-37, plus `p_38` ; côté rempli gardé partout.
- Hors i18n, aucun fichier ne diffère des deux parents à la fois.
- i18n : JSON valides, aucun doublon dans un fichier, aucune clé perdue, 14 langues.
- `RvmImportMidi.kt:54` est le seul appelant de l'import côté appli ; les champs neufs (`swingLeft`, `drumHits`) ont une valeur par défaut. La phrase de `RvmImportMidi.kt:82` est dans `p_38.json`.
- Aucun commit des lots du dessous absent de p-38 ne touche `MidiFile.kt` ni `RvmImportMidi.kt`.
- `ShareSong.kt:28-33` (`noLimiter`, faux par défaut) : `RvmShare.kt:70` l'appelle sans lui, donc l'ancien comportement est gardé.
- Ligne « fichiers: » (`p-38-rapport.md:149`) comparée par script au diff : identique.
- Aucun lien symbolique ; json, kt et md seulement ; ni audio, ni secret vu.

#### Constats
- Bloquant : aucun. Grave : aucun.
- Mineur (déjà annoncé par le rapport, S-55-1 « en partie », lignes 88-104) : le partage sans limiteur n'est pas branché. Le rapport comptait sur p-03 ; p-03, placé dessous, ne l'a pas fait. `ShareSheet.kt:1312-1326` renvoie toujours vers l'export de Mix. Aucune régression, mais S-55-1 ne doit pas être compté comme corrigé.

#### Non vérifié
- Aucun test joué, rien compilé. `MidiFile.kt` (506 lignes changées par le lot) n'a pas été relu ligne à ligne : la fusion ne le change pas. Traductions non jugées.

Verdict : 0 bloquant, 0 grave
