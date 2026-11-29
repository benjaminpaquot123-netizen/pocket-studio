# Lecture du tour tuto-0.22.1, série 3 (lotV)

- Code testé : 40329fc8d (fusion de b77b0d6dd eq/tuto-fix-0.22.1 et d71fbc2f eq/banc-tuto-0.22.1), d'après `code-teste.tsv` et les 6 rapports.
- Lot : lotV, 6 sièges, chacun joué par un sous-agent neuf, départ le 2026-11-29 à 14 h 03.
- Selftest : 360 verts, 0 rouge, 0 en quarantaine, 131 sautés. `selftest-code.txt` = 94a8f461bb9d : c'est l'empreinte du banc (arbre des fichiers hors `docs/`, `scripts/bench/tampon.sh` code_of), recalculée identique sur 40329fc8d ; ce n'est pas un numéro de commit.
- `incidents-lot.tsv` : vide (en-tête seul).

## Sièges

| Série | Profil | Langue/appareil/police | Bravo (vu sur image ?) | Gestes | Chapitres hésités | Chapitres bloqués |
|---|---|---|---|---|---|---|
| a | simple techno | pl / phone411 / 100 % | oui (image 182 : trophée « Kurs skończony: brawo! ») | 182 | 3, 4, 6 | aucun |
| b | simple techno | tr / phone / 200 % | oui (image 200 : « Bravo, parçan bitti! », trophée) | 200 | 3, 5, 11 | aucun |
| c | simple techno | id / phone360 / 130 % | oui (image 187 : « Bagus, lagumu sudah jadi! », trophée) | 186 | 2, 4, 9, 11 | aucun |
| d | pro techno | ja / phone / 100 % | oui (image 262 : « チュートリアル完了：おめでとう！ ») | 262 | 1, 6, 11, 13 | aucun |
| e | pro techno | de / tablet8 / 130 % | non (arrêt écran 267 « Fast fertig! ») | 266 | 9, 14 | 5, 16 |
| f | pro house (17 ch.) | ko / phone411 / 100 % | non (arrêt écran 288) | 289 | 4, 6, 10, 12, 13, 14 | 17 |

Bravo : simple 3/3, pro 1/3. L'oracle (`mesures.json`) colle aux images : « reussie » pour a, b, c, d, « partielle » pour e et f.

## Défauts uniques

