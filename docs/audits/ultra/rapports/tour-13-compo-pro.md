# Tour 13, compositeur pro, vague 2 : Rétro techno de 3 min

code testé : b746c6beb (le banc a écrit 69c1c882 = b746c6beb + start.txt du siège, même appli)
joué par : sous-agent neuf, siège `sieges/tour-13-compo-pro/lotA/a`, mode Pro, niveau 4 (confirmé), 194 gestes, fin normale.

## Déroulé

1. Projet neuf « Rétro techno », 128 BPM, assistant de morceau : 22 pièces de parties.
2. Parties retirées (A Intro, B Groove) et énergies réglées une à une dans la feuille ⋮ de chaque partie : intro 2, intro 3 et groove 3, montées 3, drops 4, break 2, outro 2. La structure :
   - mesures 1-8 E intro ;
   - 9-24 F intro et G groove ;
   - 25-28 montée ;
   - 29-44 drop et drop 2 ;
   - 45-60 break ;
   - 61-68 deux montées ;
   - 69-84 drops ;
   - 85-100 outro (V, joué 2 fois).
3. Mix :
   - Acid 303 placé à Gauche 24, Lead à Droite 12 (par défaut) ;
   - Réverbe ajoutée en insert sur le Lead (7 effets sur la piste) ;
   - la batterie a Compresseur, Saturation et Écrêteur doux.
4. Projet renommé, sauvegardé, rouvert : identique (seuls `share.ready` et `lastUsed` changent).
5. Export depuis l'appli : `Nuit-Rétro-128-morceau-….m4a`, 36 Mo, 3 min 8 s, −8,0 LUFS, crête −4,2 dBTP.
6. Rendu complet par le vrai moteur (`scripts/real-projects.sh`, `ps_render`) et analyse hors ligne du fichier entier. Le banc n'écoute que 60 s et son encodeur d'export n'est pas lisible : écoute « banc », jugée hors ligne.

## Oracle

| Critère | Résultat |
|---|---|
| Durée 3 min ± 10 s | ✅ 187,5 s |
| Projet rouvert identique | ✅ |
| Pas de saturation | ✅ 0 échantillon ≥ 0,999, crête vraie −1,19 dBTP |
| Corrélation stéréo < 0,95 | ✅ 0,939 |
| Niveau qui varie | ✅ drops −10 dBFS, montées −18 à −20, groove −16 |
| Pas de silence imprévu | ❌ 3 trous : 0-15 s, 84-112 s, 159-187,5 s (71 s, 38 % du morceau) |
| Pas de craquement | ⚠️ saut max 1,0 entre échantillons à 127,6 s (drop), 1 032 sauts > 0,5. Probablement les attaques écrêtées de la batterie (Saturation + Écrêteur), à confirmer à l'oreille. |

Niveaux par partie (RMS) :

| Partie | Niveau |
|---|---|
| Intro E | silence |
| Intro F | −17,7 |
| Groove | −16,4 |
| Montée | −19,3 |
| Drop | −10,0 |
| Drop 2 | −9,7 |
| Break | −38,0 |
| Montées | −17,8 et −20,1 |
| Drops | −9,9 et −9,9 |
| Outro | −36,5 (silence à partir de 159 s) |

## Avis d'écoute

Le cœur du morceau (mesures 9 à 84) tient : groove, montées puis drops nets avec un vrai saut d'énergie, Lead large grâce à l'Élargisseur et à la Réverbe.

Mais il commence par 15 s de silence et le break est muet. La fin est un silence de 28 s au lieu d'un outro. Pour Benjamin, ce n'est pas un bon morceau en l'état. Les drops sont durs, voire saturés à l'écrêteur.

## Défauts neufs

