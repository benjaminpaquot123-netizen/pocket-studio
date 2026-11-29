# Lecture du tour tuto-0.22.1, série 3 (lotV)

- Code testé : 40329fc8d (fusion de b77b0d6dd eq/tuto-fix-0.22.1 et d71fbc2f eq/banc-tuto-0.22.1), d'après `code-teste.tsv` et les 6 rapports.
- Lot : lotV, 6 sièges, chacun joué par un sous-agent neuf, départ le 2026-11-29 à 14 h 03.
- Selftest : 360 verts, 0 rouge, 0 en quarantaine, 131 sautés. `selftest-code.txt` = 94a8f461bb9d : c'est l'empreinte du banc (arbre des fichiers hors `docs/`, `scripts/bench/tampon.sh` code_of), recalculée identique sur 40329fc8d ; ce n'est pas un numéro de commit.
- `incidents-lot.tsv` : vide (en-tête seul).

## Sièges

| Série | Profil | Langue/appareil/police | Bravo (vu sur image ?) | Gestes (mesures.json) | Chapitres hésités | Chapitres bloqués |
|---|---|---|---|---|---|---|
| a | simple techno | pl / phone411 / 100 % | oui (image 182 : trophée « Kurs skończony: brawo! ») | 166 | 3, 4, 6 | aucun |
| b | simple techno | tr / phone / 200 % | oui (image 200 : « Bravo, parçan bitti! », trophée) | 184 | 3, 5, 11 | aucun |
| c | simple techno | id / phone360 / 130 % | oui (image 187 : « Bagus, lagumu sudah jadi! », trophée) | 180 | 2, 4, 9, 11 | aucun |
| d | pro techno | ja / phone / 100 % | oui (image 262 : « チュートリアル完了：おめでとう！ ») | 245 | 1, 6, 11, 13 | aucun |
| e | pro techno | de / tablet8 / 130 % | non (arrêt écran 267, « Kapitel 16/16 · Schritt 2/2 » ; « Fast fertig! » aux écrans 246-248) | 249 | 9, 14 | 5, 16 |
| f | pro house (17 ch.) | ko / phone411 / 100 % | non (arrêt écran 288) | 281 | 4, 6, 10, 12, 13, 14 | 17 |

Le numéro d'écran du Bravo (182, 200, 187, 262) compte les images, pas les gestes. Bravo : simple 3/3, pro 1/3. L'oracle (`mesures.json`) colle aux images : « reussie » pour a, b, c, d, « partielle » pour e et f.

## Défauts uniques

