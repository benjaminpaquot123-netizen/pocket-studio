# REP-BANC-SCRIPTS : relecture neuve

Relecteurs : deux agents neufs, en lecture seule, qui n'ont pas écrit le code. Cinq passages : ef3761b4 (premier agent), 1f3aa91d (second agent), puis c6ded32e, 7468e7b0 et c01e58c1 (second agent, textes seuls depuis 1f3aa91d).

relu : c01e58c1

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | bloquant | `selftest.sh` : le self-test neuf mourait après les cas des scripts de lancement (`toy: unbound variable`). | corrigé, rouge f6f2f580, vert 7f63031a ; self-test réel vert ensuite |
| 2 | gêne | Un test de script rouge ne fermait pas la reprise. | corrigé, mêmes commits |
| 3 | détail | Le self-test refusait un dossier de lot ignoré par git. | corrigé, mêmes commits |
| 4 | détail | Deux gestes enchaînés par « ; » en un appel n'étaient pas dits. | corrigé, mêmes commits |
| 5 | gêne | Les 15 minutes du premier écran comptent l'attente d'un autre Gradle. | la phrase affichée le dit |
| 6 | gêne | Une passe où Gradle s'arrête sans résultat, suivie d'une coupure, est rejouée : son rouge est oublié si elle passe ensuite. | limite écrite dans les textes |
| 7 | gêne | Plusieurs gestes en un appel ne sont pas vus à travers `timeout` ou une boucle Python. | limite écrite dans le rapport |
| 8 | détail | Banc mort avant d'avoir sauvé l'état : « refais « fin » » se répète. | limite écrite dans le rapport |
| 9 | détail | Verrou du self-test : refus à tort si le numéro de processus est repris ; deux lancements au même instant passent. | limite écrite dans le rapport |
| 10 | détail | `measure()` pourrait lire `resume.json` pendant son écriture ; verdict faux jusqu'à la mesure de fin de lot. Vu à la lecture, non reproduit. | reste, écrit ici |
| 11 | détail | La décision disait « suivi par git » : un fichier neuf fait aussi repartir de zéro. | corrigé en c6ded32e |
| 12 | gêne | Les deux tests des lignes « chemin: » ne gardaient pas ce que le rapport disait. | corrigé en c01e58c1 |

Vérifié juste : les cinq phrases d'acceptation ont chacune leur test ; aucun test existant affaibli, sauté ou supprimé ; aucun fichier hors de la fiche ; chiffres de PREVOL-257 recalculés (451 → 169 et 292 → 24). Les relecteurs n'ont rejoué ni le self-test entier, ni `test_pre_vol.sh` ; l'équipe les a joués, verts, sur 7f63031a.

Verdict : 0 bloquant, 0 grave
