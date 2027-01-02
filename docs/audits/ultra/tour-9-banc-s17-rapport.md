# Tour 9 : banc s17 (rejeu t9-s17-glisse-pointille)

Base : ccr-80af1a1b-mn0wec 0fdbdf9c3 (code testé), branche eq/tour-9-banc-s17.

- Déjà fait : l'oracle « Falta tocar 1 » (siège à 2 notes restantes) a déjà été réécrit par le lot ec17s17
  (62594c7d, 3e640f92, entrés avec 1970d4b8) : gestes tuto_need, tuto_notes_left, puis le glissé du défaut trié
  (glisse 108 648 → 200 648 sur la rangée de Lá3, première note pointillée) ; oracle « Faltam tocar 9 notas
  pontilhadas », absent « Faltam tocar 10 notas pontilhadas ». Aucun fichier du rejeu changé par ce lot.
- Pourquoi l'oracle juge le vrai défaut (S17 : un glissé parti d'une note pointillée faisait défiler le rouleau,
  aucune note posée) : l'amenée tuto:detroit:5 laisse toujours 10 notes (même chemin que S17TutoRollBringsDottedTest,
  qui exige « Faltam tocar 10 » avant le geste) ; le compte ne baisse que si le glissé pose la note. Journal :
  « #6 SON 1 note du synthé ».
- Vert sur l'intégration : `scripts/bench/rejeu-defauts.sh t9-s17-glisse-pointille` → « oracle tenu »
  (self-test du banc du lot de rejeux vert, joué par rejeu-defauts.sh avant les rejeux ; 22 min 33 s).
  Preuve des gestes à étiquette : #1 DOIGT tuto_need, #3 DOIGT tuto_notes_left.
- Mutation (non commitée, annulée) : le correctif S17 dans PianoRoll.kt (glissé parti d'une note pointillée =
  geste de la grille, `val drawn = if (found == null && …)`) neutralisé par `if (false && …)`. Rejeu :
  « oracle non tenu : « Faltam tocar 9 notas pontilhadas » absent », « #6 RIEN NE CHANGE », « SON rien ne joue ».
  Le rejeu redevient bien rouge sans le correctif. (1970d4b8 nommé dans la fiche est un commit de docs ; le
  correctif réel est ce passage, PianoRoll.kt « Tour 9, S17 » avec tutoTapTarget, que tour-9-L7-rapport.md l.68-69 attribue au lot L7.)
- Extrait du journal vert (relevé avant la passe sous mutation, qui a écrasé _journaux/, hors git) :
  ```
  #1 DOIGT tuto_need «   Criar a faixa Melodia »
  #3 DOIGT tuto_notes_left « Melodia · compasso 1/8 »
  #4 LAYOUT CONTRAST « → Faltam tocar 10 notas pontilhadas » 4.18:1 (needs 4.5:1, 14 sp)
  #5 > glisse 108 648 200 648
  #6 SON Son : 1 note du synthé.
  #7 BENCH-VERDICT ok where=seat.rejeu
  #7 FIN : rejeu : oracle tenu
  ```
  S17TutoRollBringsDottedTest touche la note (il ne glisse pas) : il prouve l'amenée et le compte 10 ; le glissé
  n'est couvert que par ce rejeu. tour-9-L7-rapport.md l.69 décrit encore l'ancien rejeu (145 → 200, « 1 au lieu de 2 ») : texte périmé hors lot.
- Rejoueur : aucun bug prouvé, rejeu-defauts.sh non touché.

Ce qui n'est pas vert : rien dans ce lot. Restes connus hors lot : la seconde moitié de S17 (« Eu faço » reboucle
sur les notes déjà posées) n'a ni test ni rejeu (rapport ec17s17) ; contraste « Faltam tocar … » 4,18:1 vu au
journal (LAYOUT CONTRAST, 14 sp).

tests: aucun : aucun code ni test changé, seul le rejeu t9-s17-glisse-pointille a été joué (vert, puis rouge sous mutation)
chemin: tuto detroit ch.5 lead_do, pt-BR Pro 130 % phone360, rouleau amené sur les notes pointillées | test: S17TutoRollBringsDottedTest#theDottedNotesComeInSightAndTakeTheTouch
t9-s17-glisse-pointille : oracle tenu
fichiers: docs/audits/ultra/tour-9-banc-s17-rapport.md docs/audits/ultra/tour-9-banc-s17-relecture.md
