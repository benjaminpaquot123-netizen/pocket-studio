# Relecture neuve : son-styles-1214-v2
Relu : 1ec434c9e

Conformes : les 17 JSON changés se chargent ; les 14 i18n/*/model.json ont la clé exacte du nouveau conseil pop de basse, sans l'ancienne, traduction fidèle (« répond au kick, entre ses coups ») ; l'ancien texte ne reste que dans le test ; recipes_to_kotlin.py et make_guides.py redonnent à l'identique StyleRecipes.kt, guides/*.json et i18n/en|nl/guide.json ; D1 : kick pop aux pas 0,4,8,12 (build 0,6,8), basse aux pas 2,5,7,10,13,15, aucun chevauchement, PUMP gardé ; D2 à D4 conformes au rapport ; BodyHeardTest cité comme test ancien remplacé ; ni audio, ni secret, ni nom de chanson ou de vendeur.

Mineur
1. bass.json:48 / StyleRecipes.kt:908 : le conseil de la perc DnB dit encore qu'elle « imite un break », alors que D4 l'allège.
2. StyleRecipesListenTest.kt:65 : le test tolère 4 frappes de perc par 2 mesures, le rapport en annonce 3.
3. D1 et D3 testés sur la recette, pas à l'écoute (kick_punch.sh non lancé) : restent « tentés » jusqu'à l'écoute de Benjamin.
4. StyleRecipesListenTest.kt:78 : vérifie la présence de la clé, pas que la valeur est traduite.
5. i18n/hi/model.json:660 : « चोटों » plutôt « blessures » ; « हिट्स » serait plus naturel.
6. Méthode : le commit d87374c7 entre rouge f5764e36 et vert 15e33563 corrige l'accès au conseil ; signalé dans le rapport.
7. host-tests joués sur eq/son-styles-1214 (même contenu audio), pas rejoués ici.

Verdict : 0 bloquant, 0 grave
