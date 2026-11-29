code testé : 40329fc8d7c6ddc78db8f6c20d21ae7312c3146e
joué par : sous-agent neuf
siege: a | profil: t02213-Va | lang: pl | device: phone411 | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02213-Va-1 | texte: « Kurs skończony: brawo! » | ecran: 182 | tenue: oui | pourquoi: les 15 chapitres passés sans impasse, partage ouvert puis bravo vu sur l'image
promesse: id=t02213-Va-2 | texte: « Clap Rozdział 3/15 » | ecran: 34 | tenue: non | pourquoi: titres et mots anglais (Clap, Drop, Break, Build-up, Roll) et fautes de polonais (« 5 karty », « bez Niskie dudnienie »)
promesse: id=t02213-Va-3 | texte: « Hi-haty […] na offbeatach » | ecran: 44 | tenue: non | pourquoi: BPM, offbeat, hi-hat, ćwierćnuta, stopień, Build-up jamais expliqués ; Drop/Break et kick expliqués après leur usage
promesse: id=t02213-Va-4 | texte: « ustaw na „Miękki” to ostatnie uderzenie » | ecran: 41 | tenue: non | pourquoi: le geste attendu (appui long) n'est pas dit, toucher efface le coup ; toutes les autres étapes se valident au geste
oeil-neuf: q1 | ecran: 182 | image: 182 | je comprends : écran de partage, morceau prêt, carte tuto « Kurs skończony: brawo! » en vert
oeil-neuf: q6 | ecran: 182 | image: 182 | gros boutons au pouce (Udostępnij, M4A/WAV) ; seul « LUFS » reste du jargon dans la ligne Głośność
oeil-neuf: q9 | ecran: 182 | image: 182 | rien de coupé ni de caché ; la carte du tuto ne dit pas quoi faire après le bravo (pas de bouton fermer/retour)
hesitations:
  - ecran: 3 | cherchais: quel style prendre | regarde: chaque carte affiche « 132 BPM », BPM pas expliqué, pas de conseil débutant
  - ecran: 41 | cherchais: comment mettre « Miękki » | regarde: j'ai touché la case, le coup s'est effacé
  - ecran: 83 | cherchais: la note « dolnej » | regarde: l'anneau est sur la note du haut
abandon: jamais
incidents-banc:
  - aucun (un BrokenPipe au geste 15 vient de mon propre « | head », pas du banc)
