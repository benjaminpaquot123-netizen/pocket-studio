# Lot SON-DNB : kick net en drum & bass, nappe du Dubstep, kick de la Rétro techno

Branche `eq/son-dnb`, base `d9027435`. « Basse » = le kick (vocabulaire de Benjamin).
Fichiers touchés : `scripts/packs/recipes/bass.json`, `scripts/packs/recipes/techno.json`,
`StyleRecipes.kt` (régénéré par `recipes_to_kotlin.py`), `BodyHeardTest.kt`.

Mesures : rendus `ps_live` des enregistrements de l'écoute en direct (`scripts/live-bench.sh`), 90 s.
Coups lus sur la piste batterie seule sous 150 Hz ; « punch » = hausse du niveau au coup de kick
(mix entier, grave < 150 Hz, bande téléphone) ; « début » = niveau des 8 premières secondes.

## Ce qui change

| Défaut | Style | Changement | Phrase d'acceptation |
|---|---|---|---|
| D1 | Jump up | boucle de batterie retirée | le kick s'entend net, séparé des autres sons |
| D2 | Liquid DnB | boucle gardée, mais à −20 dB (au lieu de −6) | idem |
| D3 | Neurofunk | boucle de batterie retirée | idem |
| D5 | Rétro techno | kick = la 909 saturée (celle de l'Acid techno), sans couche | on entend un kick |
| D6 | Dubstep | texture « Souffle » tenue dès la 1re mesure | au début, un fond sonore installe l'ambiance |

## Mesures avant → après

| Style | punch mix (dB) | punch grave | punch téléphone | début (dBFS) |
|---|---|---|---|---|
| Jump up | 4,76 → 5,15 | 7,31 → 6,92 | 0,85 → 1,75 | −17,5 → −16,9 |
| Liquid DnB | 2,16 → 2,38 | 2,01 → 1,91 | 2,11 → 3,92 | −14,4 → −13,7 |
| Neurofunk | 3,47 → 3,87 | 1,17 → 0,32 | 5,19 → 8,64 | −11,7 → −11,1 |
| Rétro techno | 9,72 → 10,22 | 12,17 → 10,80 | 3,86 → 5,04 | −13,9 → −10,9 |
| Dubstep | 6,05 → 5,84 | 7,20 → 7,41 | 3,06 → 2,26 | −12,6 → −12,6 |

- D1 à D3 : le kick sort mieux surtout dans la bande du téléphone (+0,9 / +1,8 / +3,5 dB).
- D5 : un essai précédent (couche « techno » sous la 909) brouillait le coup (double attaque, 528 coups
  lus pour 210, punch 2,4 dB) : retiré. Quatre variantes comparées au banc ; la 909 saturée garde le
  punch et gagne +1,2 dB au téléphone. La 909 + kit gagnait +1,7 dB au téléphone mais perdait 3 dB de punch.
- D6 : la nappe d'accords ne joue pas dans l'intro (piste seule : silence les 12 premières secondes),
  seul le sub y est (le grave fait presque tout le niveau). Le Dubstep n'avait aucune texture ;
  un premier essai (« Nappe chaude ») restait à −31 dB, 20 dB sous le mix : inaudible. « Souffle » monte
  à −26 dB, au niveau des médiums du mix (−25 dB entre 200 Hz et 8 kHz). Variantes mesurées : Nappe −31,
  Cordes −31, Vent −31, Souffle −26.

## Déjà fait (mesuré, rien changé)

- D4 Lo-fi hip-hop et Boom bap, « aucun craquement du début à la fin » : 0 alerte au banc,
  crête 0,872, 0 échantillon au-dessus de 0,98 ; Boom bap : 0 pic au détecteur de clics ;
  Lo-fi : 3 pics à 1,006 s vers −50 dBFS (inaudibles). CPU Lo-fi : 0 bloc perdu ; Boom bap : 0 dépassement.
- D7 Afrobeats, « le kick tape fort » : la correction SON-STYLES-3 est dans la base (commit `65164158`) ;
  punch mix mesuré ici 5,07 dB (5,45 dB à l'outil de SON-STYLES-3), contre 2,36 dB avant elle.

## D8 : charge (ps_live, cpu-scale 3, p99 en %)

| Style | avant | après (passage 1) | après (passage 2) |
|---|---|---|---|
| Jump up | 20,55 | 14,95 | 18,52 |
| Liquid DnB | 14,83 | 16,08 | 16,40 |
| Neurofunk | 13,27 | 13,58 | 15,89 |
| Drum & bass (inchangé) | 15,38 | 11,74 | 13,86 |
| Gabber (inchangé) | 11,48 | 11,74 | 9,60 |
| Dubstep | 14,76 | 12,46 | 15,21 |
| Rétro techno | 7,77 | 9,45 | 7,72 |

Moyennes stables (Jump up 11,3 → 10,7 / 11,3 ; Dubstep 7,0 → 7,2 / 7,6). Le bruit de la machine
dépasse l'écart (Drum & bass et Gabber, non touchés, bougent de ±3 points). Voix : une boucle en moins
en Jump up et Neurofunk ; une texture en plus en Dubstep (le prix de D6). Drum & bass et Gabber : aucune
voix ni effet en plus ; leur crête au téléphone (113 à 122 %) relève du moteur, hors de ce lot.

## Vérifications

- Banc d'écoute en direct : 0 alerte sur les 7 styles (Jump up, Liquid DnB, Neurofunk, Rétro techno,
  Dubstep, Drum & bass, Gabber), et 0 sur les 10 styles du passage « avant ».
- `:project-model:test` : 1383 tests, 0 échec. `./scripts/host-tests.sh` : ALL PASSED.
- Avant/après à l'oreille : page privée (5 MP3, 40 s avant, 1 s, 40 s après), url dans le « fini ».

## Relecture neuve

Rien de grave. Mineurs : le test « kick de la Rétro techno sans couche » ne protège que contre un retour
de la couche ; le conseil du kick de la Rétro techno dit encore « sec et puissant » (texte gardé : un
texte neuf demande ses traductions, hors de ce lot) ; rapport précisé sur la texture d'avant du Dubstep.
