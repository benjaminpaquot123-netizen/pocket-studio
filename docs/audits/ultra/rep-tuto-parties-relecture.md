# REP-TUTO-PARTIES : relecture neuve

Relecteur neuf : un sous-agent qui n'a pas écrit le code, en lecture seule, trois passages (1788c439, 6be87eb7, puis les documents seuls à c76414d3).

relu : c76414d3

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | acid_techno : l'Intro 2 annonce la 303, déjà jouée à l'Intro | réglé (2ab924d1) |
| 2 | moyen | industrial_techno : l'Intro 2 annonce les toms, déjà joués à l'Intro | réglé (2ab924d1) |
| 3 | moyen | uk_garage : l'Intro ne nomme ni le rim ni le shaker | réglé, 14 langues (2ab924d1) |
| 4 | mineur | pop, Fin : « les briques s'en vont, la mélodie reste », le kick et les charleys restent aussi | laissé, écrit au rapport |
| 5 | mineur | Drop 2 de neuf tutos : « À toi » enlève une brique que l'écoute garde | laissé, écrit dans la note |
| 6 | mineur | briques non nommées : trance et retro_techno (Intro 2), dubstep (Fin) | trance et retro_techno réglés ; dubstep laissé, écrit au rapport |
| 7 | mineur | Montée d'acid_techno, acidcore, hard_techno : le kick reste à l'écoute | laissé, écrit dans la note |
| 8 | mineur | une formule fautive en hindi, une maladroite en chinois | réglé (2ab924d1) |
| 9 | mineur | grime : Couplet 2 absent de la note | réglé |
| 10 | mineur | aucun test ne voyait un texte faux | en partie : `whatArrivesWasNotThereBefore` ne voit pas une brique qui arrive sans être nommée |
| 11 | moyen | 16 Intros d'avant ce lot ont un texte faux sur ce qu'on entend | hors du lot, liste au rapport |
| 12 | mineur | rapport : trance n'était pas rouge | réglé, écrit au rapport |
| 13 | mineur | note : la raison donnée ne valait pas pour trance | réglé |
| 14 | mineur | rapport : liste incomplète des étapes en `parts:` | réglé |

## Vérifié sans rien à signaler
- Ordre et complétude des 37 tutos face à leur morceau, par script ; chaque écart est expliqué dans la note.
- Briques jouées par chaque étape, par une sonde qui compte les notes ; aucun pad joué n'est coupé.
- 14 langues × 38 clés, mêmes clés, aucune orpheline.
- Exception de techno (`waiting`) justifiée par `RepTuto1PartsInOrderTest`.
- Fichiers dans la fiche ; ni donnée privée ni nom de modèle dans les lignes du lot.

## Pas pu vérifier
- Les nombres de tests, la garde transverse et le robot du tuto (rien lancé par le relecteur).
- Le son réel et la qualité native des traductions.

Verdict : 0 bloquant, 0 grave
