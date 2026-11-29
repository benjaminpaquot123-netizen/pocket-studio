code testé : 4e580df9f7f2831fc65c677c5e1ab15de81f3e95
joué par : sous-agent neuf
siege: c | profil: t02214-Wc avó brasileira 72 anos, óculos, sem música | lang: pt-BR | device: phone | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02214-Wc-1 | texte: Du "Bienvenue" au "Bravo" sans impasse | ecran: 201 | tenue: oui | pourquoi: 15 chapitres faits, aucun blocage, Bravo vu sur l'image 201 (hésitations aux écrans 15, 44, 152-156)
promesse: id=t02214-Wc-2 | texte: À 200 %, texte du tuto lisible en entier et élément montré à l'écran | ecran: 5,36,119,152,201 | tenue: non | pourquoi: texte du tuto coupé par « … » presque à chaque étape (même après « Continuar lendo », écr. 119) ; libellés de la barre d'onglets minuscules ; panneau qui couvre tout l'écran au chap. 9
promesse: id=t02214-Wc-3 | texte: Chaque étape dit clairement quoi toucher, sans mot de musicien non expliqué | ecran: 4,5,15,44,82,152,191 | tenue: non | pourquoi: BPM, Andamento, Fá frígio, Dórico, Tônica, Rufo, Tercina, Plaits, compasso, riff, loop, faders, M4A/WAV non expliqués ; écr. 152 la consigne ne se lit pas
promesse: id=t02214-Wc-4 | texte: "Suivant" ne me laisse pas une étape non faite sans me le dire | ecran: 20,30 | tenue: non | pourquoi: #20 « Próximo » a sauté une étape « Entendi » en silence ; mais #21 « Exemplo pulado sem ouvir » et #30 « Esta etapa ainda não foi feita » préviennent bien
oeil-neuf: q1 | ecran: 201 | image: 201 | trophée et « Fechar o tutorial » touchables, mais ce bouton est coupé en bas ; la barre d'onglets ne se lit pas
oeil-neuf: q6 | ecran: 201 | image: 201 | preuve claire : « Parabéns, sua música está pronta! » + trophée ; suite = fermer le tuto, mais rien ne dit où retrouver le fichier partagé
oeil-neuf: q9 | ecran: 201 | image: 201 | « Fechar o tutorial » coupé en bas ; « M4A · para compartilhar » dépasse derrière le panneau
hesitations:
  - 15 | quoi toucher : le texte dit « Eu faço » mais le bouton s'appelle « Tonalidade da música » | image 15-16
  - 44 | « toque e segure » : un simple toucher a effacé le coup sans rien dire | texte
  - 152 | consigne illisible, la barre se replie sans texte après « Eu faço », il a fallu « Mostre-me » | image 152