| # | Défaut | Sièges | Gravité | App/banc | Phrase vue par l'utilisateur | Connu ? |
|---|---|---|---|---|---|---|
| 1 | Partager depuis la barre Pro ou le bouton du haut : export, puis retour au Mix avec « Enregistré dans Musique › BenStudio », sans choix d'appli (6 essais) | e, f | bloquant | app | « Je touche Partager, ça prépare, puis rien ne s'ouvre pour l'envoyer. » | T19 |
| 2 | Ch5 pro : « Copier sur les mesures suivantes » laisse la basse à 1/1 ; « Montre-moi » montre 1/8 puis revient | e | bloquant | app | « J'ai copié trois fois, le compteur reste à 1/1. » | T21 (aggravé chez e ; non reproduit chez d, qui a fait la même copie au ch5 pro, « 次の小節にコピー » #91 et #94, validée à #95 : dépend de l'état) |
| 3 | Ch11 : liste « + partie » qui se décale ou remonte, mauvaise partie ajoutée, Annuler obligatoire | b, c, d | grave | app | « J'ai touché Drop, il a ajouté Groove. » | T3 |
| 4 | « Suivant » saute une étape non faite : e est prévenu au 1er appui (#102, « Dieser Schritt ist noch nicht erledigt ») mais n'apprend qu'à la fin qu'il manque 6 étapes (écran 246) ; f passe du ch10 resté à 4/5 au ch11 sans aucun mot (#185) | e, f | grave | app | « On me dit à la fin qu'il manque 6 étapes ; je croyais les avoir passées pour de bon. » | non |
| 5 | Grille qui saute ou dérive (piano roll ch6/ch7, grille ch4 d'environ 71 px) | d, f | grave | app | « La grille bouge sous mon doigt, je pose la note à côté. » | T8 |
| 6 | Ch13 : zone de courbe sous le panneau ; « Montre-moi » joue sans dessiner | d, e | grave | app | « Je ne vois pas où tracer la courbe. » | non |
| 7 | Ch9 : carte cachée ou coupée par le panneau | b, c | grave | app | « Je ne vois pas la carte dont on me parle. » | T9 |
| 8 | Ch6 : accord (Stab) validé après 4 notes sur 6 | e | grave | app | « Validé alors qu'il manque des notes. » | U7 |
| 9 | « Je le fais » ne mène qu'au Drop, pas au Drop 2 | f | grave | app | « Il n'y a pas de bouton Drop 2. » | U24 |
| 10 | Étiquette « Clap ✓ · Accords : règle ici », mais le curseur règle encore le clap (house) | f | grave | app | « Je règle les accords, c'est le clap qui change. » | U23 |
| 11 | Consigne de position fausse : « note du bas » contre anneau en haut (a ch6) ; « boucle 1 mesure » contre 4 mesures (d ch13) | a, d | grave | app | « On me dit la note du bas, l'anneau est en haut. » | U27 |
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
| 26 | Panneau qui couvre des réglages : tempo sur la consigne (a ch1), boutons « + C » (f ch12), effets de basse (f ch6), bas de l'export (f) | a, f | mineur | app | « Le panneau cache ce qu'il faut toucher. » | T34 (proche) |
| 27 | Feuille d'export : champ « Nom du morceau » écrasé sous M4A ; trois boutons Partager à la fois ; Bravo visible derrière la feuille | c, d | mineur | app | « Je ne vois pas où taper le nom. » | non |
| 28 | Pas de « Chapitre réussi » aux ch5 et ch14 ; « Réussi » cache le titre (d ch13) ; vide dans le panneau de fin (d ch9) | d, e | mineur | app | « Je ne sais pas si le chapitre est fini. » | non |
| 29 | Pad réglé non nommé ; deux boutons de copie ; boutons déplacés en fin d'étape | b | mineur | app | « Lequel des deux Copier ? » | non |
| 30 | Notes d'environ 10 px au ch6, mesure 4 | a | mineur | app | « Les notes sont minuscules. » | T4 (proche) |
| 31 | Fautes de langue (pl : « 5 karty », « zapisz 4 nuty » ; de : « warten auf deine » ; swing confus en ko) | a, e, f | mineur | app | « Il y a des fautes. » | non |
| 32 | Ch7 : boutons de batterie (キック, アナログキック, スネア, ハイハット) dans le réglage du son de la mélodie Plaits | d | mineur | app | « Pourquoi des boutons de batterie dans le son de la mélodie ? » | non |
| 33 | Bouton « 공유 » du Mix sans effet : la route et l'empreinte ne changent pas (#287, écran 288) | f | mineur | app | « Je touche Partager dans le Mix, il ne se passe rien. » | non (voisin de T19) |

## Compte

- 33 défauts uniques : 2 bloquants (n° 1 chez e et f, n° 2 chez e ; 2 sièges bloqués, e et f), 9 graves, 22 mineurs.
- Tous dans l'appli. Les problèmes du banc sont à part (Incidents du banc).
- Bravo : simple 3/3, pro 1/3 (d seul).

## Défauts connus

Liste : T1 à T38 (série 1) et les défauts neufs de la série 2, sous leurs numéros U : U5 (volet « efface les notes »), U6 (volet « fausses notes validées »), U7, U21, U22, U23, U24, U27.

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
- T12 : non revu dans ce code (le saut d'étape de e et f est un défaut neuf, n° 4).
- T13 : encore là (d, e : phrygien = accord).
- T14 : non revu dans ce code.
- T15 : encore là (a #5).
- T16 : non revu tel quel ; à rapprocher de U27 (a #84).
- T17 : encore là (d : noms de pistes incohérents, Acid 303 jamais créée).
- T18 : encore là (a, b, c).
- T19 : encore là (e #232, #239, #264 ; f #270, #273, #287). Voir la section T19.
- T20 : non revu dans ce code.
- T21 : encore là, bloquant chez e (#95, 96, 100, 101, 258, 259) ; non reproduit chez d (copie validée à #95).
- T22, T23 : non revus dans ce code.
- T24 : non revu dans ce code (c à 130 % ne signale pas BPM ni Remplir cachés).
- T25, T26, T27 : non revus dans ce code.
- T28 : encore là (d ダート, ポンプ ; f 더트, 큰북, 서브 순수).
- T29 : encore là, devenu voulu et expliqué ; à trancher. Après « Techno 132 BPM », l'en-tête montre toujours « 120 Tempo » sur les 6 sièges (a écrans 4 à 7, et b, c, d, e, f dès l'écran 3) ; a écran 7 l'explique : « Nowy utwór zaczyna od 120 BPM: to ty nadajesz mu tempo stylu. »
- T30 : encore là (d : « 曲を作って »).
- T31 : encore là (b #176, e en-tête « Intro Takt 1/128 »).
- T32 : encore là, de façon voisine (a #178 « Poziom » contre « Głośność… LUFS »).
- T33 : non revu dans ce code.
- T34 : non revu tel quel ; panneaux qui couvrent des réglages (n° 26).
- T35 : non revu dans ce code.
- T36 : corrigé (c « Bab 8/15 » et « Bab 12/15 », écrans 109-110 ; e « Kapitel 8/16 » et « 12/16 », écrans 146-147 ; f « 8/17장 », écrans 149-150).
- T37 : non revu dans ce code (les « Je le fais » vus font l'action ou ouvrent le bon écran ; f #233 relève de U24).
- T38 : encore là (b ch2 : grille cachée jusqu'à « Ben yaparım »).
- U5 (« Je le fais » efface les notes du ch7 pro) : corrigé d'après f (« rien défait ») ; un seul siège.
- U6 (fausses notes validées) : non revu dans ce code.
- U7 (accord validé incomplet) : encore là (e #112-113 : Stab validé avec 4 notes sur 6).
- U21 (ch5 house, consigne contre notes) : non revu ; f a joué le ch5 house et note seulement une « phrase copie/fin embrouillée », sans note fausse décrite.
- U22 (ch11 house, Intro « sans la boucle » qui garde l'Acid 303) : non revu ; f a lu la consigne mais n'a rien dit de l'écoute.
- U23 (ch14 house, « Accords : règle ici » sur le Clap) : encore là (f #245-249).
- U24 (pas de bouton Drop 2) : encore là (f #233).
- U27 (consignes de position fausses) : encore là (a #84 au ch6 ; d ch13 « ループ（1小節） » contre « 4 小節 »).

Bilan sur 46 : 3 corrigés (T5 en simple, T36, U5 d'après un seul siège), 24 encore là, 19 non revus.

## Défauts neufs

- N1 (n° 6) : ch13, zone de courbe sous le panneau, « Montre-moi » qui joue sans dessiner (d 229-241, e #217-218). Grave.
- N2 (n° 4) : « Suivant » laisse une étape non faite derrière soi ; e n'apprend qu'à la fin qu'il en manque 6, f n'est jamais prévenu (#185). Grave.
- N3 (n° 25) : mauvaise case signalée par une croix rouge seule, sans un mot dans le panneau (c #23, #56). Mineur.
- N4 (n° 27) : feuille d'export, champ du nom écrasé sous M4A (c #180), trois boutons Partager, Bravo visible derrière (d). Mineur.
- N5 (n° 28) : fin de chapitre muette aux ch5 et ch14 (e) ; « Réussi » cache le titre (d ch13) ; vide dans le panneau de fin (d ch9). Mineur.
- N6 (n° 29) : panneau du pad sans le nom du pad, deux boutons de copie, boutons qui bougent en fin d'étape (b #41, #82, #148). Mineur.
- N7 (n° 31) : fautes de langue en polonais, allemand, coréen. Mineur.
- N8 (n° 32) : boutons de batterie dans le réglage du son Plaits (d écran 137). Mineur.
- N9 (n° 33) : bouton « 공유 » du Mix sans effet (f #287). Mineur.

9 neufs (2 graves, 7 mineurs).

## T19 : partage après export long

- Les 4 partages réussis (a, b, c, d) sont entrés par « Je le fais » du tuto (a #177, b #194, d #256) ou par l'onglet Simple « Envoyer » (c #179). Chaque fois : share_go, export, ligne « PARTAGE » dans le journal (a #179), choix d'appli, puis share_bilan « … une copie est aussi dans Musique › BenStudio » (a écran 181, d écran 261) et Bravo.
- Les 6 échecs : e #232 et #239 (`thumb_share`, barre Pro), e #264 (`top_share`, bouton du haut), f #270 et #273 (`thumb_share`), f #287 (bouton « 공유 » du Mix, sans effet du tout). Après share_go et l'export, retour au Mix avec « Enregistré dans Musique › BenStudio : …m4a » (e écran 239, f écran 273), aucun choix d'appli, ni « PARTAGE » ni share_bilan. Ce chemin enregistre au lieu de partager.
- La fenêtre d'export est la même dans les deux cas : « puis choisis l'appli » et Annuler y figurent aussi chez e (écran 238, « Wähl dann die App… », « Abbrechen ») et chez f (écran 272, « 그다음 보낼 앱을 고르세요 », « 취소 »), comme chez a 179, b 196, c 181, d 258. La différence n'apparaît qu'à la fin de l'export.
- La durée de l'export n'explique rien : d a eu l'export le plus long (encore « チェック中 » à l'écran 259 après 30 s) et il a réussi ; e et f ont fini plus vite (f #275 après 12 s) et ont échoué. L'hypothèse « export long » de la série 2 est contredite.
- e et f n'ont jamais lancé l'export par « Je le fais » : e a ouvert la feuille par « Bring mich hin » (#242) puis fait retour sans Teilen ; f l'a ouverte par 「직접 할게요」 au tout dernier geste (#288-289).
- Le banc capte tout partage remis à Android, quel que soit le chemin (`HumanTester.kt`, `keepShared` écrit « #N PARTAGE »).
- Verdict : défaut de l'appli lié au chemin d'entrée (barre Pro, bouton du haut, bouton du Mix), pas à la durée de l'export. Pas encore prouvé par un test sans banc : un test unitaire doit ouvrir la feuille par `actions.share` (TopBar `top_share`, ThumbBar `thumb_share`) et vérifier que l'intention de partage part après l'export.

## Incidents du banc

- B1 : (retiré) l'écart 94a8f461bb9d / 40329fc8d n'en est pas un : 94a8f461bb9d est l'empreinte des fichiers hors `docs/` (code_of de `tampon.sh`), recalculée identique sur 40329fc8d. Le selftest a bien tourné sur le code testé.
- B2 : l'oracle est juste ici : « reussie » seulement avec Bravo (a, b, c, d), « partielle » sans Bravo (e, f).
- B3 : pas d'appui long au banc (f #211-214), contourné par « 롤 ».
- B4 : des sièges ont utilisé des outils hors human-act (ls, cat, head, /tmp) : a, c, d, e, f. Pas d'effet visible sur les verdicts, mais c'est hors règle.
- B5 : l'export du banc n'est pas représentatif en taille ni en durée (quelques secondes à environ 40 s) ; il ne permet pas de juger un « export long » réel.
- B6 : e #210, geste mal écrit et refusé par le banc ; sans suite.

## Relecture à l'aveugle

Relecteur neuf, corrections vérifiées une à une sur les preuves :
- Retenu : écran d'arrêt de e (267 = « Kapitel 16/16 · Schritt 2/2 », « Fast fertig! » aux écrans 246-248).
- Retenu : gestes pris dans mesures.json (166, 184, 180, 245, 249, 281).
- Retenu : 2 sièges bloqués, pas 3.
- Retenu : T29 passe de « corrigé » à « encore là, voulu et expliqué ; à trancher » (« 120 Tempo » sur les 6 sièges, explication à l'écran 7 de a).
- Retenu : preuves de T36 aux ch8 et ch12.
- Retenu : n° 4 est neuf et T12 non revu ; e était prévenu au 1er « Weiter » (#102), f non (#185).
- Retenu : copie de basse non reproduite chez d (#91, #94, validée à #95). Le défaut reste bloquant pour e.
- Retenu : défauts neufs n° 32 (batterie dans le son Plaits) et n° 33 (« 공유 » du Mix sans effet).
- Retenu : numéros U de la série 2 à la place de S2-x ; S2-2 = U6 (volet « fausses notes validées ») ; U21 et U22 ajoutés, non revus.
- Retenu en partie, pour T19 : la fin sur « Enregistré dans Musique › BenStudio » (e 239, f 273) est juste. Rejeté : « la ligne choisis l'appli manque dans les échecs » est faux, elle est là chez e (écran 238) et chez f (écran 272). Il y a bien 6 essais ratés.
- B1 : retiré par le chef, sa formulation est gardée.
