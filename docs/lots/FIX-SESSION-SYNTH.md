# FIX-SESSION-SYNTH : remettre au vert la CI 862 du paquet session-synth

Branche `eq/fix-session-synth`, partie de `eq/paquet-session-synth` (8289eb01). Rouge prouvé par la CI 862 (run 47023170132).

| # | Défaut | Cause | Correction |
|---|---|---|---|
| 1 | « nothing tagged part_sheet_close » (banc, parcours) | La fiche d'une partie se ferme seule quand le nombre de parties change (break, fin, montée qui fait de la place) ; « Retirer » demande maintenant une confirmation (`part_remove_confirm_<i>`). | `Journey.partIntent` attend « Fait » ou la fermeture, ne touche « Fermer » que s'il est là. Le banc touche la confirmation après « Retirer » (`retirerConfirme`). |
| 2 | « Une montée ajoute une courbe, pas une partie » | Scénario périmé, pas un bug : P-G2 (`buildUpWithRoom`) insère une partie avant une montée plus longue que la partie d'avant, s'il reste de la place. | Le banc calcule les parties attendues (`partiesPourLaMontee`, à partir des mesures de chaque partie lues avant). |
| 3 | GestureBudgetTest : pas de toast « Fait » | Même cause que 1 : la fiche fermée n'a plus de `part_sheet_done`. | Le test lit « Fait » sur la fiche si elle reste, sinon vérifie qu'elle est fermée ; `vm.done` toujours vérifié ; budget de 2 gestes inchangé. |
| 4 | ScenariosRemiseTest « structure trop longue » (6) | L'attente inconditionnelle de `part_sheet_close` épuisait le plafond d'attentes du faux Studio. | Réglé par 1. Le faux écran de ScenariosTest connaît la confirmation du retrait. |
| 5 | ScreenScanTest mixerMoves : HELP 31 > 26, TARGET 3 > 0 | La pastille « Effets · N » devenue touchable (S-g11) : vue 26 x 16 dp, sans « ? ». | Pastille vue au moins 24 x 24 dp ; ses propres mots disent ce qu'elle fait (HelpAbout sur elle-même, comme « La suite » du partage). Aucune acceptation ajoutée. |
| 6 | Emulator smoke test, Build/unit tests | JourneyTest.aFirstSongWithEveryTool:124 → même cause que 1 ; le job « Build » reprend les rouges des shards. | Réglé par 1. |
