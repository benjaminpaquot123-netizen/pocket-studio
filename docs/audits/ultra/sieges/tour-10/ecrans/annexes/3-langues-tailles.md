Revue écrans i18n + tailles : 103 captures lues sur 25 planches (88 i18n/, 15 sizes/), et j'ai zoomé les originaux en cas de doute. Langues présentes : ar, de, en, hi, ja, nl, pseudo, pseudo-rtl. Aucune capture en russe (ru) n'existe. Je n'ai rien modifié.

Défauts, du plus grave au plus léger :

1. D1 · moyen · Morceau (Session), liste des parties. Captures : app/screenshots/i18n/{en,de,nl,hi,ja,pseudo-rtl}_session.png.
   Phrase d'acceptation : « Sur Morceau en allemand, je lis "A · Intro × 2 · 2 Takte · spielt" en entier dans la ligne, sans mot collé ni coupé au bord bas. »
   Problème : le mot d'état passe à la ligne et se retrouve écrasé ou coupé par le bas de la ligne. Il est collé au bord et la ligne a une hauteur fixe autour du texte (principe 16). C'est le cas de « playing », « spielt », « danach », « speelt », « hierna », du « है » en hindi et du « 中 » de 再生中 en japonais. En arabe, ça tient sur une ligne.

2. D3 · moyen · Live (grille), en-tête de colonne. Captures : i18n/{ar,de,hi,ja,pseudo-rtl}_live_fx.png.
   Phrase : « Sur Live en allemand, la colonne de droite porte un nom allemand, pas "Chanson". »
   Problème : « Chanson » reste en français alors que les colonnes voisines sont traduites (Vocals, वोकल्स, ボーカル…).

3. D2 · moyen · Bandeau de lecture. Captures : i18n/en_play_strip.png et nl_play_strip.png.
   Phrase : « Sur le bandeau de lecture en anglais, je lis "Solo on Drums", jamais "Batterie". »
   Problème : on voit « Solo on Batterie, Acid 303 » et « Solo aan op Batterie », alors que la même piste s'appelle « Drums » ailleurs.

4. D5 · moyen · Rythme, noms des pads. Capture : i18n/hi_rhythm.png.
   Phrase : « Sur Rythme en hindi, les noms des pads sont en hindi comme en arabe et en japonais. »
   Problème : les 14 noms (Kick 2, Snare, Clap, Hi-hat, Open hi-hat, Low/Mid/High tom, Rim, Cowbell, Cymbal, Shaker, Conga, Zap) sont restés en anglais, alors que ar, ja et nl les traduisent. Le pad « Kick de ma voix » est en français dans toutes les langues, mais c'est peut-être un pad de démo ou d'utilisateur.

5. D4 · moyen · Pad Live, puce du son. Captures : i18n/en_live_pads.png et nl_live_pads.png.
   Phrase : « Sur Pad Live en anglais, la puce du son lit "1. Imported kick". »
   Problème : on lit « 1. Kick importé » en français. Les pads « Basse Da Funk » et « Voix refrain » sont aussi en français, mais c'est peut-être le contenu de la démo.

6. S1 · moyen · Pad Live en petite largeur. Capture : sizes/compact_padlive.png (à comparer avec medium_padlive.png).
   Phrase : « Sur Pad Live en petit écran, je lis "Pack : Fête" et "Défi" en entier. »
   Problème : le choix du pack est tronqué en « F… ». Le bouton Défi perd son texte et ne garde que l'étoile. En taille moyenne, les deux sont lisibles.

7. S2 · moyen · Pad Live et Live en très grand écran. Captures : sizes/xlarge_padlive.png et xlarge_live.png (à comparer avec medium).
   Phrase : « Sur Pad Live en très grand écran, le panneau de droite remplit sa hauteur, et "Tout couper" a la taille de ses voisins. »
   Problème : environ 70 % du panneau de droite est vide sous les effets. « Tout couper » est un petit bloc sur deux lignes, plus étroit que « Enregistrer ce que je joue » et « Plus » à côté (principe 11). Les noms de pads restent minuscules sur des pads géants. En xlarge_live, le panneau de pads tient dans un coin et le reste de l'écran est vide.

8. S3 · léger · Pad Live en petite largeur. Capture : sizes/compact_padlive.png.
   Phrase : « Sur Pad Live en petit écran, il n'y a pas de grand vide entre les pads et les effets live. »
   Problème : il y a un gros trou vide d'environ 150 px entre la grille et « EFFETS LIVE ». Les boutons du bas (Tout couper sur deux lignes, Enregistrer, Plus) n'ont pas la même hauteur.

