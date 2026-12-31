# P-33 : relecture neuve

relu : 6d118bdd7fb489b921efbd6572b4648f5c3ea5c2

Avant le relais du paquet 54, le lot seul avait été relu sur 1eacfacdf4ce614fdbac9d153f9ab0ac83cfa7c0.

Base 416929e213, dernier code 14d1d3d314. Relecture du code et des tests par lecture seule.

## Verdict par point

| Point | Verdict |
|---|---|
| S-n1-1 | tenu |
| S-16-1 | tenu ; l'écran dit « Mon morceau », et non « Morceau » mot pour mot (assumé par le lot) |
| S-66-6 | tenu sur la cause (un seul passage de gel) ; durée non mesurée (constat 5) |
| S-81-3 | tenu pour l'instrument à zones ; le chemin SoundFont n'a pas de test (constat 3) |
| S-86-8 | tenu, avec des limites écrites (constats 2 et 8) |
| S-74-7 | tenu |
| S-74-11 | tenu |
| S-02-1 | tenu |
| S-02-7 | tenu |
| S-74-9 | tenu |
| S-67-6 | tenu ; un choix reste discutable (constat 6) |
| N-02-1 | tenu (cas limite au constat 1) |
| N-n1-1 | tenu |
| S-92-1 | déjà fait, test existant |
| S-37-2 | déjà fait, test existant |
| S-23-2 | déjà fait, test existant ; la ligne de journal n'est pas prise (`RvmNoteTakes.kt` interdit) |
| S-55-2 | déjà fait selon la règle V1-231 ; la phrase se lit de deux façons (constat 4) |
| N-02-3 | non pris, raison valable : la couture est dans `RvmPlaceTake.kt`, interdit au lot ; la ligne voulue est donnée |

## Constats

1. **Mineur**, `project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt:202`. `sameLoop` compare le début de la boucle à la fin du passage (`start < punch.until`), pas à une mesure. Un passage de plusieurs mesures commencé une mesure entière avant la boucle la laisserait à son ancienne longueur, et la boucle d'origine ne s'entendrait plus ; `docs/decisions/p-33.md:12` dit pourtant qu'elle grandit dans ce cas. L'écran ne propose pas ce passage (`AudioTracksScreen.kt:886` part de la mesure où le clip commence), donc aucun chemin trouvé pour l'utilisateur. Reste possible : un son plus long que sa boucle, dont on refait deux mesures ; la seconde ne s'entendrait pas. Aucun test ne couvre un passage de plusieurs mesures qui ajoute du son devant une boucle.
2. **Mineur**, régression du lot, avouée au rapport (`docs/audits/ultra/p-33-rapport.md:56`). « Inverser » une piste gelée met sa queue devant : 1 à 8 s au lieu de 1 s. La réparation est dans `RvmAudioEdit.kt:93`, hors liste. À confier à un autre lot.
3. **Mineur**, `app/src/main/java/com/pocketstudio/app/rhythm/RvmFreeze.kt:166`. La réouverture d'une banque SoundFont n'a pas de test. Si la mémoire manque ou si la banque ne s'ouvre pas, le gel continue sans elle et sans le dire : le son gelé peut être faux ou muet.
4. **Mineur**, S-55-2. « Elle garde son nom avec son heure » peut vouloir dire que la voix complétée garde 21:14. Le code lui donne le nom du passage rechanté (21:20), et l'ancienne garde 21:14 dans « Prises » (`Takes.kt:171`). Le rapport ne signale pas cette ambiguïté.
5. **Mineur**, S-66-6. Aucun chronométrage. Un morceau de plus d'une minute sans longue queue est rendu deux fois, donc son gel dure environ deux fois plus.
6. **Mineur**, S-67-6. Un tour qui ne contient qu'une petite note cachée ne joue qu'elle et peut encore sonner creux. Choix noté dans les décisions.
7. **Mineur**, `engine/src/main/cpp/core/AudioTracks.cpp:295`. `markedSeconds` est relu à chaque trame dans la zone de fin : coût borné et faible, mais évitable dans le fil audio. `kTailDeclicks` ne sert plus et son commentaire est périmé (`AudioTracks.h:115`, fichier interdit, avoué).
8. **Mineur**, limites avouées. Un enregistrement ordinaire qui dépasse d'une seconde tout rond peut encore sonner après la fin ; un ancien gel coupé au début n'est pas reconnu. Un export lancé pendant un gel remplace ce que le gel retenait.
9. **Mineur**, rapport incomplet. `project-model/.../i18n/I18n.kt` est modifié (5 lignes, zones p_01 à p_40) sans être nommé dans le rapport. Il vient du seul cherry-pick `ba13e4e6f9`, voulu.

