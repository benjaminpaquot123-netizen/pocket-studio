# Relecture neuve : lot C18T-15

relu : bd92d33852b4b3133490d90a270d5a485ff8a21b

## Relecture à la porte du paquet 50

- Fusion : la dernière fusion du lot (c71802e50b) est propre ; refaite à blanc, elle redonne le même contenu au fichier près. Mais elle absorbe 6e60646979 (équipe 17), pas la tête actuelle f99dbefa5b : les équipes 07 et 06, entrées depuis, ne sont pas dans la branche.
- Sans danger à la lecture : la fusion du lot avec f99dbefa5b, refaite à blanc, passe sans conflit. Aucun fichier n'est touché des deux côtés ; le résultat n'ajoute à la tête du paquet que les 13 fichiers du lot, ceux de la ligne « fichiers: ».
- Code relu contre f99dbefa5b (défi, « Gros pads », calcul du score) : les fonctions et couleurs appelées existent encore. Pas de sortie de tableau trouvée (un seul coup, un seul toucher, aucun coup reconnu). Aucun texte neuf, aucun catalogue touché, thread audio non touché.
- Depuis la fusion, un seul changement : la ligne « tests: » du rapport. `*PartyMode*` ne désignait en effet aucune classe. LightsFramePaceTest (dossier perf) et StillPadsEverywhereTest (dossier ui) existent dans app/src/test, et chacune a un test du mode fête.
- Gêne : la ligne « tests: » oublie HumanPadLivePersonasTest (dossier human), qui ouvre « Gros pads », change de page, joue un pad et sort. La matrice de captures (CaptureMatrix…) dessine aussi cet écran.
- Gêne : pour le défi, elle oublie aussi Tour5AppProof4Test (appelle `padColors`, réécrite par le lot), BenchAmeneesTest (étoiles du défi), Tour11PadLiveVerdictsTest et A11yTargetsFixTest. À ajouter, ou à laisser à la CI complète.
- Gêne : pour une main très irrégulière, la phrase « trop vite / trop lent » peut se tromper ; les étoiles ne changent pas (limite écrite au rapport).
- Détails : l'exemple converti n'est pas filtré (limite écrite) ; `livePageColors` n'a plus d'appelant.
- Aucun secret, audio ni lien symbolique dans le diff. Aucun test joué : tout est jugé à la lecture.

## Relecture d'avant l'absorption
relu alors sur 7b8de12817e3412f964642e5ba237a3758d2c268

## Relecture à la porte du paquet 50

- Fusion : le second parent est bien la tête de l'intégration (78bd264476), rien n'est ajouté après. Refaite à blanc : seuls des fichiers de textes étaient en conflit ; aucune clé perdue, aucun texte vidé ; les 91 zones sont là une fois chacune dans les 14 langues.
- Code relu contre la tête actuelle : l'intégration n'a touché aucun fichier d'appli du lot. Elle a changé l'écran des pads voisin (PadLiveScreen.kt) ; les fonctions partagées gardent la même forme.
- Depuis l'ancienne relecture (ecaca82493), hors fusion : seul le fichier de relecture a changé. La liste des fichiers correspond au diff.
- Aucun texte neuf ; ceux du code touché existent dans les 14 langues.
- Calcul du défi suivi à la main : pas de sortie de tableau avec un seul toucher, un seul coup ou des touchers en trop. Rien ne touche le thread audio.
- Gêne : pour une main très irrégulière, la phrase « trop vite / trop lent » peut se tromper ; ni les étoiles ni le nombre de coups ne sont touchés (déjà écrit par la relecture du lot).
- Détail : l'exemple converti d'une autre fréquence n'est pas filtré (limite écrite).
- Détail : `livePageColors` ne sert plus à l'appli après ce lot.
- Aucun secret, aucun audio, aucun lien symbolique dans le diff. Aucun test joué par cette relecture : tout est jugé à la lecture.

## Relecture d'avant l'absorption
relu alors sur ecaca82493a24bc54adfb60cca007dd3691714f0

Relecture neuve de tout le lot (`git diff b95e072e..ecaca824`), à la lecture, sans Gradle. L'ancien et le nouveau `score` ont été recopiés en Python et comparés (120 BPM, 600 à 1 200 essais par cas). La relecture précédente (sur `2c1bca83`) a été lue après coup.