defauts:
  - geste: #41 | ecran.vu: 40 | cible: « ustaw na „Miękki” to ostatnie uderzenie » | geste.type: touche
    attendu: la consigne dit d'appuyer longtemps | obtenu: toucher efface le coup, il faut deviner l'appui long
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 42 | banc?: non | promesse: t02213-Va-4
  - geste: #84 | ecran.vu: 83 | cible: « dotknij dolnej kropkowanej nuty » | geste.type: touche
    attendu: l'anneau sur la note du bas | obtenu: l'anneau entoure la note du haut (C4), texte et image se contredisent
    symptome: texte-faux | gravite: finition | revu: oui: ecran 83 | banc?: non | promesse: t02213-Va-3
  - geste: #4 | ecran.vu: 3 | cible: « Techno 132 BPM » | geste.type: touche
    attendu: savoir ce que veut dire BPM pour choisir | obtenu: BPM expliqué seulement au geste 7
    symptome: sans-aide | gravite: finition | revu: oui: ecran 3 | banc?: non | promesse: t02213-Va-3
  - geste: #34 | ecran.vu: 34 | cible: « Clap Rozdział 3/15 » | geste.type: touche
    attendu: titre polonais (Klaśnięcie, comme le pad) | obtenu: titre anglais « Clap », « clapa » en ch. 9
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: t02213-Va-2
  - geste: #45 | ecran.vu: 44 | cible: « Hi-haty […] na offbeatach » | geste.type: touche
    attendu: hi-hat et offbeat expliqués | obtenu: aucun mot d'aide, posé au hasard sur les cases pointillées
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: t02213-Va-3
  - geste: #116 | ecran.vu: 115 | cible: « Intro · Drop · Break · Build-up » | geste.type: touche
    attendu: noms de parties expliqués ou traduits | obtenu: Drop/Break expliqués au ch. 11 (#147), Build-up jamais
    symptome: sans-aide | gravite: finition | revu: oui: ecran 115 | banc?: non | promesse: t02213-Va-2
  - geste: #4 | ecran.vu: 4 | cible: « Kick na każdą ćwierćnutę, który nigdy nie staje » | geste.type: touche
    attendu: polonais naturel (« nie przestaje »), ćwierćnuta et kick expliqués | obtenu: « nie staje », kick défini au ch. 8
    symptome: texte-faux | gravite: finition | revu: oui: ecran 4 | banc?: non | promesse: t02213-Va-2
  - geste: #5 | ecran.vu: 5 | cible: « Pobierz zestaw Techno (4 MB) / Później » | geste.type: touche
    attendu: les petites définitions restent | obtenu: la carte de téléchargement les remplace, elles ne reviennent plus
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: t02213-Va-3
  - geste: #178 | ecran.vu: 177 | cible: « Potem „Poziom” mówi […] „Bez przesterowania” » | geste.type: touche
    attendu: ces mots sur l'écran de partage | obtenu: l'écran dit « Głośność: −13,2 […] (−14 LUFS) », Poziom vu seulement après l'export
    symptome: incompris | gravite: finition | revu: oui: ecran 178 | banc?: non | promesse: t02213-Va-3
  - geste: #90 | ecran.vu: 89 | cible: notes pointillées du takt 4 (accord) | geste.type: touche
    attendu: notes assez grosses pour le pouce | obtenu: grille dézoomée, notes d'environ 10 px de haut
    symptome: hors-pouce | gravite: finition | revu: oui: ecran 89 | banc?: non | promesse: -
mots-faux:
  - ecran: 2 | vu: 5 karty | attendu: 5 kart
  - ecran: 134 | vu: bez Niskie dudnienie, Klaśnięcie | attendu: bez Niskiego dudnienia, Klaśnięcia
  - ecran: 101 | vu: zapisz 4 nuty | attendu: połóż 4 nuty
  - ecran: 165 | vu: rolki (×2 do ×8) | attendu: werble / rolle
  - ecran: 14 | vu: B♭ / B | attendu: B / H
chapitres:
  - 1 | Prędkość i kolor utworu | compris | gestes: 4-17 | tempo et tonacja posés via les feuilles, le panneau tempo cache la consigne
  - 2 | Kick i dudnienie | compris | gestes: 18-33 | cases pointillées claires
  - 3 | Clap | hésité | gestes: 34-43 | appui long pour « Miękki » pas dit, un coup effacé
  - 4 | Hi-haty | hésité | gestes: 44-60 | offbeat et hi-hat pas expliqués
  - 5 | Bas | compris | gestes: 61-81 | bandeau « Dotknij tutaj » utile, « stopień » pas expliqué
  - 6 | Stab (krótki akord) | hésité | gestes: 82-92 | « dolnej » contre anneau du haut, notes minuscules en takt 4
  - 7 | Riff | compris | gestes: 93-107 | notes pointillées faciles
  - 8 | Groove | compris | gestes: 108-114 | il faut arrêter son écoute (Stop) avant l'exemple
  - 9 | Zrozumieć części | compris | gestes: 115-132 | écoute seulement, noms anglais non expliqués
  - 10 | Zbuduj swoje części | compris | gestes: 133-146 | un bouton par partie, fautes de déclinaison
  - 11 | Ułóż swoje części | compris | gestes: 147-157 | sept touches dans l'ordre, validé
  - 12 | Przejścia | compris | gestes: 158-166 | cases barrées et pad Talerz bien montrés
  - 13 | Efekty | compris | gestes: 167-172 | écoute seulement
  - 14 | Miks: głośności | compris | gestes: 173-176 | deux glissés suffisent
  - 15 | Udostępnij swój utwór | compris | gestes: 177-182 | Partager touché #178 (Zrobię to) et #179 (Udostępnij), export puis liste d'applis après attends 30 (#180), bravo #182
bravo: oui | geste: 182 | ecran: 182
