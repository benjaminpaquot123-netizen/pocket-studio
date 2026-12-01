UI review of contact sheets rootA_000 to rootA_034. All 35 sheets were read: 140 captures, 4 per sheet, from acid.png to piano_roll_tout_voir.png. No repo file was modified.
Unreadable: only cut_bout_landscape.png, too small on the sheet to judge its details.
The screenshots folder holds 277 files; only the 140 on the rootA sheets were reviewed.
Some captures are component crops, so the app mode (Simple or Pro) is not always visible. The entries about units are worded with that doubt.

Defects, most severe first

D01 · grave · Effets de la piste (mixer_effects.png)
- Acceptance: "Sur l'écran Effets de la piste, carte Réverbe et écho, je vois un seul curseur « Temps » sous Écho, entier, et la suite de la carte (Retour…) n'est pas coupée."
- Problem: two slider tracks with 4 thumbs overlap at the bottom of the card, which cuts them off (confirmed on a zoom of the original). This looks like a fixed height around content (principle 16).
- Model: the Taille, Amorti and Largeur sliders above it, one track and one thumb each.

D02 · grave · Bibliothèque, offre de style (library_style_offer.png)
- Acceptance: "Sur l'écran Bibliothèque de sons, carte « Les vrais sons du style », je lis des noms en français (Bois, Voix ad-lib…) et jamais INSTRUMENT_BOIS ni VOIX_ADLIB."
- Problem: raw internal identifiers are shown to the user.
- Model: the pack names in the same screen ("Bruitages : maison et objets", "Rétro techno").

D03 · grave · Remix, menu d'une case (live_remix_menu.png)
- Acceptance: "Sur la feuille « Boys · brique B », le bouton principal « Mettre dans la case » est orange comme les autres actions principales."
- Problem: the main action is filled green. Green is reserved for playing/success (principle 15).
- Model: the orange "Tout compléter" and "Bibliothèque de sons" buttons; the orange "Sur le pad vide A16" in padlive_take.png.

D04 · grave · Partager / Fichier final (mixer_export.png, masterpro_file.png)
- Acceptance: "Sur l'écran Autres fichiers, les choix retenus (Le morceau entier, Court (3 s), FLAC, 96 kHz, 16 bits…) et le bouton « Créer le fichier du morceau » sont orange, pas verts."
- Problem: selected chips and the main button are green. The card borders are green too.
- Model: the orange selected chips in masterpro_panel.png ("−0,5 dBTP", "120 Hz") and in padlive_share.png ("M4A · pour partager").

D05 · grave · Notes, piano roll en sélection (piano_roll_clipboard.png, piano_roll_select.png)
- Acceptance: "Dans l'éditeur de notes en mode Sélectionner, les notes choisies sont orange vif (ou bordées), pas vertes."
- Problem: selected notes, the measure "1" strip and the force bars turn green.
- Model: piano_roll.png, where active notes are orange.

D06 · grave · Effets (effects_styles, effects_vibe, acid_effects, effects_scenes, live_fx, live_fx_lock)
- Acceptance: "Sur l'écran Effets, le style, l'ambiance, la scène ou la piste choisis sont orange, comme « Dubstep » ou « Filtre DJ »."
- Problem: chosen items are filled green in several screens:
  - "★ Lead qui crie", "Petite pièce" and "Sans effet";
  - the scene chips "B · Groove" and "Tout";
  - the track chip "Synthé" in live_fx;
  - the cells "Freinage", "Sans graves" and "1/16" in live_fx_lock and live_fx_rolls.
- Model: the orange "Dubstep" and "Filtre DJ" chips in the same screens.

D07 · grave · Chaîne d'effets (effects_box, compressor_editor, crazy_effects, mixer_effects, param_eq)
- Acceptance: "Dans chaque chaîne d'effets, la puce de l'effet ouvert a la même couleur partout (orange) et tient sur une ligne : « 1. Compresseur », « 2. Égaliseur », « 1. EQ paramétrique »."
- Problem 1: the open-effect chip is green in some screens, yellow in compressor_editor and purple in crazy_effects.
- Problem 2: the chips wrap with the number alone on the first line ("1. / Compresseur", "3. / Bitcrusher", "1. EQ / paramétrique").
- Model: the single-line chips "4. Chorus" and "2. Phaser".

D08 · moyen · Jaune, troisième accent (automation, mixer, mixer_moves, live_fx_build, live_fx_lock, padlive_challenge_done, bug_chip_banner)
- Acceptance: "Je ne vois aucun bouton ni cadre jaune : « Automatiser un réglage », « Voir les courbes », « Défi suivant », « Drop à la prochaine mesure… », le cadenas actif et « Capturer » sont orange."
- Problem: yellow buttons and yellow card borders add a third accent colour (principle 15).
- Model: the orange "Tout compléter" button.