| # | Défaut | Sièges | Gravité | App/banc | Phrase vue par l'utilisateur | Connu ? |
|---|---|---|---|---|---|---|
| 1 | Partager depuis la barre Pro ou le bouton du haut : export, puis retour au Mix sans choix d'appli | e, f | bloquant | app | « Je touche Partager, ça prépare, puis rien ne s'ouvre pour l'envoyer. » | T19 |
| 2 | Ch5 pro : « Copier sur les mesures suivantes » laisse la basse à 1/1 ; « Montre-moi » montre 1/8 puis revient | e | bloquant | app | « J'ai copié trois fois, le compteur reste à 1/1. » | T21 (aggravé) |
| 3 | Ch11 : liste « + partie » qui se décale ou remonte, mauvaise partie ajoutée, Annuler obligatoire | b, c, d | grave | app | « J'ai touché Drop, il a ajouté Groove. » | T3 |
| 4 | « Suivant » saute des étapes ou passe au chapitre suivant sans le dire (e : « noch 6 Schritte » à la fin ; f : ch10 resté 4/5) | e, f | grave | app | « On me dit à la fin qu'il manque 6 étapes, je ne les ai jamais vues. » | T12 (proche) |
| 5 | Grille qui saute ou dérive (piano roll ch6/ch7, grille ch4 d'environ 71 px) | d, f | grave | app | « La grille bouge sous mon doigt, je pose la note à côté. » | T8 |
| 6 | Ch13 : zone de courbe sous le panneau ; « Montre-moi » joue sans dessiner | d, e | grave | app | « Je ne vois pas où tracer la courbe. » | non |
| 7 | Ch9 : carte cachée ou coupée par le panneau | b, c | grave | app | « Je ne vois pas la carte dont on me parle. » | T9 |
| 8 | Ch6 : accord (Stab) validé après 4 notes sur 6 | e | grave | app | « Validé alors qu'il manque des notes. » | S2-3 |
| 9 | « Je le fais » ne mène qu'au Drop, pas au Drop 2 | f | grave | app | « Il n'y a pas de bouton Drop 2. » | S2-5 |
| 10 | Étiquette « Clap ✓ · Accords : règle ici », mais le curseur règle encore le clap (house) | f | grave | app | « Je règle les accords, c'est le clap qui change. » | S2-4 |
| 11 | Consigne de position fausse : « note du bas » contre anneau en haut (a ch6) ; « boucle 1 mesure » contre 4 mesures (d ch13) | a, d | grave | app | « On me dit la note du bas, l'anneau est en haut. » | S2-6 |
| 12 | Faux « Tu as passé l'exemple sans l'écouter » au ch1 | d, f | mineur | app | « On me reproche d'avoir sauté l'exemple, je ne l'ai pas sauté. » | T1 |
| 13 | Textes coupés : consigne en « … » à chaque étape, étiquettes de pads, « + A · Groove », « Eğitimi kapat », cédilles rognées, « BaşarıldıSonraki » collé | b, c, d | mineur | app | « Je dois toucher Lire la suite à chaque étape. » | T2 |
| 14 | Doux / Lembut / Miękki : appui long non dit, un toucher efface le coup | a | mineur | app | « J'ai touché Doux, mon coup a disparu. » | T6 |
| 15 | Jargon jamais expliqué (BPM tard, hi-hat, offbeat, noire, Build-up) | a | mineur | app | « C'est quoi un offbeat ? » | T7 |
| 16 | Carte du kit à la place des définitions | a | mineur | app | « On me montre des cartes, pas ce que veulent dire les mots. » | T15 |
| 17 | Anglicismes : Clap, Drop, Break, Roll, Velocity, Riff, Reverb, Groove | a, b, c | mineur | app | « Pourquoi ces mots en anglais ? » | T18 |
| 18 | Noms incohérents (ランブル/うなり, スタブ/リフ contre コード/メロディ) ; Acid 303 jamais présentée | d | mineur | app | « Ce n'est pas le nom de la piste à l'écran. » | T17 |
| 19 | Phrygien appelé « 1 accord » | d, e | mineur | app | « Phrygien, c'est un accord ? » | T13 |
| 20 | Mots techniques faux (ダート, ポンプ, 더트, 큰북, 북 테두리, 서브 순수, 707 림, tutoiement mélangé) | d, f | mineur | app | « Cette traduction ne veut rien dire. » | T28 |
| 21 | Renvoi à « Fais-moi un morceau » qui n'existe pas sous ce nom | d | mineur | app | « Je ne trouve pas ce bouton. » | T30 |
| 22 | En-tête « Intro mesure 1/128 » figé dans une autre partie | b, e | mineur | app | « Je suis dans le Build-up, ça dit Intro. » | T31 |
| 23 | « Niveau » contre « Volume… LUFS » ; « −8 LUFS au plus fort » contre « intégré » | a, e | mineur | app | « Ce n'est pas le même mot qu'à l'écran. » | T32 (proche) |
| 24 | Ch2 : grille cachée jusqu'à « Je le fais » ; consigne cachée derrière « Lire la suite », grille hors écran | b, c | mineur | app | « Où sont les cases ? » | T38 |
| 25 | Mauvaise case : croix rouge seule, le panneau ne dit rien ; coup en trop expliqué seulement dans l'en-tête coupé | c | mineur | app | « Pourquoi c'est rouge ? » | non |
| 26 | Panneau qui couvre des réglages : tempo sur la consigne (a ch1), boutons « + C » (f ch12), effets de basse (f ch6), bas de l'export (f), batterie dans le son Plaits (d ch7) | a, d, f | mineur | app | « Le panneau cache ce qu'il faut toucher. » | T34 (proche) |
| 27 | Feuille d'export : champ « Nom du morceau » écrasé sous M4A ; trois boutons Partager à la fois ; Bravo visible derrière la feuille | c, d | mineur | app | « Je ne vois pas où taper le nom. » | non |
| 28 | Pas de « Chapitre réussi » aux ch5 et ch14 ; « Réussi » cache le titre (d ch13) ; vide dans le panneau de fin (d ch9) | d, e | mineur | app | « Je ne sais pas si le chapitre est fini. » | non |
| 29 | Pad réglé non nommé ; deux boutons de copie ; boutons déplacés en fin d'étape | b | mineur | app | « Lequel des deux Copier ? » | non |
| 30 | Notes d'environ 10 px au ch6, mesure 4 | a | mineur | app | « Les notes sont minuscules. » | T4 (proche) |
| 31 | Fautes de langue (pl : « 5 karty », « zapisz 4 nuty » ; de : « warten auf deine » ; swing confus en ko) | a, e, f | mineur | app | « Il y a des fautes. » | non |

## Compte

- 31 défauts uniques : 2 bloquants (n° 1 chez e et f, n° 2 chez e ; 3 sièges bloqués en tout), 9 graves, 20 mineurs.
- Tous dans l'appli. Les problèmes du banc sont à part (Incidents du banc).
- Bravo : simple 3/3, pro 1/3 (d seul).

## Défauts connus

- T1 : encore là (d écran 6, f écran 6 : faux reproche d'exemple sauté).
- T2 : encore là (b #68 « … » presque partout ; c pads « Drum bas st… » à 130 % ; d ベロシティ, « + A · グルーヴ »).
- T3 : encore là (b #151-154, c #137-142 et #158, d écrans 185-206).
- T4 : encore là sous une autre forme (a #90 : notes d'environ 10 px) ; aucune note hors écran signalée.
- T5 : corrigé en simple, d'après b (compteurs « Dokunulacak N » justes) ; non revu en pro.
- T6 : encore là (a #41, toucher « Miękki ») ; chez c l'appui long « Lembut » a marché.
- T7 : encore là (a : BPM tard, hi-hat, offbeat, noire, Build-up).
- T8 : encore là (d écrans 113-133, f ch4 environ 71 px).
- T9 : encore là (b #132, c #119).
- T10, T11 : non revus dans ce code (c ch14 : deux glissés suffisent, aucun glissé ignoré).
- T12 : encore là, de façon voisine (e #102 et écran 246, f #185).
- T13 : encore là (d, e : phrygien = accord).
- T14 : non revu dans ce code.
- T15 : encore là (a #5).
- T16 : non revu tel quel ; à rapprocher de S2-6 (a #84).
- T17 : encore là (d : noms de pistes incohérents, Acid 303 jamais créée).
- T18 : encore là (a, b, c).
- T19 : encore là (e #237, #240, #265 ; f #271, #274, #287). Voir la section T19.
- T20 : non revu dans ce code.
- T21 : encore là et aggravé en bloquant (e #95, 96, 100, 101, 258, 259).
- T22 : non revu dans ce code.
- T23 : non revu dans ce code.
- T24 : non revu dans ce code (c à 130 % ne signale pas BPM ni Remplir cachés).
- T25 : non revu dans ce code.
- T26 : non revu dans ce code.
- T27 : non revu dans ce code.
- T28 : encore là (d ダート, ポンプ ; f 더트, 큰북, 서브 순수).
- T29 : corrigé (b et c montrent 132 BPM ; f est en house à 122, ce qui est voulu).
- T30 : encore là (d : « 曲を作って »).
- T31 : encore là (b #176, e en-tête « Intro Takt 1/128 »).
- T32 : encore là, de façon voisine (a #178 « Poziom » contre « Głośność… LUFS »).
- T33 : non revu dans ce code.
- T34 : non revu tel quel ; panneaux qui couvrent des réglages (n° 26).
- T35 : non revu dans ce code.
- T36 : corrigé (e « Kapitel 16/16 », f « 17/17장 » sur les images 239 et 273).
- T37 : non revu dans ce code (les « Je le fais » vus font l'action ou ouvrent le bon écran ; f #233 est S2-5).
- T38 : encore là (b ch2 : grille cachée jusqu'à « Ben yaparım »).
- S2-1 : corrigé d'après f (« rien défait » après « Je le fais » au ch7) ; non revu chez e ni d.
- S2-2 : non revu dans ce code.
- S2-3 : encore là (e #112-113 : Stab validé avec 4 notes sur 6).
- S2-4 : encore là (f #245-249, ch14 house).
- S2-5 : encore là (f #233).
- S2-6 : encore là (a #84 au ch6 ; d ch13 « ループ（1小節） » contre « 4 小節 »).

Bilan sur 44 : 4 corrigés (T5 en simple, T29, T36, S2-1 d'après un seul siège), 24 encore là, 16 non revus.

## Défauts neufs

- N1 (n° 6) : ch13, zone de courbe sous le panneau, « Montre-moi » qui joue sans dessiner (d 229-241, e #217-218). Grave.
- N2 (n° 25) : mauvaise case signalée par une croix rouge seule, sans un mot dans le panneau (c #23, #56). Mineur.
- N3 (n° 27) : feuille d'export, champ du nom écrasé sous M4A (c #180), trois boutons Partager, Bravo visible derrière (d). Mineur.
- N4 (n° 28) : fin de chapitre muette aux ch5 et ch14 (e) ; « Réussi » cache le titre (d ch13) ; vide dans le panneau de fin (d ch9). Mineur.
- N5 (n° 29) : panneau du pad sans le nom du pad, deux boutons de copie, boutons qui bougent en fin d'étape (b #41, #82, #148). Mineur.
- N6 (n° 31) : fautes de langue en polonais, allemand, coréen. Mineur.

6 neufs (1 grave, 5 mineurs).

## T19 : partage après export long

- Les 4 partages réussis (a, b, c, d) sont entrés par « Je le fais » du tuto (a #177, b #194, d #256) ou par l'onglet Simple « Envoyer » (c #179). Chaque fois : share_go, export, ligne « PARTAGE », share_bilan, Bravo.
- Les 3 échecs sont entrés par le bouton Partager de la barre Pro (`thumb_share` : e #232 et #239, f #270 et #273) ou par celui du haut (`top_share` : e #264). Après share_go et l'export, retour au Mix avec « ✓ Prêt à partager » (e image 239, f image 273), aucun choix d'appli, ni « PARTAGE » ni share_bilan.
- La durée de l'export n'explique rien : d a eu l'export le plus long (encore « チェック中 » à l'image 259 après 30 s, partage au 2e « attends 30 ») et il a réussi ; e et f ont fini plus vite (f #275 après 12 s) et ont échoué. L'hypothèse « export long » de la série 2 est contredite.
- L'écran est le même : l'empreinte de share_sheet est identique par thumb_share et par « Je le fais » (e 3779eba9e4 à #240 et #243 ; f 135ac23878 à #274 et #289). Seul le chemin d'entrée change. e a ouvert la feuille par « Bring mich hin » (#242) puis fait retour sans Teilen ; f l'a ouverte par 「직접 할게요」 au tout dernier geste (#288-289). Ce chemin n'a donc pas été essayé jusqu'au bout chez e et f.
- Le banc capte tout partage remis à Android, quel que soit le chemin (`HumanTester.kt`, `keepShared` écrit « #N PARTAGE »).
- Verdict : défaut de l'appli lié au chemin d'entrée (barre Pro ou bouton du haut), pas à la durée de l'export. Non prouvé par un test sans banc : à confirmer par un test unitaire qui ouvre la feuille par `actions.share` (TopBar `top_share`, ThumbBar `thumb_share`) et vérifie que l'intention de partage part après l'export.

## Incidents du banc

- B1 : (retiré) l'écart 94a8f461bb9d / 40329fc8d n'en est pas un : 94a8f461bb9d est l'empreinte des fichiers hors `docs/` (code_of de `tampon.sh`), recalculée identique sur 40329fc8d. Le selftest a bien tourné sur le code testé.
- B2 : l'oracle est juste ici : « reussie » seulement avec Bravo (a, b, c, d), « partielle » sans Bravo (e, f).
- B3 : pas d'appui long au banc (f #211-214), contourné par « 롤 ».
- B4 : des sièges ont utilisé des outils hors human-act (ls, cat, head, /tmp) : a, c, d, e, f. Pas d'effet visible sur les verdicts, mais c'est hors règle.
- B5 : l'export du banc n'est pas représentatif en taille ni en durée (quelques secondes à environ 40 s) ; il ne permet pas de juger un « export long » réel.
- B6 : e #210, geste mal écrit et refusé par le banc ; sans suite.

## Relecture à l'aveugle

(à venir)
