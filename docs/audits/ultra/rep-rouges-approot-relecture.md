# Relecture de REP-ROUGES-APPROOT

Trois passages, chacun par un relecteur neuf, en lecture seule :
1. les 57 tests : 0 bloquant, 8 grave (texte plus bas) ;
2. les corrections de ces 8 graves : les 8 levés, 1 nouveau grave (T12-68 refusait « la boucle passe de 1 à 4 mesures ») ;
3. les trois derniers commits (138f4245, da18b3a5, a3b47155) : 0 bloquant, 0 grave.

Chaque classe a été rejouée en entier après sa dernière correction : 12 rouges sur 16, 15 sur 16, 14 sur 15, 9 sur 10. Chaque échec est une `AssertionError` du défaut nommé, aucun « mise en place ».

## Les graves et leur correction

| Défaut | Correction | État |
|---|---|---|
| T17-66 | la page s'ouvre par « Plus › Ma voix », sans prise | levé |
| T12-35 | par l'appli : étoile touchée, puis son cherché dans « Favoris » | levé |
| T12-68 | phrases élargies, puis « passe de… à » rendu au passage 2 | levé |
| T17-57 (×2) | la boîte du message est mesurée, quelle qu'elle soit | levé |
| T17-96 | phrases élargies, négations refusées | levé |
| T17-59 | deux morceaux, l'un ouvert de « Mes projets », puis Pad Live, retour, « Continuer » | levé |
| T17-132 | la même assertion sans le souvenir de la copie | levé |
| T17-38 | second toucher : « rallumée », avec « Annuler » (essai jetable : rouge) | levé |

Petits 11, 12, 15 et 16 du premier passage corrigés aussi.

## Petits restants, non corrigés

- Du premier passage : 9, 10, 13, 14, 17.
- T12-68 : refuse « les parties passent de 1 à 4 mesures », « compte maintenant 4 mesures », « étendue à 4 mesures » ; accepterait « passe à la mesure suivante ».
- T17-38 : refuse « réactivée », « rétablie », « de retour », « est jouée » ; accepterait « ne rejoue pas ».
- T17-96 : refuse « conservés », « toujours là », « n'ont pas bougé » ; accepterait « ne sont plus gardés », « aucun de tes sons n'est resté ».
- T17-57 : un message mis dans une petite fenêtre à part peut faire échouer le test par une exception, pas par une phrase.
- T17-59 : si le morceau est rouvert dès le retour de Pad Live, la dernière assertion est vraie avant le toucher de « Continuer » ; le nom affiché reste la preuve.

## Premier passage : relecture neuve des tests rouges écrits d'avance (APPROOT, T17-RETOUR, T17-ANNULER, T17-FEUILLES)

57 tests lus en entier : 50 annoncés rouges, 7 verts. Aucun test relancé.
- Journaux : RETOUR 16 tests, 15 rouges ; ANNULER 15, 14 rouges ; FEUILLES 10, 9 rouges. Chaque échec tombe sur l'assertion du défaut, aucun sur « mise en place ».
- **Non vérifié : les 12 rouges sur 16 d'APPROOT.** Aucun journal de cette classe trouvé dans le dossier ; jugée par lecture du code seulement.
- Les quatre branches n'ajoutent que leur fichier de test (plus le rapport) ; aucun fichier existant modifié, aucun test n'hérite de HumanTester.
- Chaque défaut des quatre fiches a au moins un test. Échantillon de 12 lignes de faute citées au rapport : exactes.

