# REP-ETAGE-1B : relecture neuve

relu : 8f4bf462fb5d7170697c415670f3e933b001354e

Relecteur neuf, en lecture seule, sur la base fe86f946af. Il a lu le code et les bibliothèques androidx ; il n'a lancé aucun test.

## Constats

1. **Moyen, nouveau** : `ProjectGate.kt:118-133`, avec `ui/AppRootBack.kt:104-106`, `ui/AppRootWizard.kt:80-90`, `ui/AppRootProjectsPage.kt:131`. Chanson créée par l'assistant ou par « style en une touche », Retour pendant « Ouverture du projet… » : la chanson s'ouvre avec le Guide déjà ouvert, et c'est lui qui prend le Retour gardé. Il se ferme, on reste sur la chanson, qui peut se mettre à jouer ; il faut un Retour de plus, et plusieurs appuis pendant l'ouverture n'en font qu'un. La phrase 1 n'est donc pas tenue en un seul Retour sur ce chemin. C'est le comportement habituel de Retour quand le Guide est ouvert, et avant le lot l'appli se fermait. Aucun test ne le couvre.
2. **Moyen, nouveau, geste réel non essayé** : `ProjectGate.kt:106-133`. Glissement commencé pendant l'ouverture et lâché une fois les écrans là : ce Retour est perdu, il faut le refaire. L'appli ne se ferme pas.
3. **Détail, nouveau** : `ProjectGate.kt`, commentaire après la boucle (« the one held is dropped, the app stays »), inexact dans un cas : assistant ouvert depuis « Mes projets », appli tuée puis rouverte, Retour pendant la lecture. « Mes projets » se ferme derrière l'assistant, qui reste affiché.
4. **Détail, nouveau** : `ProjectGate.kt:106-111`. Pendant la lecture (jusqu'à 20 s), le Retour est gardé sans aucun signe à l'écran.
5. **Détail, nouveau** : `ProjectGate.kt:106-133`. Le Retour gardé est oublié si l'écran est reconstruit pendant la lecture, ou si une autre fenêtre garde le focus plus de 60 images après l'ouverture.
6. **Détail, tests** : `C18t32RetourAssistantTest.kt`. L'attente « assistant ou accueil », reprise de l'ancien test, passe aussi quand on revient à l'accueil sans un mot : à elle seule, elle ne prouve pas la phrase 2. `theAssistantComesBackAtTheSameStepWithMyChoices` exige bien l'assistant.
7. **Détail, tests** : `RepEtage1bRetourOuvertureTest.kt`. Le test du Retour dépend de la vraie limite de 10 s : il peut être capricieux sur une machine bloquée plus longtemps. Celui de la musique prouve que la demande de lecture est consommée, pas que la musique avait démarré.

Les trois papiers du lot disent vrai sur le code, et la cause du point 1 est la bonne.

## Cherché, rien trouvé

Retour volé une fois les écrans là, double action, appli qu'on ne peut plus quitter, ordre des rappels, rotation, arrière-plan pendant l'ouverture, écran de secours après plantage, Retour au premier démarrage, interdits (test sauté, délai allongé, répétition automatique, donnée privée, nom de modèle).

## Pas vérifié

Aucun test joué (les chiffres du rapport sont repris), vrai téléphone, geste réel, passage des `BackHandler` de Compose par le répartiteur de l'activité (supposé), arrêt de la musique avec le vrai moteur audio.

Verdict : 0 bloquant, 0 grave
