# P-11 : relecture neuve

relu : 22418193d04e910e129e9bee359c202f1cc34cd1

Neuf lecteurs neufs, en lecture seule, l'un après l'autre, chacun sur le lot entier ou sur le morceau écrit depuis le précédent. Ils n'ont joué aucun test ; les mesures viennent des tests de l'équipe. Le huitième a lu le lot entier jusqu'à c3786d0ee. Le neuvième, un sous-agent qui n'a rien écrit du lot, a lu le code du lot entier à a595e2fd (le dernier code, 33e406d2, et sa preuve), avec les manques dits au point 20, puis les papiers à 8b29dd25 et à 22418193, et a regardé les captures du panneau plié.

## Trouvailles
1. Grave (première, 7f60de46c) : une étape déjà faite se remplaçait sans avertir. **corrigé** (83dd9933b).
2. Grave (première) : « Y aller » se lit « je le fais » en 11 langues. **corrigé** (33e406d2) : d'abord laissé, interdit dans la première fiche, et rendu « 1 grave » ; une seconde fiche l'a ouvert, bouton et cours ensemble.
3. Mineurs (première) : égalité entre deux sons (ae031b63d), notes remontrées après un cours recommencé (172bdae9d), case choisie ou en lecture et TalkBack (1ef873d8c), nom d'« Annuler » en trois langues (83dd9933b), virgules du français (1c858eb7d). Corrigés. Petit écran soupçonné : pas reproduit à 400 et 280 dp.
4. Grave (deuxième, ae031b63d) : la ligne demandée, écrite à la main, se remplaçait sans avertir. **corrigé** (d7ecdea85, puis 34f5dfbf6).
5. Mineurs (deuxième) : numéro d'une case de la deuxième mesure, corrigé (da50d67d2) ; défilement sans gêne et ligne commencée à la main, laissés, dits au rapport.
6. Mineurs (troisième, da50d67d2) : avertissement de trop sur une ligne que le bouton vient d'écrire, corrigé (e3da692f5) ; `acidIsAnother` avec presque toutes les cases verrouillées, hors de la fiche, au rapport ; deux autres acceptés.
7. Mineurs (quatrième, e3da692f5) : ligne que le bouton n'a pas pu changer, note de base, cours recommencé, corrigés (2b8525490) ; texte d'une décision, corrigé.
8. Grave (cinquième, 2b8525490) : note de base déplacée, puis « Montre-moi » sans avertissement. **corrigé** (a3c51028a).
9. Grave (cinquième) : mes notes verrouillées, gardées dans la ligne du bouton, perdues sans avertissement. **corrigé** (a3c51028a).
10. Grave (sixième, a3c51028a) : ligne du bouton annulée puis réécrite à la main, remplacée sans un mot. **corrigé** (f3112227d, après un essai raté annulé, 0dff91129).
11. Mineurs (sixième) : deux avertissements de trop et des notes cachées au-delà d'une ligne raccourcie. Acceptés dans la décision.
12. Grave (septième, f3112227d ; plus ancien que le morceau relu) : notes posées pendant « Montre-moi » écrasées à sa fin. **corrigé** (c3786d0ee).
13. Mineurs (septième) : coût d'un observateur, corrigé (c3786d0ee) ; case de la ligne du bouton changée pendant la démonstration puis remise à l'identique, laissé.
14. Mineurs (huitième, le lot entier, c3786d0ee : 0 bloquant, 0 grave, 3 mineurs) : « Montre-moi » arrêté dans sa première seconde ne montre pas encore les notes ; nom du bouton dans la note en retard après un changement de mode ; le cas du point 13, revu. Laissés, sans perte, dits au rapport.
15. Mineur (neuvième) : « Neem me mee », en néerlandais, dit « emmène-moi » sans dire le lieu ; « Breng me erheen » serait plus exact mais ne laisse que 26 dp aux mots voisins. Laissé, dit au rapport.
16. Mineur (neuvième) : `P11GoThereWordsTest` fige les mots sans prouver leur sens, ne les compare ni à « Regarde, je le fais… » ni à « Montre-moi », et ne vérifie pas que l'ancien mot a disparu. Son propre script a couvert ces trous une fois, sauf le sens, jugé à la lecture. Laissé, dit au rapport.
17. Mineur (neuvième) : espaces dans les guillemets arabes de `p_11.json`. Laissé, dit au rapport.
18. Mineur (neuvième) : à 320 dp et texte 2, le nouveau mot réduit la place des mots de l'étape à côté (arabe : de 171 à 100 dp, hindi : de 152 à 83). Laissé ; le rapport le dit maintenant.
19. Mineur pour l'utilisateur, à régler avant l'entrée (neuvième, 8b29dd25) : le dossier du balayage nommait encore c3786d0ee. Corrigé (22418193) ; il a vérifié que les quatre fichiers du rejeu sont identiques.
20. Pas lu ni vérifié par le neuvième : le contenu des tests du lot autres que `P11GoThereWordsTest` ; les traductions antérieures au dernier morceau pour id, ko, nl, pt-BR, tr et zh-CN, sauf `p_11.json` ; la trace du rouge de `CountWordsTest` sur la base ; le panneau ouvert en image, un vrai téléphone, TalkBack, des lecteurs natifs.

