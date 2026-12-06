# Tour 13, lot MIX-EXPORT : décisions

- 2026-12-03 : S-g20, un WAV sans limite garde le choix de bits fait par l'utilisateur ; sans choix, 32 bits flottants comme avant ; la ligne « Bits » se montre pour tout format autre que M4a (raison : 24 bits choisi devenait 32 flottants en silence ; retour arrière : `ExportOptions.bitsFor` et la condition de la ligne Bits).
- 2026-12-03 : S-g19/P-g16, chaque fichier de piste porte le nom de sa piste avec ses accents, numéroté pour rester unique (raison : noms techniques sans accents illisibles pour l'utilisateur ; retour arrière : `StemExports.trackFileWord`). `EightAudioTracksTest` ligne 110 vérifie maintenant le nom exact « audio-7 » au lieu du mot technique.
- 2026-12-03 : P-g14, la taille de « Mes fichiers » se lit par le descripteur du fichier quand le magasin de médias répond une taille fausse (raison : 1 Ko affiché pour 69 Mo ; retour arrière : `MyExports.bytesOf`).
- 2026-12-03 : P-g11, la table de mixage compte seulement les courbes qui bougent (`movingCount`), pas les courbes vides (retour arrière : `MixerScreen`).
- 2026-12-03 : P-G1/S-g1, un trait qui part du bord de l'échelle dessine la courbe et la page ne défile pas (retour arrière : `AutomationCard`).
- 2026-12-03 : captures du lot dans une classe à part (`T13MixExportShots`), hors du recensement : ces écrans y sont déjà comptés sous leurs captures d'origine.
- 2026-12-03 : P-g17 (export bloqué à 62 %) laissé de côté : la barre vient du rendu natif (`RhythmViewModel`, hors liste) et un vrai arrêt serait coupé par StallWatch ; probable lenteur du processeur du banc, à mesurer sur le téléphone.
- 2026-12-03 : S-G4, la zone de prise du plafond d'un fader passe à 20 dp de haut et 21 dp de large (`Console.kt`, `CAP_GRAB_Y`/`CAP_GRAB_X`) ; un glissé qui tombe à côté fait défiler la page (raison : à 130 %, glisser le Mix posait le fader Basse à −∞ ; retour arrière : les deux constantes).
- 2026-12-03 : S-g11, le badge FX d'une piste est un bouton qui ouvre ses effets (retour arrière : `strip_fx_$index` dans `Console.kt`).
- 2026-12-03 : relecture, avertissement « Le son risque de saturer » quand 16 ou 24 bits sont choisis sans limiteur (phrase existante, 32 bits flottants n'en a pas besoin ; retour arrière : `ExportOptions.kt`, `export_bits_clip`).
- 2026-12-03 : relecture, le badge « Ce qui bouge » d'une piste ne compte que les courbes dessinées, une par cible (retour arrière : `lanesOn` dans `MixerScreen`).
- 2026-12-03 : les courbes d'automation restent de gauche à droite dans toutes les langues (enveloppe `LeftToRight` déjà en place ; aucun changement, test ajouté).
