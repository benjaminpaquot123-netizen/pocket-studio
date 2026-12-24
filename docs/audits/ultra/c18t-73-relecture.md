# Relecture du lot C18T-73
relu : 7e7c861af597811a3901591378b1667c7201bb19

Relecteur neuf (troisième passe) sur aba0209cf, lecture seule : aucun test, script ni Gradle lancé par lui. Puis il a relu l'écart jusqu'à 06d66ef2e : quatre fichiers de `docs/audits/ultra/`, aucun code ni test. Le dernier commit du rapport ne fait que prendre son constat 7 ; il ne l'a pas relu. Les deux premières passes (703caeab, puis 47c5e540) : 0 bloquant, 0 grave ; les constats 1 à 3 de la première sont pris dans 47c5e540, le quatrième (256 essais au plus) est écrit dans les décisions.

Le code tient les onze phrases sur les chemins normaux ; pour C18-rythme-166, deux chemins du Guide restent ouverts.

## Constats (1 à 5 laissés ouverts et écrits dans le rapport)

1. **Moyen, hérité, fichier hors liste** : `guide/GuideActions.kt:453-462`. Le « coupe-bas » du Guide met un égaliseur en tête et décale les effets ; les courbes suivent, pas les boutons MIDI appris. Remède : décaler aussi la `midiMap`.
2. **Moyen, hérité, fichier hors liste, dans le champ de la phrase 166** : `guide/GuideActions.kt:217-245` (`tryRevert`). « Copier cette chaîne sur… », bouton appris sur le nouvel effet, puis « Ramener » : le bouton pilote l'effet revenu, et celui oublié à la copie n'est pas rendu. « Annuler » n'est pas concerné. Remède : retirer les boutons dont la case a changé d'effet.
3. **Détail, apporté par le lot** : `Tracks.kt:213-223` (`withoutPartsOf`). Une ligne du Guide qui ne portait que sur les silences de la piste supprimée reste, sans effet. Rien de l'ancienne piste ne revient.
4. **Détail, hérité, hors liste** : `tuto/TutoChecks.kt:1708`. Le tuto fait revenir la première piste sans `intoFirstTrack` ; ne compte que pour une piste supprimée avant ce lot.
5. **Détail, preuves plus étroites que la phrase** : `C18t73MidiKnobTest` ne joue que `setInsertType` ; `C18t73FirstTrackPartsTest` ne joue que `muted`, `play` et `from` sont prouvés par `C18t73TracesTest`.
6. **Détail** : le rapport attendait encore ses dernières mesures. Fait depuis.
7. **Détail, pris** : « aucun siège du banc ne duplique puis vide une basse » était trop absolu ; le rapport parle maintenant des journaux et rejeux gardés, et nomme les sièges proposés 2-Ce et 3-Ee du tour 18.

## Contrôlé

- Ajout, copie et suppression de piste dans `RhythmViewModel` passent par les fonctions du modèle. Aucune perte de données vue.
- La fusion 11acc3b28 (paquet 49) ne touche aucun fichier du lot et n'ajoute aucun autre chemin qui ajoute, copie ou supprime une piste.
- Les tests nommés dans le rapport existent, les commits rouges et verts sont dans l'historique ; les dix fichiers `C18t73*` prouvent ce qu'ils annoncent, aux limites du constat 5.

## Pas vérifié

- Rouges et verts jugés sur les commits et le code, pas rejoués par le relecteur. Rien d'écouté, aucun écran regardé.
- Constats 1 à 4 établis par lecture, sans test rouge.
- Résolution des conflits de la fusion et diff de `TutoPanel.kt` lus en partie ; moteur audio et `pushMixer` non lus : pour C18-rythme-176, seule la présence dans le bus « Musique » est vérifiée.

Verdict : 0 bloquant, 0 grave