## Rouges constatés
rouge constaté : 5e7c0ade343c1239f42f5a9879842fb66c71f4ba : rejoué sur 0756cb304c98495488c0cba2d55ebc1d5a1875f2 : 2 tests, 2 rouges, java.lang.AssertionError: « ↑ » and « ↑↑ » are not explained: [La basse qui couine de l'acid house. Touche « Écris-moi une ligne », puis touche une ca
rouge constaté : 16a6f88d4f1bf82eda7535db123fbc922994daae : rejoué sur 2fcc1b72fa5c7a8cc502e15e7296de5f6c31f0db : 1 tests, 1 rouge, java.lang.AssertionError: read on the panel, not on the sliders: {5=[+2,4], 6=[carré]} in [Génère-moi un pattern, Acid 303, Densité, 80 %, LIGNE DE BA
rouge constaté : e88ca8871691419b41e3fd2aebfa426f0fd236bd : rejoué sur 38b0b59a5eb429134c2a0c6584b46d6c9759376f : 1 tests, 1 rouge, java.lang.AssertionError: it still asks to start the playback
rouge constaté : 2fc451192872cbb34d9b9aba5441d8f75ca628c8 : rejoué sur f00e240f4aeff59c284d22ef20e189228bf36906 : 1 tests, 1 rouge, java.lang.AssertionError: the panel does not say « usine »: [Glisse vers le haut ou le bas pour tourner ; deux touchers : réglage de départ.]
rouge constaté : 0ca994d94885e3e53614dff414ee1bf2ac8a353a : rejoué sur a2a095ede3ac784f5bcb5d20e6e5275b3bed2468 : 2 tests, 2 rouges, java.lang.AssertionError: expected:<[Enregistrer les mouvements de réglage]> but was:<[Enregistrer]>
rouge constaté : da92dd5cb4c6e93b826f392eff2bb6a7f07492f9 : rejoué sur 81c8089fc08f172bd26add94dc3cdfc666d72c5b : 2 tests, 2 rouges, java.lang.AssertionError: the title: [PAS 19]
rouge constaté : 97ef87de6ae59328f8f0c86fe570dac1cad75d39 : rejoué sur 9002a9eef654de9933d757741da7e0eec0ed44b5 : 1 tests, 1 rouge, java.lang.AssertionError: the edge of a note to write is one line: 0
rouge constaté : dc63c973a56986825ace8884bc0be8fdcfbcf88e : rejoué sur 7e9d2ea50b1a160378d8d82557b5148264e0cf22 : 1 tests, 1 rouge, java.lang.AssertionError: « Note de base » at 2041.0, under the cells at 880.0
rouge constaté : f5fba33ffd552dfeab89f45df423ca63d3d6ba65 : rejoué sur 82d754c73d7426e333b199c974e266cdfe45e702 : 1 tests, 1 rouge, java.lang.AssertionError: said: « Nouveau pattern : il remplace l'ancien. »
rouge constaté : cf9d63e250508e449dbc8e3b7584e0c7154b1cd3 : rejoué sur 85bc8e29fa74874ebd82b49a52b556c5658fe41a : 1 tests, 1 rouge, java.lang.AssertionError: shown before « Montre-moi »: [0, 1, 2, 3, 5, 6, 7, 8, 10, 11, 12, 14, 15]
rouge constaté : a73c2a32d7ec72a7b1e5e75d74f0ef739bd44181 : rejoué sur 758af41a8ec00df11e6cea44674b64634ffe2356 : 1 tests, 1 rouge, java.lang.AssertionError: it still says a touch changes any cell
rouge constaté : 7ad6b0b7353036d78038b10092f269cf2061499e : rejoué sur 41f12c14dc23b266d4e223d74235782f7c6c3c12 : 2 tests, 2 rouges, java.lang.AssertionError: the ring Rect.fromLTRB(24.0, 544.0, 760.0, 1528.0), the button Rect.fromLTRB(24.0, 16.0, 760.0, 128.0)
rouge constaté : 6c7250071906d89646f4e038b6d8e15ce7d9c355 : rejoué sur 204c47f9308f66bb346c700b9547e5a787e626ee : 3 tests, 3 rouges, java.lang.AssertionError: 10: FR at 2.0, end true: « Écouter mon morceau » is cut NL at 1.6, end true: « Mijn nummer beluisteren » is cut NL at 2.0, e
rouge constaté : 1c2854e26b93ed97a81ff6727a064776fb5d5fa5 : rejoué sur 9da041a5d18d0c2f4edad7da2d02974321eb3cec : 4 tests, 4 rouges, java.lang.AssertionError: replaced without a word expected:<AcidPattern(length=16, root=45, steps=[AcidStep(note=0, octave=0, accent=false, slide=fals
rouge constaté : b97f030fbcb8864ceda65027c8670727e9a574cd : rejoué sur fb9d356b7ad6c8e8936ddb66d51f2cc9a16f45b8 : 1 tests, 1 rouge, java.lang.AssertionError: « Suivant » stays on the step, warned of again
rouge constaté : a5d89cfd95b5d99c0c6acde0c4652b33b5f28efe : rejoué sur 194195e1be7acbdccb521c4b9850e88b36395049 : 2 tests, 2 rouges, java.lang.AssertionError: knob 0 at 0.0 expected:<AcidSound(cutoff=0.0, resonance=0.6, envMod=0.35, decay=0.15, accent=0.4, tuning=0.5, waveform=0.0, 
rouge constaté : 83dd9933b23982dd20ef65570f02d0a70e1d3314 : rejoué sur a45fe0812102f3a0210c4bc915733b9e1d336e8f : 3 tests, 3 rouges, java.lang.AssertionError: replaced without a word expected:<AcidPattern(length=16, root=45, steps=[AcidStep(note=0, octave=-1, accent=true, slide=fals
rouge constaté : 172bdae9d4b60c7b30cea17f3c232bf29f2b9938 : rejoué sur 175ba777fc35edac8e6bd36a750da9ba77e73f75 : 1 tests, 1 rouge, java.lang.AssertionError: shown before « Montre-moi »
rouge constaté : 1ef873d8ccf88cdfdf622be21de615d696916d09 : rejoué sur a78f286c4071dfe05e2611d5f4c2dd97ceb5edb7 : 2 tests, 2 rouges, java.lang.AssertionError: the edge of the note to write is one line: 0
rouge constaté : 1c858eb7d93a20fff49907469608a467e0f1b177 : rejoué sur efd38ba8c721077de6dfff3d4ba8829b7942112d : 1 tests, 1 rouge, java.lang.AssertionError: Ta ligne 303 n'est pas encore celle demandée. À revoir : cases à vider : n° 5 n° 9. Touche une case barrée pour la vider.
rouge constaté : ae031b63d30af047307b2c178e64473ea0c8a513 : rejoué sur ecafd4df4e50646c4142dfbdba554f5d2e54b969 : 1 tests, 1 rouge, java.lang.AssertionError: knobs 0 1 2 expected:<AcidSound(cutoff=0.35, resonance=0.7, envMod=0.5, decay=0.15, accent=0.4, tuning=0.5, waveform=0.0, dr
rouge constaté : d7ecdea851cf2bfa3c4afc377ff5a50f5b82777d : rejoué sur 1a4778153915e0550af44e199582af62f4c3f161 : 1 tests, 1 rouge, java.lang.AssertionError: replaced without a word expected:<AcidPattern(length=16, root=45, steps=[AcidStep(note=0, octave=-1, accent=true, slide=fals
rouge constaté : 34f5dfbf61c2de01711ae50a14337440a1aa2b6c : rejoué sur d7ecdea851cf2bfa3c4afc377ff5a50f5b82777d : 1 tests, 1 rouge, java.lang.AssertionError: replaced without a word expected:<AcidPattern(length=16, root=45, steps=[AcidStep(note=0, octave=-1, accent=true, slide=fals
rouge constaté : da50d67d20a9d86f5c45110aaf926a4691428104 : rejoué sur 03192aa1b3bcc7848523ed7af54203709a080eaf : 1 tests, 1 rouge, java.lang.AssertionError: said: Ta ligne 303 n'est pas encore celle demandée. À revoir : case à vider : n° 20. Touche une case barrée pour la vider. »
rouge constaté : e3da692f5a93821ebb2ff5c035596da9f95173e1 : rejoué sur 65373f20f13fdf1afe0c6f1b5e851610f2cc4ec5 : 1 tests, 1 rouge, java.lang.AssertionError: said: Ta ligne 303 va être remplacée. Touche encore
rouge constaté : 2b852549011fb61499fde87a081c20a9279f399a : rejoué sur 47f9d91837123f7fdcf7f37f2fa747b8c7b4ddc6 : 3 tests, 3 rouges, java.lang.AssertionError: replaced without a word expected:<[AcidStep(note=0, octave=-1, accent=true, slide=false, gate=false), AcidStep(note=11, octa
rouge constaté : a3c51028a71c40ed5a867fdfada7916c8c21e76c : rejoué sur d204971edc6f542b5f13ed3eff049db2a7731d9e : 3 tests, 3 rouges, java.lang.AssertionError: expected:<AcidPattern(length=16, root=47, steps=[AcidStep(note=0, octave=-1, accent=true, slide=false, gate=true), AcidStep(
rouge constaté : f3112227d5e4d1328dd680d00570b5e980fa5b13 : rejoué sur 64cb887804a21b3557788bacfe6ce938fd355bab : 2 tests, 2 rouges, java.lang.AssertionError: replaced without a word expected:<AcidPattern(length=16, root=45, steps=[AcidStep(note=0, octave=-1, accent=true, slide=fals
rouge constaté : c3786d0ee67e61e9c369a95c1033c4fbaf8c988d : rejoué sur eaaa86e784c86d5ebd73a64bc8bcfec60844220e : 1 tests, 1 rouge, java.lang.AssertionError: written over without a word expected:<AcidPattern(length=16, root=45, steps=[AcidStep(note=0, octave=0, accent=false, slide=
rouge constaté : 33e406d27923e9341747cd75f4daeae31e038408 : rejoué sur e301bf5effbb05c47e773d51d2d6b5b071cdac4f : 1 tests, 1 rouge, java.lang.AssertionError: 11: nl: « Ik doe het » does not say « Neem me mee » pt-BR: « Eu faço » does not say « Leve-me lá »

Verdict : 0 bloquant, 0 grave