D09 · moyen · Notes, barre d'outils (piano_roll, piano_roll_clipboard, piano_roll_select, piano_roll_tout_voir)
- Acceptance: "Dans l'éditeur de notes, quand une rangée (Tout voir, Zoom, En rythme 50 %, Remettre en rythme, ▲ octave) dépasse à droite, je vois un fondu et « ↓ n autres » ou une flèche."
- Problem: "Zoo", "En rythme 5", "Remettre en ry" and "▲ o" are cut off with no scroll hint (principle 17).
- Model: "↓ 2 autres" in padlive_home.png and the orange "›" arrow in mixer_moves.png.

D10 · moyen · Puces coupées sans indice (several screens)
- Acceptance: "Toute rangée de puces coupée à droite montre un fondu ou une flèche."
- Problem: same defect as D09 (principle 17) in these screens:
  - library*.png: the 4th family chip;
  - my_sounds_edit.png: "Caisses", "Famille";
  - live_fx_settings.png: "Au temps", "Rembobina";
  - live_fx.png and live_rec.png: "space", "n cassé" cut on the left and "Synt" on the right;
  - harmony_panel, instruments, drum_poly_chance and effects_* (noted earlier).
- Model: the arrow on mixer_moves.png.

D11 · moyen · Grands pads + Effets live (live_pads_full_fx.png)
- Acceptance: "Sur l'écran des pads avec Effets live ouvert, je lis « Nappe en attente » et « Morceau 4 · 8 mes. » en entier."
- Problem: "Nappe en" is cut, and "Morceau 4" wraps so that "8 mes." disappears.
- Model: the "Batterie 2 mes." and "Sub 2 mes." tiles next to them.

D12 · moyen · Pad Live petit écran (padlive_small.png)
- Acceptance: "Sur Pad Live en petit écran, je lis « Fête » dans le choix du kit, et tous les pads ont la même taille de texte."
- Problem: "F..." is truncated, and "Boucle de kick" and "Cri « Go go! »" are in a tiny font while "Clap" and "Laser" are large.
- Model: padlive.png, same pads at normal size.

D13 · moyen · Noms tronqués
- Acceptance: "Je lis les noms en entier (Charley ouvert, Voix · Ma chanson, Mon projet 3)."
- Problem: names are truncated where a neighbour screen shows them in full:
  - all_pads.png: "Charley ..." and "Tom méd...", while drum_poly_chance shows them in full;
  - my_sounds_edit.png and my_sounds_library.png: "Voix · Ma ch..." and "La min...", squeezed by the "À moi" badge;
  - acid_pro_sons.png: "Mon pre..." in the top bar;
  - library_search.png: "Bruitages : maison et ...".
- Model: the matching screens where the full name fits.

D14 · moyen · Lexique « projet » au lieu de « morceau »
- Acceptance: "Je lis « morceau » : « tempo du morceau », « viennent du morceau », « Joindre le morceau », « Importer un morceau (.zip) »."
- Problem: "projet" is used in:
  - padlive_take.png: "au tempo du projet";
  - masterpro_file.png: "Titre, tempo et tonalité viennent du projet";
  - bug_sheet*.png: "Joindre le projet";
  - help_page.png: "Importer un projet (.zip)", next to "Sauvegarder le morceau en .zip".
- Model: the lexicon in DESIGN.md.

D15 · moyen · Anglais / jargon
- Acceptance: "Je ne lis aucun mot anglais ni jargon technique non traduit."
- Problem: English or jargon in these screens:
  - part_sheet.png: "Fill à la fin";
  - masterpro_file.png: "Dither mis en forme";
  - masterpro_panel.png: "look-ahead";
  - padlive_perf.png and padlive_share.png: "Perf gardée", "Partager ma perf", "Ta perf";
  - midi.png: "(MIDI LEARN)";
  - harmony_panel: "Strum", "Arp";
  - acid: "Octave (Down ↓ / Up ↑)";
  - instruments and kit_sheet: GM names (Grand Piano, Harpsichord, Standard, Room…);
  - generate_first: "Powered by Stability AI".
- Model: the other French labels on the same screens.

D16 · moyen · Live Acid (live_acid.png)
- Acceptance: "Le message dit « relance-la depuis la colonne Acid 303 »."
- Problem: the message says "colonne Acide", but the column header reads "Acid 303" (principle 20, same word).
- Model: the column header "Acid 303".

