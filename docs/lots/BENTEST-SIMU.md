# Lot BENTEST-SIMU · Benjamin simulé sur BenStudio Test

Branche `eq/bentest-simu`, base 63a5f050ab48e9862e309f9236ca42114bd1d776.

## La fiche, mot pour mot

> Tu es une équipe VÉRIFICATEUR de Pocket Studio, lot BENTEST-SIMU, branche eq/bentest-simu (base 63a5f050ab48e9862e309f9236ca42114bd1d776, l'intégration). Ceci est ta fiche. Lis CLAUDE.md, le haut de docs/audits/ultra/EN-COURS.md et cette fiche. Recopie-la dans docs/lots/BENTEST-SIMU.md.
>
> DEMANDE DE BENJAMIN (2026-12-29, mot pour mot) : BenStudio Test « fasse peaux neuve […] uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. Et quand on clique en bas sur générer rapport il prend uniquement les vert. Et en plus une autre discussion qui simule le test dans l'application pour être sûr que ça marche du premier cou ».
> Le lot jumeau BENTEST-NEUF (branche eq/bentest-neuf) construit la nouvelle version. TOI, tu joues Benjamin : tu utilises BenStudio Test du début à la fin, comme sur son téléphone, et tu prouves que ça marche. Tu ne modifies jamais app/src/benTest ni l'appli : un défaut trouvé se signale, il ne se répare pas ici.
>
> CE QUI DOIT ÊTRE VRAI
> 1. L'accueil ne montre que les paquets et « Générer le rapport ».
> 2. Chaque paquet a 50 contrôles au plus, aucun doublon entre paquets, et TOUS les paquets s'ouvrent et se jouent jusqu'au bout sans blocage, sans plantage, sans attente infinie.
> 3. Paquet fini = vert ; avec des ❌ = vert avec leur nombre ; arrêté = pas vert, et il reprend au même contrôle, y compris après fermeture forcée de l'appli.
> 4. Le rapport contient les paquets verts et rien d'autre : essaie 0 vert, 1 vert, plusieurs, un vert avec ❌, un paquet à moitié. OUVRE le fichier produit et compare son contenu aux réponses données ; vérifie que le partage se lance.
> 5. Les cas de la vraie vie : appel ou écran éteint en plein paquet, retour arrière, double toucher, accord micro refusé, rotation, grand texte, petit écran 360 dp, mise à jour par-dessus la version v37.7 avec ses anciens résultats, rapport envoyé deux fois. Les projets de Benjamin ne bougent pas.
> 6. Chaque consigne est faisable telle qu'elle est écrite : le bouton nommé existe dans l'appli, au même nom et au bon endroit.
>
> CONTRAT DE TESTTAGS : « bentest_paquet_N » (N dès 1), « bentest_paquet_N_fait » (présent seulement si vert), « bentest_paquet_N_avancement », « bentest_oui », « bentest_non », « bentest_passer », « bentest_generer_rapport ».
>
> DÉROULÉ
> A. Maintenant, sans attendre : étudie app/src/benTest et les tests com/pocketstudio/bentest, vérifie si un émulateur Android est possible ici (/dev/kvm, SDK dans /opt/android-sdk ; ne te bats pas plus de 20 minutes), sinon la vraie BenTestActivity sous Robolectric. Regarde aussi le téléphone simulé de la CI (.github/workflows, en lecture). Écris le parcours simulé à l'aveugle, d'après cette fiche et non d'après le code du jumeau : app/src/test/java/com/pocketstudio/bentest/Simu*Test.kt. Prouve que ton outil sait voir un défaut : il doit être rouge sur la version actuelle. Commit, push, puis UN message au chef : « prêt <sha> », et finis ton tour.
> B. Quand le chef t'envoie le sha fini de BENTEST-NEUF : fusionne-le dans ta branche, sans rebase, puis joue tout. Regarde toi-même les captures ENTIÈRES de chaque état. Écris au fil de l'eau docs/audits/ultra/bentest-simu-rapport.md : chaque point ci-dessus avec « marche », « ne marche pas » (étapes exactes, vu, attendu) ou « non vérifié » et pourquoi. Dis nettement ce qui a été vu sur émulateur, sous Robolectric, ou pas vu du tout ; ne présente jamais une simulation comme un essai sur un vrai téléphone.
> C. Défaut trouvé : message au chef « rouge : … » avec le test qui le montre. Le chef le renvoie au jumeau, puis tu rejoues TOUT sur la nouvelle tête. Tout vert : relecture neuve par un sous-agent (bentest-simu-relecture.md), puis « fini <sha complet> ».
>
> FICHIERS PERMIS : app/src/test/java/com/pocketstudio/bentest/Simu*Test.kt (fichiers neufs), docs/lots/BENTEST-SIMU.md, docs/audits/ultra/bentest-simu-*. Tout le reste est interdit ; hors liste = « bloqué : … ».
> INTERDITS PERMANENTS : dépôt PUBLIC (aucune chanson, aucun projet ni rapport de Benjamin, aucun lien Drive ou Artifact, aucun secret) ; `git add` par chemin seulement ; aucun lien symbolique ; push seulement sur eq/bentest-simu ; pas de PR ; rien sur main ni sur la branche d'intégration ; pas de nom de modèle dans un commit. N'envoie aucune APK, ne change pas le numéro de version : la compilation attend le « go » de Benjamin.
> Messages au chef par `send_message`, courts ; sinon muette. Ne t'archive pas.

(Les identifiants de session et de branche du chef ne sont pas recopiés : dépôt public.)

## Étape A (2026-12-29)

- Émulateur : impossible ici (pas de `/dev/kvm`, ni émulateur ni image système dans le SDK). Le téléphone simulé de la CI
  (`ci.yml`, « Emulator smoke test », et `audit-emulator.yml`, à la main) existe, mais il n'a pas été lancé.
  Tout se joue donc sur la vraie `BenTestActivity`, sous Robolectric : une simulation sous Linux, pas un téléphone.
- `SimuPiloteTest.kt` : l'outil (mains, yeux, lecture du fichier partagé) et sa vérification sur une fausse appli qui respecte
  le contrat, avec un défaut planté à la fois : intrus à l'accueil, paquet de 51, contrôle bloqué, doublon, faux vert, paquet à
  moitié dans le rapport, réponse fausse, réponse perdue par une fermeture forcée. 9 tests sur 9 verts : rien à redire sur la
  bonne, chaque défaut vu.
- `SimuBenjaminTest.kt` : le parcours, 10 tests. Sur la version actuelle (v37.7) : 10 rouges sur 10, tous parce que
  « bentest_paquet_1 » n'existe pas. Ce rouge seul prouve peu ; c'est la fausse appli qui prouve que l'outil distingue les défauts.
- Limites connues : la fermeture forcée efface ce que l'appli écrirait en partant, mais garde le même processus (une valeur
  gardée seulement en mémoire dans un `object` ne serait pas vue : à lire dans le code à l'étape B). « Au bon endroit »
  (point 6) se vérifie à l'œil : le test ne prouve que l'existence du nom dans l'appli.

Commande : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.bentest.Simu*'` ; captures et liste des consignes dans
`app/build/simu-captures/`.
