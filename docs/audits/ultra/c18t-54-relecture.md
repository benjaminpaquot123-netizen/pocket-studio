relu : 9ccff358f5386c0f4528d8253d4afa9ede09d7a0

# Relecture neuve : lot C18T-54

Sept relecteurs neufs, en lecture seule, se sont suivis ; le dernier a relu tout le code de l'appli et du modèle, et le rapport, sur le commit ci-dessus. Aucun n'a lancé de test : les chiffres du rapport viennent de l'équipe.

## Trouvé et réglé

1. Bloquant (première relecture) : une prise posée sur « tout le morceau » ne pouvait plus commencer après la mesure 8. **corrigé** dans 0a9e950979, constaté à la lecture par les relectures suivantes.
2. Une partie insérée au milieu coupait la voix ; un son gardé retouché s'annonçait encore. Réglé, 0a9e950979.
3. V1-133 : accords appliqués depuis la page des notes pas montrés (8c080245eb) ; application ancienne qui faisait défiler (9a2a60f42d) ; mêmes accords sans un mot (1e09267e04).
4. V1-197 : décompte caché par le découpeur (e517007fee) ; échec d'une prise muet (400120b294), puis qui traînait (68348fad87).
5. « Déjà en place » et « déjà pareilles » restaient à côté du « Fait » suivant (629d513d38, 64292145eb), puis leur effacement emportait d'autres messages (173b63d0ba, 414cf544ec).

## Reste, en détail

- `C18t54MicPlaceTest` vérifie la question et l'endroit choisi, pas que l'enregistrement part après `record_place_go` ; le branchement est juste à la lecture.
- `C18t54StartBarTest` fournit lui-même les mesures permises : ni leur branchement dans `AppRoot.kt` ni la garde de `RvmAudioEdit.kt` ne sont tenus par ce test ; les deux sont là à la lecture.
- La limite de cinq minutes de V1-133 n'est pas tenue finement par un test.
- « Déjà en place » : si la langue change avant l'application suivante, l'ancien mot reste jusqu'à « Compris » (supposé, très rare).
- Les limites annoncées par le rapport (« Choses à savoir ») restent ouvertes, hors de la liste du lot.

Verdict : 0 bloquant, 0 grave
