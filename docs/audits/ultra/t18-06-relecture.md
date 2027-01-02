# Relecture neuve : lot T18-06

relu : bc28f2960c7af902d6543ef49ce868abe8e55133

Relu : `git diff 32b70beb3f bc28f2960c` (app, project-model, `docs/decisions/t18-06.md`, `docs/audits/ultra/t18-06-rapport.md`) et le code autour, dont `fd75cc1f6c` (vidéo annulée) ligne par ligne.
Lecture seule : aucun test, compilation, capture ni moteur lancé. Les « vert » du rapport ne sont donc pas rejoués ici.

Abréviation : `app/…` = `app/src/main/java/com/pocketstudio/app/…`.

## Constats

1. **Mineur : la fenêtre vidéo fermée sans créer la vidéo laisse le nouveau nom (V2-041).**
   - Code : `app/export/ShareSheet.kt` (action `video`, `renameForShare`), `app/export/video/VideoSheet.kt:294` (`close = { vm.reset(); close() }`), `app/rhythm/RvmProjectName.kt:74-84`.
   - Scénario : « Mon projet 1 », je tape « Mon tube », je touche « Vidéo », puis « Fermer » avant de créer (ou après un échec). Le morceau reste « Mon tube », sans étape ↶ pour revenir.
   - Suite : l'attente reste en place. Une vidéo lancée plus tard sans retouche, puis annulée, rend « Mon projet 1 ».
   - Mineur parce que le nom est celui que la personne a tapé et que l'interrupteur annonçait le changement. Ni le rapport ni les décisions ne le disent : ils ne citent que le morceau « retouché avant de lancer ».