9. D6 · léger · Rythme. Capture : i18n/ja_rhythm.png.
   Phrase : « Sur Rythme en japonais, "オープンハイハット" a la même taille de texte que ses voisins. »
   Problème : le texte est réduit automatiquement à une police minuscule (principe 11).

10. D7 · léger · Rangée d'onglets du haut quand le guide est ouvert. Captures : i18n/ja_guide_card.png et ja_guide_panel.png.
    Phrase : « En japonais, l'onglet "ループ" est entier et ne passe pas sous l'icône plein écran. »
    Problème : la puce est coupée à droite. En de et en en, tout tient.

11. D9 · léger · Live, bouton Tout arrêter. Captures : i18n/ja_live_fx.png, de_live_fx.png et pseudo-rtl_live_fx.png.
    Phrase : « Sur Live en japonais, je lis "■ 全部" sur une seule ligne. »
    Problème : le texte se coupe en « ■全 / 部 ». En allemand, « Alles » se met aussi sous le carré, alors que les cases voisines sont sur une ligne.

12. D10 · léger · Pad Live. Captures : i18n/en_live_pads.png et nl_live_pads.png.
    Phrase : « Sur Pad Live en anglais, "From the device" tient sur une ligne comme "Generate" à côté. »
    Problème : le bouton passe sur deux lignes et l'icône serre le texte, alors que son voisin tient sur une ligne.

13. D11 · léger · Rangées de puces qui défilent de côté. Captures : i18n/en_piano_roll.png (« 1/8 », « In time 50% 100 »), nl_piano_roll.png (« In de maat », « Zoom » poussé hors de l'écran), en/nl_live_pads.png (« Restarts every »), de_rhythm.png (« Tonhöhe ») et les rangées de pistes de *_live_fx.
    Phrase : « Quand une rangée de puces continue hors de l'écran, je vois un fondu au bord ou "↓ n autres". »
    Problème : la dernière puce est coupée net au bord, sans fondu ni signe qu'il y a une suite (principe 17).

14. D12 · léger · Rythme. Capture : i18n/nl_rhythm.png.
    Phrase : « Sur Rythme en néerlandais, "Deze pad herhaalt over" et son réglage restent sur la même ligne, comme en anglais. »
    Problème : le réglage descend sur sa propre ligne et « Alle pads » passe sous l'en-tête. La mise en page n'est plus la même qu'en anglais.

15. D13 · léger · En-tête du guide (la barre, pas le contenu du tuto). Captures : i18n/de_guide*.png.
    Phrase : « En allemand, la ligne "Guide · Die Kick…" garde sa puce alignée sur la première ligne. »
    Problème : le titre passe sur deux lignes et la puce se décale.

16. R1 · léger · Mixage simple en arabe. Capture : i18n/ar_simple_mix.png.
    Phrase : « Sur Mixage en arabe, je lis "المخرج" en entier, sans qu'il soit caché par la languette orange. »
    Problème : la tranche de sortie est en partie cachée sous le chevron orange qui indique le défilement.

17. D8 · léger (à trancher) · Barre du bas. Captures : i18n/hi_*.png et ja_*.png.
    Phrase : « En hindi, l'onglet Live est traduit comme en arabe (المباشر), ou reste "Live" partout par choix noté. »
    Problème : « Live » reste en anglais en hindi et en japonais, alors que l'arabe le traduit. On le voit aussi dans les réglages hindi : « Live में… ».

18. P1 · léger (pseudo seulement) · Rythme. Capture : i18n/pseudo-rtl_rhythm.png.
    Problème : les noms des pads sont tronqués en « [··· ». Je n'ai pas vu ce problème en de ni en nl.

Ce qui est bon :
- RTL arabe : le miroir est correct. La flèche retour est en haut à droite, les chevrons et interrupteurs sont inversés, le texte est aligné à droite. La grille de pas et la ligne de temps restent de gauche à droite, ce qui est acceptable pour le temps musical.
- pseudo-rtl (settings, welcome, mixer) : texte aligné à droite, rien de grave.
- pseudo (guide, language_list, live_fx, mixer, rhythm, session, settings, welcome) : les textes allongés passent à la ligne proprement, rien n'est coupé au-delà des cas notés.
- sizes cut_structure (compact, medium, large, xlarge) et compact_live : la mise en page s'adapte sans casse visible.
- en_top_bar et nl_top_bar : le titre tronqué « Da F… » et « Saved » qui disparaît en largeur étroite semblent voulus.