### REP-APPROOT (`RepApprootRougesTest.kt`)
| Test | Verdict | Raison |
|---|---|---|
| T12-01 | bon | Lit ce qui est dit en rentrant à l'accueil pendant un export. |
| T12-40 | bon | Vérifie la présence et l'absence de l'acide et du remix. |
| T17-49 | bon, petit 13 | La phrase « ajoute une partie » manque bien ; voix posée seule non testée. |
| T17-74 | bon | Mesure ce que l'écran montre après la pose. |
| T17-50 | bon | La carte de séparation manque bien. |
| T17-66 | **grave 1** | Passe par un bouton qui demande une prise : la piste y est créée exprès. |
| T17-75 | bon | Les sons gardés du synthé manquent bien. |
| T17-70 | bon | Compte les touches et la hauteur du pouce. |
| T12-68 | **grave 3** | Refuse de bonnes phrases. |
| T12-37 (×2) | bon, vert | « Déjà fait » : la prise s'arrête bien. |
| REV-L1157 | bon, vert | « Déjà fait » : la barre ne bouge pas. |
| T17-25 | bon | Mesure les vraies places avant et après. |
| T17-21 (×2) | bon | Un retour ferme, un retour remonte : les deux sens. |
| T12-35 | **grave 2** | Compte des étoiles, sans vérifier qu'elles marchent. |

### REP-T17-RETOUR (`RepT17RetourRougesTest.kt`)
| Test | Verdict | Raison |
|---|---|---|
| T17-08 (×3, un vert) | bon | Geste, flèche, et témoin depuis l'accueil. |
| T17-09, 10, 11 | bon | L'écran de départ est vérifié avant et après. |
| T17-12 | bon, petit 14 | Un seul des chemins est testé. |
| T17-13, 14, 15, 16 | bon | Le retour perd bien l'écran de départ. |
| T17-20 | bon, petit 15 | « pad 1 » accepte aussi « pad 10 ». |
| T17-59 | **grave 6** | « Le dernier morceau » n'est ni ouvert ni départagé. |
| T17-79 | bon | Étiquettes fermées et page gardée. |
| T17-22 | bon, petit 14 | « Rouvert, Plus est en haut » non testé. |
| T17-72 | bon | Les réglages de l'appareil manquent bien. |

### REP-T17-ANNULER (`RepT17AnnulerRougesTest.kt`)
| Test | Verdict | Raison |
|---|---|---|
| T17-38 | **grave 8** | Moitié « rallumée » non testée. |
| T17-39, 40, 43 | bon | Le message et « Annuler » sont vérifiés. |
| T17-42 | bon, petit 16 | Seul « remplac » est accepté. |
| T17-44 | bon, petit 15 | « pad 1 » accepte aussi « pad 10 ». |
| T17-51 | bon | Le bouton appelle bien l'arrêt mesuré. |
| T17-31, 41, 56 | bon | Phrase attendue assez large. |
| T17-57 (×2) | **grave 4** | Vert sans rien mesurer si la carte change d'étiquette. |
| T17-131 | bon, petit 11 | « les notes, le son » passerait. |
| T17-96 | **grave 5** | Refuse de bonnes phrases. |
| T17-81 | bon, vert | « Déjà fait », explication plausible. |

### REP-T17-FEUILLES (`RepT17FeuillesRougesTest.kt`)
| Test | Verdict | Raison |
|---|---|---|
| T17-118, 91, 95, 151 | bon | Le texte à l'écran est bien faux. |
| T17-132 | **grave 7** | Un seul des deux cas est vérifié. |
| T17-88 | bon, petit 14 | Pad plein non testé. |
| T17-124 | bon, petit 12 | Mots « cymbale » et « roulement » imposés. |
| T17-154 | vert | Défaut non reproduit ; le rapport le dit. |
| T17-03-SUITE | bon, petit 17 | Une correction par bouton désactivé seul resterait rouge. |
| T12-38-SUITE | bon | « Annuler » ne dit pas quoi. |

### Remarques

### Bloquant
Aucun.

