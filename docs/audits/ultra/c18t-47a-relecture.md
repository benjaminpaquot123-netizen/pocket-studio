relu : e883a6dbc8847608e07e4175ee7f729d77b6a09a

# Relecture neuve du lot C18T-47A

Relecteur neuf, en lecture seule : ni test ni Gradle lancé. Code lu au commit `5ccf7e07d` : tout le diff de l'appli et des tests depuis `7594862ad`, les décisions et le brouillon du rapport. Après ce commit, seuls des textes ont changé : le rapport, corrigé selon les remarques ci-dessous, et la fusion des textes du lot 50.

Une première relecture avait précédé, sur `fd31077ac` (0 bloquant, 0 grave, 6 constats) : une lecture de référence trop tardive est réparée dans `5ccf7e07d`, les autres constats sont au rapport.

## Par défaut
- C18-live-129 : tenu à la lecture.
- C18-live-27 : en partie. Reste l'appui refusé juste avant la barre d'un Drop, où le cadenas se pose quand même (`setLiveLock`, fichier interdit au lot, pour 47B).
- AIL-26 : tenu.
- C18-live-62 : déjà fait, aucun code changé.
- C18-morceau-24 : en partie. La porte du contrôleur est prête, pas branchée ; la phrase n'est pas vraie dans l'appli avant 47B.
- C18-morceau-27 : tenu à la lecture, pour « Retirer » comme pour « Changer la référence ».

## Constats
1. Mineur, neuf. `MasterPro.kt`, `close()` : le ménage des références passe avant la sauvegarde de fermeture. Si elle échoue juste après un changement, le disque nomme un fichier effacé.
2. Mineur, neuf. Même ménage sur un projet illisible ouvert vierge sous le même identifiant : ses références partent. Très rare.
3. Mineur, neuf. Import en cours à la fermeture : un fichier que personne ne nomme peut rester jusqu'à une prochaine fermeture.
4. Mineur, d'avant le lot. Un fichier de référence illisible laisse le moteur jouer la précédente sous son nom.
5. Mineur, voulu. Verrou allumé, un doigt qui glisse hors du bouton avant de se lever ne verrouille plus ; aucun test ne le couvre.

La garde de `attach()` : aucun cas normal trouvé où le moteur reste sans référence ou avec l'ancienne.

## Tests
Ils touchent les chemins réparés. `theProChainChangesEverythingInsideOneStep` ne prouve que la porte du contrôleur ; `C18t47aEffectsTest` prouve que le fichier existe encore, pas que le son revient. Le rapport dit les deux.

## Rapport
Quatre remarques. Trois reprises : le test possible mais non écrit de la lecture tardive, les catalogues « non modifiés », les constats 1 à 3 aux restes mineurs. La quatrième, « gêne » au tableau et « moyen » aux lignes `corrige:`, est la correspondance voulue par la fiche.

## Non contrôlé
Les résultats de tests annoncés, l'essai des deux extraits pour 47B, le comportement et le son sur un vrai téléphone, un vrai TalkBack.

Verdict : 0 bloquant, 0 grave
