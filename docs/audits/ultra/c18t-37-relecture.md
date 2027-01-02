# Relecture neuve : lot C18T-37

relu : f2859c099ee88f974f604af2b03f40389602d77c

## Relecture à la porte du paquet 50
Tête f2859c099e, comparée à l'intégration 61c819afe5, entièrement contenue. Lecture seule : aucun test joué par cette relecture.
- Fusions refaites à blanc : identiques. Aucun marqueur, 91 zones de textes une fois chacune, 14 catalogues valides, rien de perdu ni en double.
- Moteur relu en entier : dans le code ajouté au thread audio, ni allocation, ni verrou, ni journal, ni appel vers Kotlin ; tableaux de taille fixe, boucles bornées. L'intégration n'a changé aucun des fichiers du moteur touchés par le lot.
- Lot porté 55 (appli, guide) relu : les fonctions appelées existent, les textes neufs sont dans les 14 langues.
- Gêne la plus sérieuse, pour la CI : trois textes retirés du code restent dans les catalogues (« Enregistrée à … BPM », « Recaler sur le tempo », « Pad … : qu'est-ce que tu mets dessus ? »). I18nCatalogTest#noTranslationIsLeftUnused doit rougir, sauf passage de scripts/i18n/purge-orphans.py à l'assemblage. Rouge hérité, déjà dit par le lot.
- Gêne : pendant l'échange d'un effet, un pas de courbe peut se perdre (lu, pas mesuré ; déjà signalé par la relecture précédente).
- Gêne : une prise décalée plus tôt démarre sans montée douce ; le lot N1 s'en occupe.
- Restes annoncés par le lot : la courbe du pré-délai de la réverbe claque encore ; petit clic à la reprise avec le coupe-bas ; l'arpège en triolets de croches n'est pas proposé par l'appli.
- Détail : en chiffres arabes, un tempo rond peut s'afficher avec un « ,0 » inutile.
- Détail : la liste des fichiers du rapport oublie c18t-37-relecture.md. Depuis l'ancienne relecture, rien n'a changé hors textes et fusions.
- Aucun secret, son ni lien symbolique repéré.

## Relecture d'avant l'absorption
relu alors sur 9d25d425eecd3d73acd68ab0a4a5996f13a541b8

Relu par un sous-agent neuf, qui n'a pas écrit le lot : le diff `48b253d6b6^..540b7f726f`, partie `engine/`. Seuls le rapport et les décisions ont changé depuis. Ses sondes ont tourné hors du dépôt, sur l'ancien moteur et le nouveau. Une première relecture (sur `c2a9f8e636`) avait donné « 0 bloquant, 1 grave » ; ses deux défauts sont revérifiés ici.

## Les deux défauts de la première relecture
Plus forte cassure de l'onde :

| Réglage | Courbe | Avant | Après |
|---|---|---|---|
| Coupe-bas | 0 → 1 → 0 | 0,094 | 0,0018 |
| Coupe-bas | dents de scie | 0,652 | 0,0049 |
| Compresseur, mélange | 0 → 1 → 0 | 0,028 | 0,0003 |
| Compresseur, mélange | dents de scie | 0,195 | 0,0056 |

Refait avec 3 notes, 4 formes de courbe et des blocs de 1, 13, 64, 256 et 1024. Pire cas (0/1 à chaque pas, note très grave) : 0,051 rapporté au niveau, contre environ 1,5 avant.

## Vérifié aussi
- Les onze tests du lot sont rouges sur l'ancien code, verts sur le nouveau.
- Volume d'une prise vers 0, 0,01, 2 et 4 puis retour, même très vite : 0,009 contre 0,946 avant.
- Projet sans courbe : son identique au bit près entre l'ancien et le nouveau (types d'effet sur le synthé, batterie, swing, un réglage au doigt). La 303 et les prises audio n'étaient pas dans cette comparaison.
- Courbes folles sur les 12 réglages de chaque effet, échange d'effet, doigt pendant le glissement, arrêt et reprise, blocs de 1, 7 et 333 : aucun NaN, aucun niveau fou.
- ASan et UBSan : cet essai et les onze tests passent (Effects, Engine, Mixer, AudioTracks, AcidTrack et SampleInstrument instrumentés).
- Fil audio : aucune allocation, aucun verrou, aucun log ajouté (par lecture).
- Coût : 16 courbes sur 4 effets, de 1,39 % à 1,42 % du temps réel sur la machine de test.

## Constats
Aucune aggravation prouvée due au lot.

1. **Moyen, prouvé, d'avant le lot.** `AudioTracks.cpp`, `startVoice` (`const int rise = pos > 0 && at > 0 ? …`). Une prise décalée plus tôt démarre au milieu de son onde sans montée douce : saut 0,400 pour un niveau de 0,400, pareil avant et après. Le lot ne promettait que le départ de la lecture en cours de prise, qui marche. Piste non essayée : la montée dès que `at > 0`.
2. **Mineur, prouvé, reste d'un défaut plus gros avant.** `InstrumentTrack.h:244`. Arpège en triolets de croches : un arrondi fait croire à un saut de lecture, une note part parfois trop tôt (36 ms à 140 BPM). L'appli ne propose que 1/32, 1/16, 1/8 et 1/4, qui sont justes. Piste essayée en copie : `ahead <= arp.steps + 1e-3`.
3. **Mineur, prouvé, moindre qu'avant.** `Engine.cpp`, `applyAutomation`, cas `InsertParam`. Lecture relancée quand la courbe remet d'un coup le coupe-bas de 1 à 0 : petit clic, 0,039 contre 0,108 avant. L'entrée d'une scène prend le même chemin (lu, pas mesuré).
4. **Mineur, soupçonné.** `Mixer.cpp:255-268`. Pendant l'échange d'un effet, un réglage peut manquer un pas de courbe.
5. **Mineur, soupçonné.** Pendant un glissement, l'aiguille du compresseur ne montre que les 8 dernières images du bloc : affichage, pas son.

## Non vérifié
Changement de tempo pendant l'arpège, coût sur un téléphone, écoute à l'oreille.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 540b7f726f à 9d25d425ee. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-37-rapport.md`, `c18t-37.md`).

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