## Trouvailles
1. **gêne** (project-model/src/main/kotlin/com/pocketstudio/model/PadChallenge.kt, `score`, `kept` / `bounced`) : recul de l'allure pour une main très irrégulière (±60 ms). Dans le tempo, niveau 5, premier et dernier coups justes : 0 → 4,4 % d'essais mal jugés. Niveau 3 joué 20 % trop vite : 0 → 0,4 % non dits. À ±40 ms, premier coup juste : 0,2 % au plus. Seule la phrase d'allure est touchée, pas les étoiles. Écrit dans les limites du rapport.
2. **détail** (docs/audits/ultra/c18t-15-rapport.md, « Limites » ; docs/decisions/c18t-15.md, C18-live-68) : la limite du premier coup oublié ne nomme que « Boum boum ». Sur une page à un seul pad « coup », « Ping-pong » (niveau 2) est aussi quatre fois le même coup : premier coup oublié, le défi montre le dernier. Même cause, même comportement qu'avant ; il manque une ligne.
3. **détail** (app/src/test/java/com/pocketstudio/app/padlive/C18t15ResultTest.kt, `wordsAfter`) : le test lit les mots dans l'arbre de l'écran ; il ne prouve pas qu'ils sont visibles ni entiers. Il injecte `ChallengeUi.Done` : ni les touchers ni `ChallengeController` ne sont joués. « Prouvé à l'écran » vaut donc pour les mots dits, pas pour le geste entier.
4. **détail** (app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt:918) : `livePageColors` n'a plus d'appelant, et sa logique est recopiée dans `padColors` (Challenge.kt). Hors fiche, signalé dans le rapport.

## Le test neuf, C18t15ResultTest
- Rouge sur l'ancien code : oui pour 3 tests sur 4, d'après la copie Python. Cinquième coup du roulement oublié : l'ancien montre le coup 7 et dit « trop lent », le nouveau montre le coup 5 et ne dit rien. Rebond 0, 60, 500, 1000 ms : l'ancien dit « trop vite », le nouveau rien. Conforme au « 3 rouges » du rapport.
- Le témoin (`aRushIsSaidTooFast`, 0, 300, 600, 900 ms) est vert avant et après : il prouve que « trop vite » serait bien lu à l'écran. « Trop lent » n'a pas de témoin à lui ; le rouge sur l'ancien code en tient lieu.

## Défaut par défaut
- C18-moteur-36 : tenu à la lecture. Le son est converti au lieu d'être sauté ; durée et stéréo testées. Sans filtre, limite écrite.
- C18-live-68 : tenu. Coups exacts, 1 à 3 pads, 6 niveaux, chaque coup oublié tour à tour : le bon est montré partout, sauf le premier de quatre coups identiques (2). Avec ±30 ms, niveau 5 : 25,5 → 0 % de mauvais coup montré. Aucune étoile perdue sur 8 000 essais au hasard.
- C18-live-103 : tenu au calcul. À 320 dp : pages 44 dp, ▶/■ et ✕ 52 dp ; à 360 dp, écarts de 8 dp comme avant.
- C18-live-65 : tenu. Les couleurs de rechange ne recoupent aucune couleur de bout : un bout seul de sa couleur la garde bien. Défi ouvert, l'exception est écrite.
- C18-live-107 : tenu pour la consigne sans pad « coup » à 100 et 130 %. À 200 %, panneau absent : dit dans le rapport, dans un fichier hors fiche et non modifié par le lot.
- C18-live-108 : tenu à la lecture (`Neon.RedText`).
- C18-live-69 : tenu pour le rebond de la fiche ; voir 1 et les limites écrites (page à un ou deux pads).

## Relecture précédente (2c1bca83)
- Son point 1 tient encore, code inchangé ; le niveau 6 et le « trop vite » non dit, qui manquaient, sont maintenant dans le rapport.
- Ses points 2 et 3 restent réglés. Son point 4 tient encore et est signalé.
- Depuis : un test et des textes seulement, aucun code d'appli.

Fichiers : tous permis par la fiche ; les neuf commits rouges ne touchent que des tests du lot. Ni secret, ni audio, ni nom de modèle précis dans les commits (seulement « Claude » et le lien de session, déjà d'usage dans le dépôt). Thread audio non touché.

## Non vérifié
Aucun test lancé : les chiffres de tests, de rouges hérités et de captures du rapport sont repris tels quels. Ni capture, ni contraste mesuré, ni téléphone. La copie Python n'a pas été confrontée au Kotlin exécuté. Les 22 → 25 % et les 30 % du rapport n'ont pas été remesurés.

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