## Contrôles sans défaut trouvé

- Fil audio : ni allocation, ni verrou, ni journal ajouté.
- Fichiers : ceux de la fiche, les tests, les docs et le cherry-pick voulu (constat 9).
- Anciens tests changés : chacun cite sa phrase P-33.
- Lignes ajoutées : aucun secret, email, audio ni nom de chanson vu.
- Compte du rapport exact : 13 réparés, 4 déjà faits, 1 non pris.

## Pas vérifié

- Aucun test lancé : les résultats verts viennent du rapport.
- Rien d'écouté, rien essayé sur un téléphone, ni durée ni mémoire mesurées.
- `AudioEdits.passage` n'a pas été relu en détail.
- La fermeture d'une banque pendant le rendu d'un gel (`RvmSoundBanks.kt:107`) est un risque ancien, ni prouvé ni écarté.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### p-33 : relecture de la fusion posée sur t18-08

Tête lue : `6d118bdd7f` (un commit de texte posé sur la fusion `1688420ac4`, elle-même de parents `4d81ba4282` et `fd7481dee7`).

Lu et vu :
- Fusion : 98 conflits, tous des « ajouté des deux côtés » de JSON de langue (14 langues × p_01, 02, 03, 04, 07, 37, 38) ; le côté p-33 était vide (`{}`), la version remplie est gardée partout. Aucun conflit de code.
- `I18n.kt` est le seul fichier de code changé des deux côtés : la liste p_01 à p_40 y est une seule fois chacune.
- Après la relecture d'origine (`1eacfacdf4`), un seul commit de texte ; aucun code ajouté.
- `engine/src/main/cpp/core/AudioTracks.cpp` (l. 24-52 `markedSeconds`, `frozenTail` ; puis `quietFrom`, `startVoice`, `stop`, `play`) : ni allocation, ni verrou, ni journal, ni appel vers Kotlin ; boucles bornées ; zéro et NaN traités.
- `RvmFreeze.kt`, `TakeLoop.kt`, `Freeze.kt`, `Takes.kt` : les fonctions appelées existent avec la même forme dans la pile ; `withTakes(`, supprimée, n'a plus d'appel.
- JSON : tous valides, aucun doublon dans un fichier, les 3 textes ajoutés présents dans les 14 langues.
- Aucun lien symbolique, audio, secret ni titre de chanson.
- `6d118bdd7f` : un seul fichier, `docs/audits/ultra/p-33-rapport.md`, 5 lignes ajoutées (l. 52-56), aucun code. Il n'ajoute que la mesure ; la ligne « fichiers: » (l. 97) était déjà là, inchangée.
- « fichiers: » dit vrai : les 16 chemins listés sont ceux du diff contre `fd7481dee7`. N'y sont pas les deux textes du lot (`p-33-rapport.md`, `p-33-relecture.md`), et `pre-vol.sh:560` excepte `docs/`.
- « mesure avant: » (l. 55) : `p.cpp` est mot pour mot le programme de `P33MoteurTest` ; les sources `avant` sont celles de `416929e213`, `apres` celles de `14d1d3d314`, identiques à la pile (`fd7481dee7`) et à la tête lue. Les deux programmes déjà compilés, relancés par moi (0,5 s chacun), redonnent tous les chiffres écrits. Les valeurs « après » passent toutes les limites du test.

Constats :
- mineur : `AudioTracks.h:115`, `kTailDeclicks` ne sert plus et son commentaire (queue de 1 s) est périmé.
- mineur : `markedSeconds` est recalculé à chaque échantillon dans la fin d'un clip gelé avec fondu ; coût léger, et la mesure écrite ne le chiffre pas (elle mesure le son, pas le temps de calcul).
- mineur : rapport l. 55, les « 0 » et « 1 » ne sont pas expliqués (1 = la piste joue encore après la fin du morceau), ni l'unité de 0,40 et 0,30 (amplitude ; le son d'essai vaut 0,4 et 0,3).
- mineur : rapport l. 3, « aucune fusion » n'est plus vrai depuis `1688420ac4`.

Pas vérifié : aucun test joué, rien compilé par moi (les programmes l'étaient déjà) ; temps de calcul du moteur non mesuré ; rien écouté.

Verdict : 0 bloquant, 0 grave
