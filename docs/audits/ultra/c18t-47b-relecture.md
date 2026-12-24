relu : b7f29b6f6133b88bd47947a76a8ed2f1f382a4f4

# Relecture neuve du lot C18T-47B (2026-12-24)

Seconde relecture, par un sous-agent neuf, par lecture du code seulement (aucun test rejoué). La première, sur `f7c6abc65`, avait donné 0 bloquant, 1 grave (quitter le Live avec une piste coupée ou la 303 déplacée ne disait rien) : réparé depuis.

- C18-live-118 : en partie (le mot est dit, le décompte part encore ; le rapport le dit).
- C18-live-97, C18-live-07, V1-113, C18-morceau-11, C18-morceau-12, C18-morceau-15, C18-morceau-24, C18-live-27, V1-057 : tenu.

Constats :
1. Mineur, `rhythm/RvmLiveReset.kt:32-39` : le mot de « Tout remettre » sort dès qu'un canal a un envoi, un bouton déplacé ou un égaliseur, même jamais touchés par l'utilisateur ; il peut revenir à chaque appui.
2. Mineur, `C18t47bLiveWordsTest#controlLeavingWithNothingOnSaysNothing` : le commentaire annonce qu'un mot déjà posé n'est pas remplacé, le test ne le vérifie pas.
3. Mineur, `C18t47bCurvesTest#emptyingAPartsCurveKeepsTheOtherParts` : ne vérifie pas que la partie montrée est vidée.
4. Mineur, `C18t47bLiveBruitTest` : n'importe quel mot suffit ; le décompte n'est pas testé.
5. Mineur, `it/c18t_47.json` : « Ritoccalo dopo » se lit « retouche-le », mieux « Toccalo di nuovo dopo » ; `hi` : « यह Noise » laisse un mot latin.

Non vérifié par la relecture : les contrôles du tuto (`TutoChecks.kt:2057` et `2128`) face aux nouveaux « Vider » et « Par partie » ; la bonne partie montrée dans la carte des courbes ; « Drop » en chinois et « piste » en turc ; les résultats de tests cités.

Verdict : 0 bloquant, 0 grave