abandon: aucun
incidents-banc: la grille a bougé de 50 px après le 3e toucher (ligne « Faltam » qui disparaît) : #27 a touché dans le vide, refait en #28 ; plafond d'images atteint une fois ; j'ai lu journal.txt et les consignes avec cat/grep (hors règle série tuto)
defauts:
  - 5 | 5.Intro tuto | texte du tuto | tap / texte entier lisible à 200 % | coupé par « … » presque à chaque étape, même après « Continuar lendo » (119) ; consignes courtes aussi (chap. 8, 10) | grave | revu | non | Wc-2
  - 152 | 152.Organizar | barre d'onglets | regarde / libellés lisibles | libellés minuscules, illisibles à 200 % (images 152, 196, 201) | grave | revu | non | Wc-2
  - 152 | 152.Organizar | consigne chap. 11 | tap « Eu faço » / consigne visible | consigne absente de l'accessibilité, « Continuar lendo » montre seulement la dernière puce, après « Eu faço » la barre se replie vide | grave | revu | non | Wc-3
  - 4 | 4.Estilo | mots du tuto | lire / mots expliqués | BPM, Andamento, Fá frígio, Dórico, Tônica, Rufo, Tercina, Deslocamento, Plaits, compasso, Dó2, riff, loop, faders, M4A/WAV, Sem saturação jamais expliqués | moyen | revu | non | Wc-3
  - 20 | 20.Chap2 | Próximo | tap / prévenir si l'étape n'est pas faite | étape « Entendi » sautée sans rien dire (alors que #30 prévient) | moyen | revu | non | Wc-4
  - 44 | 44.Palma | pad Palma | tap au lieu de « toque e segure » / message d'aide | le coup est effacé sans message | moyen | revu | non | Wc-3
  - 5 | 5.Intro tuto | tempo | lire / 132 après choix Techno 132 | « 120 Andamento » affiché juste après avoir choisi Techno 132 | moyen | revu | non | Wc-3
  - 93 | 93.Stab | rangée surlignée | tap / surlignage suit les notes | la rangée grise reste à l'ancienne hauteur, les notes pointillées sont montées d'un cran | moyen | revu | non | -
  - 162 | 162.Adicionar | liste Adicionar | tap ajouter / rester à sa place | la liste remonte en haut après chaque ajout (#162-#172), « + H · Fim » coupé en bas, Intro 8 comp. contre 16 sur la carte | moyen | revu | non | Wc-2
  - 79 | 79.Baixo | copie de la basse | tap Copiar / compteur des mesures copiées | aucun compteur à #79, #84, #90, #95 (seulement « Parabéns, deu certo! ») ; deux boutons de copie | mineur | revu | non | Wc-3
mots-faux:
  - 16 | Tom da música: nenhuma | nenhum
  - 36 | chapitre « O clap » | Palma (nom du pad)
  - 47 | Chimbal (glossaire) | Hi-hat aberto (pad) ; kick devenu « Bumbo de estúdio » (chap. 10)
  - 15 | texte dit « Eu faço » | bouton « Tonalidade da música »
partage: #196 onglet Compartilhar -> « Pronto para compartilhar? » M4A/WAV, ✕ coupé ; #197 Compartilhar -> « Criando o som… 25% » ; attends 10 -> liste WhatsApp/Gmail/Drive ; #199 WhatsApp -> « Está pronto » 3 min 53 s
copie: #79, #84, #90, #95 -> aucun compteur affiché
chapitres:
  - 1 | A velocidade e a cor da música | hésité | gestes: 4-19 | BPM, Andamento 120 contre 132, tonalité incomprise
  - 2 | O kick e o ronco | hésité | gestes: 19-36 | #20 étape sautée en silence, toucher raté #27 (grille qui bouge)
  - 3 | O clap | hésité | gestes: 36-47 | « toque e segure » raté, menu Rufo/Tercina
  - 4 | Os hi-hats | compris | gestes: 47-65 | Chimbal contre Hi-hat
  - 5 | O baixo | hésité | gestes: 65-85 | Plaits, compasso, deux boutons de copie, pas de compteur
  - 6 | O stab (um acorde curto) | compris | gestes: 86-96 | surlignage décalé
  - 7 | O riff | compris | gestes: 96-111 | riff pas expliqué
  - 8 | Sua primeira parte: o Groove | compris | gestes: 111-118 | consigne coupée mais devinée
  - 9 | Entender as partes | hésité | gestes: 118-137 | panneau plein écran, phrase clé coupée
  - 10 | Construa suas partes | compris | gestes: 137-151 | textes de résultat coupés
  - 11 | Organize suas partes | hésité | gestes: 151-175 | consigne invisible, « Mostre-me » nécessaire, liste qui remonte
  - 12 | As transições | compris | gestes: 175-185 | Prato, Deslocamento
  - 13 | Os efeitos | compris | gestes: 185-191 | reverb bien expliqué (galpão)
  - 14 | A mixagem: os volumes | compris | gestes: 191-195 | faders, alerte « Aro da caixa cobre os outros » confuse
  - 15 | Compartilhe sua música | compris | gestes: 195-200 | M4A/WAV, Sem saturação ; Bravo vu
mots-incompris: BPM (4) ; Andamento (5) ; Drop (5) ; Fá frígio (15) ; Dórico (15) ; Penta (15) ; Tônica (15) ; Rufo (44) ; Tercina (44) ; Deslocamento (44) ; Plaits (70) ; compasso (70) ; Dó2 (70) ; faixa (70) ; riff (96) ; loop (111) ; Subida (119) ; Live (156) ; faders (191) ; M4A (196) ; WAV (196) ; Sem saturação (200)
bravo: oui | geste: 200 | ecran: 201
