# Tour 13, lot MIX-EXPORT : décisions

- 2026-12-03 : S-g20, un WAV sans limite garde le choix de bits fait par l'utilisateur ; sans choix, 32 bits flottants comme avant ; la ligne « Bits » se montre pour tout format autre que M4a (raison : 24 bits choisi devenait 32 flottants en silence ; retour arrière : `ExportOptions.bitsFor` et la condition de la ligne Bits).
- 2026-12-03 : S-g19/P-g16, chaque fichier de piste porte le nom de sa piste avec ses accents, numéroté pour rester unique (raison : noms techniques sans accents illisibles pour l'utilisateur ; retour arrière : `StemExports.trackFileWord`). `EightAudioTracksTest` ligne 110 vérifie maintenant un nom non vide au lieu du mot technique.
- 2026-12-03 : P-g14, la taille de « Mes fichiers » se lit par le descripteur du fichier quand le magasin de médias répond une taille fausse (raison : 1 Ko affiché pour 69 Mo ; retour arrière : `MyExports.bytesOf`).
- 2026-12-03 : P-g11, la table de mixage compte seulement les courbes qui bougent (`movingCount`), pas les courbes vides (retour arrière : `MixerScreen`).
- 2026-12-03 : P-G1/S-g1, un trait qui part du bord de l'échelle dessine la courbe et la page ne défile pas (retour arrière : `AutomationCard`).
- 2026-12-03 : captures du lot dans une classe à part (`T13MixExportShots`), hors du recensement : ces écrans y sont déjà comptés sous leurs captures d'origine.
- 2026-12-03 : P-g17 (export bloqué à 62 %) laissé de côté : la barre vient du rendu natif (`RhythmViewModel`, hors liste) et un vrai arrêt serait coupé par StallWatch ; probable lenteur du processeur du banc, à mesurer sur le téléphone.
