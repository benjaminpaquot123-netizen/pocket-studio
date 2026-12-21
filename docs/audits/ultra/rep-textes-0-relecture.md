# REP-TEXTES-0 : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code.

relu : 43ab6d07

| N° | Gravité | Constat |
|---|---|---|
| 1 | bloquant | `LangTest.kt:34-36` exige un fichier par zone et par langue ; les 20 zones neuves n'en ont pas (280 fichiers). Ouvert : remède hors des fichiers permis. |
| 2 | mineur | Les zones placées après `rep_*` gagnent à la fusion (`I18n.kt`, `table`). Place voulue par la fiche, aucun effet aujourd'hui. |

Vérifié sans rien à signaler : les 20 noms et leur ordre, aucun doublon, aucun fichier du même nom ; les textes affichés inchangés ; `onLive` facultatif, jamais lu, appels existants de `StemBoard` intacts ; `RemixActions.openLive` branché dans `AppRoot.kt` ; seuls les 3 fichiers permis changent.

Verdict : 1 bloquant, 0 grave