2. **Mineur : une écriture automatique de l'appli peut passer pour une retouche, et la vidéo annulée ne rend alors pas le nom.**
   - Code : `app/rhythm/RvmProjectName.kt:79`, `session.undoTop !== step`. La comparaison porte sur l'identité de l'étape. Or `editEverywhere` recrée toutes les étapes (`History.rebase`).
   - Scénario : entre le changement de nom et le début de la vidéo, un passage par `editEverywhere` (page de pads remplie seule, essai d'accords) change cette identité sans geste de la personne. Le nouveau nom reste.
   - Peu probable : la fenêtre vidéo est ouverte à ce moment-là.

3. **Mineur : rendre le nom peut réécrire un ancien nom choisi à la main.**
   - Code : `app/rhythm/RvmProjectName.kt:41-46`. `giveNameBack` remplace `r.name` par `r.old` dans toutes les étapes de l'historique, y compris celles qui portaient déjà ce nom avant le partage.
   - Scénario : morceau nommé « Mon tube » à la main, renommé ensuite « Mon projet 1 », partagé sous « Mon tube », puis annulé. ↶ sur l'ancien changement de nom ne rend plus « Mon tube » : l'étape ne fait rien de visible.

4. **Mineur : une courbe de 128 pas se décale dans une partie dont la longueur n'est pas un multiple de 128 pas (V2-116).**
   - Code : `app/rhythm/RvmAutomationRecord.kt:131-136` (`coerceAtMost(AutomationLane.STEPS)`), lecture dans `engine/src/main/cpp/core/Engine.cpp:1574` (`at.local % lane.loopSteps`).
   - Scénario : partie de 12 mesures (192 pas ; un clip en tient 256), batterie d'une mesure. Le geste crée une courbe de 8 mesures. Elle est lue depuis le début de la piste : si la partie tourne en boucle sans que la piste reparte, la courbe tombe à une autre mesure à chaque tour. Avant ce lot, la courbe de la longueur de la batterie restait calée.
   - Le rapport annonce la limite de 128 pas, pas ce décalage. Le réglage « Sur toute la partie » a déjà la même limite. À 8 mesures ou 16 mesures en 4/4, rien ne se décale.

5. **Mineur, très rare : un nom tapé peut rester en mémoire après un partage qui échoue avant de démarrer.**
   - Code : `app/export/ShareSheet.kt` (`shareKept.typed = typed`). Le nettoyage n'existe que dans la fin de l'export, `app/rhythm/RvmExport.kt:588-589`.
   - Scénario : moteur indisponible au moment du partage, puis un partage relancé sans titre (« Refaire l'export ») et annulé. La page reprend le nom tapé la première fois.

6. **Mineur : le changement de nom n'est rattaché au partage que s'il date de 300 ms au plus.**
   - Code : `app/rhythm/RvmProjectName.kt:97`.
   - Scénario : téléphone très chargé, plus de 300 ms entre `renameProject` et `shareTakesRename`. L'annulation ne rend pas le nom ; il reste une étape ↶. La limite existait déjà, mais V2-041 en dépend maintenant.

## Vérifié sans constat

- **`fd75cc1f6c`, ordre et fils :**
  - Tout se passe sur le fil principal. `videoBusy` est vrai avant `ExportRun.begin`, et `ended` est écrit avant que l'état repasse à null. Je n'ai pas trouvé de valeur manquée dans le déroulé normal.
  - Annulée (fenêtre ou notification) : nom et saisie rendus. Échec : attend l'essai suivant. Réussie : garde le nom.
  - Les exports du Mix sont ignorés. Un nouveau partage arrête l'attente précédente. Le début de phrase qui reconnaît l'échec est non vide dans les 14 langues.
- **V2-041, V2-129, V2-044 (partage) :** vrais sur la page et dans la fenêtre. Un second partage est refusé avant tout changement de nom, une double annulation est sans effet, et l'annulation d'un export du Mix ne parle pas de partage.
- **V2-040 :** l'interrupteur passe sous le champ dès qu'un autre nom est tapé, d'un seul tenant, en page et en fenêtre.
- **V2-087 :** le choix du volume est juste au-dessus du bouton dans la carte du Mix, absent pour les pistes séparées comme avant.
- **V2-010 :** un seul appelant (Mix du mode Simple), une seule étape ↶, le moteur reçoit la Sortie. Les valeurs −6 dB et −1 dB sont conformes aux décisions. Le bouton à l'écran dit « Tout remettre à normal » (`app/mixer/SimpleMix.kt:254`).
- **V2-030 :** la question compte les mêmes courbes que celles qui partent. Le cas où les courbes du Mix sont inconnues est dit dans le rapport, et le message d'après le couvre.
- **V2-116 :** une partie jouée seule dans un projet avec morceau prend bien la partie à l'écran (`partAtStep(-1)` rend −1). Dans le morceau, c'est la partie entendue.
- **V1-246 :** les textes qui nomment « Structure » dans les écrans du mode Simple regardent le mode. `RvmFreeze.kt` ne le fait pas, mais « Geler » n'est pas proposé en Simple (`app/ui/AppRoot.kt:2664`).
- **C18-rythme-83 :** une partie ou une sélection exportée ne touche plus au niveau du direct ; le morceau entier le règle toujours.
- **Tests :**
  - Les six classes T1806 vérifient leurs phrases, avec des témoins pour V2-010, V2-030, V2-116, V1-246 et C18-rythme-83.
  - Celles du nom et du volume montent l'écran réel ou son contenu. Celle de V2-044 appelle `cancelExport()` et non le geste retour, comme le rapport le dit.
  - `RepRvmExportTest` n'est pas affaibli : le ↶ se fait maintenant pendant le partage, et la suite est couverte par `anEditUndoneAfterTheCancelKeepsTheOldName`.
- **`t18_06.json` :** 14 langues, mêmes 5 clés, sens juste à la lecture (pas de locuteur natif).
- **Rapport et décisions :** pas de promesse au-delà du code, sauf les oublis des constats 1 et 4.

## Non vérifiable ici

- La vraie fin d'une vidéo réussie (encodeur H.264) : simulée dans les tests.
- Le geste retour sur un téléphone, et le rendu réel aux grandes tailles de texte.
- Le son d'une courbe de 128 pas dans une partie de 12 mesures (constat 4) : déduit du code du moteur, pas écouté.

Verdict : 0 bloquant, 0 grave