### Grave
1. **T17-66**, `RepApprootRougesTest.kt:223` : `record_choice_mic` fait `openVoice()` puis `startMicTake()` (`AppRoot.kt`, `RecordChoiceDialog`), et `micTakeTrack()` (`RhythmViewModel.kt:2089`) crée une piste pour la prise. Corriger `openVoice` (`AppRoot.kt`, vers 1659) laisserait le test rouge ; de plus, `RecordVoiceWaysTest` attend justement une piste par ce chemin. Correction : ouvrir par `plus_voice` ou `launch_voice`, puis sortir.
2. **T12-35**, `RepApprootRougesTest.kt:403` : le navigateur est monté seul et le test compte des étoiles. Des étoiles mortes verdiraient (`SoundBrowser.kt` ne branche pas `toggleFavorite`) ; une étoile soumise à un rappel nouveau resterait rouge. Correction : passer par l'appli, toucher ☆, vérifier que le son est dans Favoris. Fiche : `sounds/SoundBrowser.kt` n'est pas dans ses fichiers permis, à ajouter (il est dans ceux d'ANNULER : pas les deux lots à la fois).
3. **T12-68**, `RepApprootRougesTest.kt:281` : « La boucle fait maintenant 4 mesures » serait refusé. Correction : accepter aussi « fait (maintenant )?4 mesures », « 4 mesures au lieu de ».
4. **T17-57 (×2)**, `RepT17AnnulerRougesTest.kt:293` : `if (!shown) return` donne vert sans mesure. Passer le message par la `DoneBar`, posée en bas du même écran (`AppRoot.kt`, vers 4536), couvrirait les mêmes boutons et verdirait. Correction : mesurer la boîte qui porte le texte du message, quelle que soit son étiquette.
5. **T17-96**, `RepT17AnnulerRougesTest.kt:365` : « ton son « Ma voix » est resté » et « on a gardé tes sons » seraient refusés. Correction : accepter ton/mon/tes/mes/« Ma voix » avec gardé/resté, dans les deux ordres.
6. **T17-59**, `RepT17RetourRougesTest.kt:279` : le morceau est mis au catalogue sans jamais être ouvert, et il est seul. Mémoriser le dernier morceau ouvert resterait rouge ; prendre n'importe lequel verdirait. Correction : deux morceaux, en ouvrir un par l'appli (pas le plus récent du catalogue), puis Pad Live, puis lire « Continuer ».
7. **T17-132**, `RepT17FeuillesRougesTest.kt:137` : seul `sceneInfo` avec le couple copie/origine est lu. Sans le couple (appli rouverte), l'original pourrait encore se dire copie (`AppRoot.kt`, vers 4676) et le test serait vert. Correction : ajouter la même assertion sans le couple.
8. **T17-38**, `RepT17AnnulerRougesTest.kt:139` : une phrase qui dit toujours « éteinte » verdirait. Correction : second toucher, attendre « rallum » ou « joue », avec « Annuler ».

### Petit
9. T12-68, `RepApprootRougesTest.kt:268` : les parties du morceau rallongées ne sont pas vérifiées.
10. T17-59, `RepT17RetourRougesTest.kt:279` : « Pad Live garde sa carte » non testé.
11. T17-131, `RepT17AnnulerRougesTest.kt:332` : ajouter que le message ne dit pas « les notes ».
12. T17-124, `RepT17FeuillesRougesTest.kt:232` : accepter aussi « transition » et « relance ».
13. T17-49, `RepApprootRougesTest.kt:164` : ajouter le cas d'une voix posée seule.
14. Moitiés non testées : T17-12 par la page Envoyer (`RepT17RetourRougesTest.kt:198`), T17-22 Plus rouvert en haut (`:309`), T17-88 pad plein (`RepT17FeuillesRougesTest.kt:155`).
15. T17-20 (`RepT17RetourRougesTest.kt:262`) et T17-44 (`RepT17AnnulerRougesTest.kt:248`) : écrire « pad 1 » suivi d'autre chose qu'un chiffre.
16. T17-42, `RepT17AnnulerRougesTest.kt:196` : accepter aussi « à la place ».
17. T17-03-SUITE, `RepT17FeuillesRougesTest.kt:264` : le même geste gardé est appelé deux fois ; défendable, à dire dans la fiche.

Verdict : 0 bloquant, 0 grave
