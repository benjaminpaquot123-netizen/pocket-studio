code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf

siege Db | profil t15-Db | lang es | device phone | font 130 | mode simple
mission remix-voix | buts 3/3 (separe, decoupe, pose)

promesse: P005 tenue : écran 3 « Extraer la voz de una canción… la app separa la voz, la batería, el bajo y el resto », séparation faite écran 8.
promesse: P040 pas vue : aucun « Remixer un morceau » ni « Sons › Remix » rencontré.
promesse: P120 pas tenue : « → Pad » ne donne aucun retour et envoie au pad 2 du Live (écran 43), pas à un pad libre du Ritmo.

hesitations
- #15-22 : après « → Pad », je cherche la voix dans Ritmo, rien ; il faut « → Elegir el pad » (#29) pour la trouver.
- #36-58 : je ne trouve pas comment entendre la chanson sans la voix dans mon projet pour rejouer dessus.
- #41-43 : trois défilements pour trouver la confirmation de « → Pad ».

abandon : non (le but « rejoue dessus » reste à moitié : pads voix jouables, mais l'instru ne s'entend pas dans le projet).

incidents-banc : aucun.

defauts
1. geste #54 | ecran.vu projet, onglet Mix, lecture | cible bouton ■ « la canción » | geste.type touche | attendu entendre l'instru (voix coupée, réglée sur la page Remix d'accueil #47-49) | obtenu le projet joue avec toutes les parties de la chanson coupées ; page Remix du projet sans interrupteurs de parties (#55-58) | symptome incompris | gravite mission-impossible | revu oui (#36, #54, #59) | banc? non | promesse P005
2. geste #40 | ecran.vu Tablero de pistas, Voz sélectionnée | cible bouton « → Pad » | geste.type touche | attendu la voix sur un pad libre, avec un message visible | obtenu aucun retour ; message « “Voz 2” está en el pad 2 del Live. » trouvé après 3 défilements, [coupé] ; rien dans Ritmo | symptome sans-retour | gravite contourne-en-15-gestes (via « → Elegir el pad ») | revu oui (#15, #40) | banc? non | promesse P120
3. geste #31 | ecran.vu Tablero de pistas | cible bouton « → Pista » | geste.type touche | attendu confirmation visible | obtenu confirmation « “Voz 1” está en una nueva pista de audio, en el compás 5. » en bas du tablero, [coupé], « OK » [coupé] (écran 37) | symptome sans-retour | gravite finition | revu non | banc? non | promesse —
4. geste #38 | ecran.vu Tablero de pistas | cible « Cortar la voz en frases » | geste.type touche | attendu demande avant d'écraser des sons | obtenu « 6 frases en los pads 9 a 14 » : Tom medio…Shaker remplacés sans demander | symptome perte-silencieuse | gravite contourne-en-2-gestes (Deshacer) | revu non | banc? non | promesse —
5. geste #38 | ecran.vu Tablero de pistas | cible texte « Para tocar en Sonidos › Batería. » | geste.type lecture | attendu le nom de l'onglet réel | obtenu en mode Simple l'onglet s'appelle « Ritmo », « Sonidos › Batería » n'existe pas | symptome texte-faux | gravite finition | revu non | banc? non | promesse —
6. geste #13 | ecran.vu Tablero de pistas, Voz sélectionnée | cible titre « Tablero de … » | geste.type lecture | attendu titre lisible et boutons d'action visibles | obtenu titre coupé « Tablero de … », « Ma chanson p… » ; le tablero couvre l'écran, actions dans ~150 px, boutons [coupé] | symptome texte-coupe | gravite contourne-en-1-geste (défiler) | revu oui (#26, #39) | banc? non | promesse —
7. geste #9 | ecran.vu Cortar la canción | cible chip « Un trozo » | geste.type lecture | attendu « ✂ Un trozo » et « Escuchar el trozo 6 tiempos · 0:03.0 » | obtenu « ✂ … » et « Escuchar el trozo … », pas de forme d'onde ; s'ouvre sur la chanson entière, pas sur une partie | symptome texte-coupe | gravite finition | revu non | banc? non | promesse —
8. geste #8 | ecran.vu Remix, chanson séparée | cible bouton « Tocar con mi canción » | geste.type lecture | attendu bouton visible | obtenu [coupé] sous la barre du bas | symptome masque | gravite contourne-en-1-geste | revu non | banc? non | promesse P005
9. geste #25 | ecran.vu Tablero de pistas | cible sélection « Voz · 0:08.5 → 0:24.5 » | geste.type retour | attendu sélection gardée | obtenu sélection perdue, à refaire | symptome perte-silencieuse | gravite contourne-en-1-geste | revu oui (#39) | banc? non | promesse —
10. geste #44 | ecran.vu Mix | cible piste « Acid 303 » | geste.type lecture | attendu seulement mes pistes (Voz 1, la chanson) | obtenu une piste « Acid 303 » jamais ajoutée ; libellés « Normal » [coupé] ; pas de pistes de la chanson | symptome incompris | gravite finition | revu non | banc? non | promesse —

mots-faux
- « Sonidos › Batería » (mode Simple : « Ritmo »).
- « Voz 2 » sur le pad Live alors que les frases occupent aussi des pads « Voz ».