D17 · moyen · Unités techniques possiblement en mode Simple
- Acceptance: "En mode Simple, je ne vois ni Hz, ni dB, ni LUFS."
- Problem (to confirm against the mode):
  - padlive_filter.png: "Passe-haut 583 Hz · résonance 69 %" on Pad Live, an entry-level screen;
  - export_report: "LUFS intégrés · dBTP";
  - automation: "−12,0 dB";
  - effects_box: "5,2 kHz";
  - mixer.png: fader values "−8,2" and "+0,0" with no word.
- Model: the "Filtre grave ↔ aigu" chip on the same Pad Live screen.

D18 · moyen · « mes. » seul à la ligne
- Acceptance: "Je lis « Break après 4 mesures » sur une ligne, et « 1 mesure / 2 mesures / 4 mesures » écrits pareil."
- Problem:
  - part_sheet.png: "Break après · 4 / mes." and "Montée avant · 4 / mes." wrap;
  - pad_sound.png: "Capturer tout le morceau : 1 mesure · 2 mes. / 4 mes.", where "4 mes." drops to its own line and the units are mixed;
  - live_pads.png and padlive_sound.png: "1 mes." (grammar: it should read "1 mesure").
- Model: the single-line chips "Fondu d'entrée" and "Fondu de sortie".

D19 · moyen · Liens texte au lieu de boutons (principle 12/14)
- Acceptance: "Chaque action a une forme de bouton comme ses voisins."
- Problem: actions shown as bare orange text:
  - part_sheet.png: "Ce qui joue · Monter · Descendre · Dupliquer · Insérer après · Retirer";
  - pad_sound.png: "Dossier", ".zip", "1 mesure", "Régler le son…", "Revenir au son Caisse";
  - library_queue.png: "Voir ses sons" and "Supprimer", next to outlined "Télécharger" buttons;
  - masterpro_panel.png: "Retirer", next to "Changer la référence";
  - my_sounds_edit.png: "Supprimer" and "Annuler", next to "Enregistrer";
  - midi.png: "Connecter" and "Déconnecter".
- Model: the outlined "Télécharger" and "Mettre à jour" buttons in the same list.

D20 · moyen · Découpe, tuiles des bouts (cut_screen.png, cut_screen_magnifier.png)
- Acceptance: "Sur l'écran Découper, les tuiles 4 à 6 ne passent pas sous la rangée Phrases / Au temps, ou un fondu montre la suite."
- Problem: the tiles are clipped with no scroll hint.
- Model: the hint in padlive_home.

D21 · léger · Barres de progression
- Acceptance: "Une barre de progression a toujours la même couleur et se lit (31 % = un tiers rempli)."
- Problem:
  - learn_video_sheet_running and mixer_export: green bar;
  - padlive_share and generate_first: orange bar split into two segments;
  - generate_result and latency_running: green + orange;
  - generate_first: 31 % looks almost full.
- Model: one single colour for all progress bars.

D22 · léger · Cartes « nouveau » vertes (library*.png)
- Acceptance: "La carte « Nouveaux sons » et son badge ne sont pas verts (rien ne joue)."
- Problem: green border, green number badge and "Nouvelle version : plus de sons" in green.
- Model: the orange-bordered card "Téléchargement de la bibliothèque" in library_queue.png.

D23 · léger · Texte rouge d'information (live_cell_recording.png, live_notes.png)
- Acceptance: "La consigne « Tes notes vont dans la case… » est en gris clair comme les autres consignes."
- Problem: the instruction is in red/salmon, which reads as an error.
- Model: the grey hint "Touche un son pour l'écouter…".

D24 · léger · Typographie française (padlive*.png, live_pads_starter.png)
- Acceptance: "Je lis « Go go go ! » et « Go ! » avec une espace avant le point d'exclamation."
- Problem: "Cri « Go go! »" and "« Go! »" have no space before "!".
- Model: "Bravo ! 5 sur 6" in padlive_challenge_done.png.

D25 · léger · Divers petits défauts
- live_rec_done.png: "Morceau écrit : 7 parties, 3 réglages" is fine, but bug_chip_banner uses "Envoyer" instead of "Partager".
- padlive_challenge_done.png: "Bravo ! 5 sur 6" next to "Ton record : 3 sur 3" is confusing (stars vs hits).
- library_shelf_techno.png: two different sounds are both named "Kick 15".
- pad_sheet.png: "Place du pad G 20" is a cryptic value.
- folded_cards: lowercase chips ("s'arrêter", "recommencer").
- audio_tracks: "Arrêter et / garder" wraps next to "Annuler".
- background: step 3 has no "fait" / "à faire" state.
- latency_failed: raw "SilentInput, niveau 0,0000…" text.

Seen and not a defect: the BenStudio branding, the German captures (masterpro_*_de), the "↓ 2 autres" hint on padlive_home and the "›" arrow on mixer_moves (good examples), and the cards cut at the bottom of crops.