1. **Bloquant : une partie à énergie 2 devient muette.**
   - Ce qui se passe : l'énergie 2 coupe la batterie, le Lead, le Souffle et le Sub (`muted` : drums, inst:1, inst:2, inst:3). Il ne reste que la Basse et l'Acid. Dans ces parties, la Basse n'a pas de notes et l'Acid n'en a nulle part. Résultat : intro, break et outro sont muets à l'export (71 s de silence), sans aucun avertissement à l'écran.
   - Phrase d'acceptation : « Je baisse l'énergie d'une partie à 2 : elle reste audible (au moins un instrument joue), plus légère mais jamais muette ; si elle allait devenir muette, l'appli me le dit. »
   - Rejouer :
     1. Mode Pro, assistant de morceau Rétro techno.
     2. Structure, Parties, ⋮ d'une intro, Énergie « 2 ».
     3. Exporter le morceau : la partie est silencieuse.
   - Fichiers probables : `A/session/PartSheet.kt`, `A/session/SessionScreen.kt` (règle d'énergie → pistes coupées).
2. **Grave : l'assistant laisse la piste Acid 303 vide dans tout le morceau.**
   - Ce qui se passe : 0 note dans les 24 parties, alors que la piste est créée, placée et mixée. Avec l'énergie basse, c'était le seul instrument possible.
   - Phrase d'acceptation : « Un morceau Rétro techno composé par l'assistant fait entendre sa ligne Acid dans au moins les grooves et les drops. »
   - Rejouer : assistant de morceau Rétro techno, Sons, Acid 303, puis lire chaque partie : rien.
   - Fichier probable : le générateur de style Rétro techno de l'assistant (voir `docs/CARTE-CODE.md`, section assistant de morceau).
3. **Grave : le toast « Fait : … » couvre les ⋮ des dernières parties de la liste.**
   - Ce qui se passe : le journal note #101 LAYOUT OVERLAP. Toucher ⋮ pendant le toast touche « Annuler » : le changement est perdu (2 fois, « Rétablir » s'allume). Contournement : attendre 6 s.
   - Phrase d'acceptation : « Après un changement dans la feuille d'une partie, je touche aussitôt ⋮ d'une autre partie : sa feuille s'ouvre et mon changement reste. »
   - Rejouer :
     1. Structure, Parties, défiler en bas.
     2. ⋮ de V, changer la longueur.
     3. Toucher tout de suite ⋮ de la partie juste au-dessus.
   - Capture : `tour-13-compo-pro/toast-couvre-menu.png`.
   - Fichier probable : `A/session/SessionScreen.kt`.
4. **Gêne : le « + » à côté de « mesures 8 » dans la feuille double la partie au lieu d'ajouter une mesure.**
   - Ce qui se passe : la partie passe à ×2 · 16 mes. et la feuille se ferme (journal #100-101).
   - Phrase d'acceptation : « Le + collé au nombre de mesures ajoute une mesure ; doubler la partie se fait par un bouton nommé "×2". »
   - Fichier probable : `A/session/PartSheet.kt`.
5. **Gêne : « Joue dans » d'un effet propose encore « A · Intro » et « B · Groove » une fois ces parties retirées du morceau.**
   - Phrase d'acceptation : « La liste "Joue dans" ne montre que les parties présentes dans le morceau. »
6. **Gêne : les pièces « mélange » d'une même partie (1 + 6 + 1 mesures) ont chacune leur énergie.**
   - Ce qui se passe : régler un drop demande 3 réglages, et l'assistant les met toutes à 3.
   - Phrase d'acceptation : « Je règle l'énergie d'un drop une fois : toutes ses pièces suivent. »

## Défauts connus revus

| Défaut | État |
|---|---|
| automation impossible à dessiner | non revu (pas tenté, temps pris par la structure) |
| Montée avant | non revu |
| énergie sans effet | revu, corrigé : l'énergie change bien le niveau, et trop (voir neuf 1) |
| tout en mono | revu, corrigé (corrélation 0,939, réglage de place présent) |
| Basse en mode Accords | non revu |
| touchers à vide | revu, toujours là (10) |
| feuille qui se ferme | revu, toujours là |
| en-tête qui joue | non revu |
| Ajuster | non revu |
| Renommer | revu, corrigé |
| compte des réglages | non revu |
| nom du projet | revu, corrigé |
| nom d'export | revu, corrigé |
| taille 1 Ko | revu, corrigé (36 Mo) |
| limiteur Club | non revu |
| noms des pistes séparées | non revu |
| export lent | non revu |
| effets d'insert | revu, corrigé |

## Compte

1 bloquant, 2 graves, 3 gênes.

## Banc

- Le projet joué n'est pas sous `etat/` pendant le jeu : il est dans le dossier Robolectric temporaire. Copié à la main.
- La copie de fin dans `etat/projects` n'a pas ses sons : `real-projects.sh` la refuse (13 sons absents). Le rendu s'est fait sur la copie complète.
- L'encodeur d'export du banc donne un .m4a que ffmpeg ne lit pas.
