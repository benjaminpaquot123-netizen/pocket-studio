# Tour 12 : compositeur simple (Dubstep, 3 min)

**Code testé : 547302ee9.** Le siège a tourné sur e29d2b8c6, qui ne change que `docs/` par rapport à 547302ee9 : le code de l'appli est donc le même.
Siège : débutant motivé, mode Simple, interface en français. Selftest vert au 3e passage (320 réussis, 0 rouge, 0 erreur, 104 ignorés).
Traces : `docs/audits/ultra/sieges/tour-12-compo-simple/lotA/a/` (journal.txt, mesures.json, rapport.md du siège, captures).

## Déroulé
- Le siège a fait 179 gestes. Il est allé au bout (fin « fin »), sans gel ni plantage. Ses 3 promesses sont toutes tenues et il n'a jamais abandonné.
- Chemin suivi : Accueil › Nouveau morceau › Autres façons de commencer › Bass music › Dubstep, à 140 BPM. Le siège a ensuite retiré 20 lignes, renommé le Break en « Couplet » et varié les parties.
- Mixage : Basse +2, Mélodie −10, Sortie −1.
- Il a ensuite enregistré, fermé, rouvert et exporté le morceau.
- Forme finale (104 mesures) : Intro 24 → Montée 8 → Drop 16 → Couplet 16 → Montée 8 → Drop 3 16 → Fin 16 (fondu).

## Oracle
| Point | Résultat |
|---|---|
| Durée de l'export | **178,3 s (2 min 58 s)**, dans 3 min ± 10 s. L'appli affiche « Durée : 2 min 58 s ». |
| Projet rouvert identique | Oui : 23 parties, 5 pistes et 8 pads live, à 140 BPM (promesse t12-Aa-2 tenue). |
| Écoute en direct (ps_live) | 60 s jouées, **0 alerte** (aucun fondu, silence, saut ou craquement). |
| Rendu complet (ps_render) | −10,4 LUFS, crête vraie −1,19 dBTP, aucun silence imprévu ; LRA 7,2, corrélation 0,685. |

### Limites du banc (pas des défauts de l'appli)
- L'état du siège ne garde pas les fichiers des 8 pads live, qui sont listés dans `absents.txt`. Le rendu du banc n'a donc pas ces pads.
- Seules les 60 premières secondes passent par l'écoute en direct ; le reste n'est vérifié que par le rendu.
- Le fichier m4a partagé sur le banc ne fait que 1 Ko : c'est le partage simulé de Robolectric, ce n'est pas le vrai encodeur.
- Un « regarde » au geste 129 n'a renvoyé que l'en-tête (incident du banc, sans suite).

## Défauts nouveaux
Aucun de ces défauts n'est dans le rapport du tour 11 ni dans les lots T11-TUTO, T11-APP et CRAQ : ils sont tous nouveaux. On compte 0 bloquant, 2 graves et 7 gênes.

### Graves
1. **Pas de durée « 3 min » au départ.** Les seules durées proposées sont « Court environ 50 s » et « Complet environ 5 min ». Il a fallu retirer 20 lignes une par une (environ 45 gestes).
   - Acceptation : « En créant un morceau, je peux choisir une durée d'environ 3 minutes, ou régler la durée moi-même. »
   - Rejeu : Accueil › Nouveau morceau › style › écran de durée.
   - Capture : `screen-12.png`.
   - Fichiers probables : `M/StarterWizard.kt`, `A/library/WizardScreen.kt`.
2. **Dubstep est caché.** Il faut passer par Accueil › Nouveau morceau › Autres façons de commencer › Bass music (6 gestes). « Partir de zéro » ne propose aucun style.
   - Acceptation : « Depuis Nouveau morceau, je trouve Dubstep (ou une recherche de style) en un ou deux gestes. »
   - Rejeu : Accueil › Nouveau morceau › Partir de zéro : aucun choix de style.
   - Captures : `screen-4.png`, `screen-9.png`.
   - Fichiers probables : `A/projects/NewProjectPage.kt`, `A/library/StyleFamilies.kt`.

### Gênes
3. **Pas de Couplet dans la forme Dubstep.** Il n'y a qu'un Break, que le siège a renommé (4 gestes).
   - Acceptation : « Je peux ajouter une partie Couplet à mon morceau Dubstep. »
   - Capture : `screen-21.png`.
   - Fichiers probables : `M/StyleRecipes.kt` (généré depuis `scripts/packs/recipes/`), `M/SongTimeline.kt`.
4. **Morceau trop découpé.** On compte 43 lignes, dont beaucoup de « mélange » d'une mesure. L'Intro s'affiche dans l'ordre E, F, A, et le mot « mélange » ne dit rien à un débutant.
   - Acceptation : « La structure montre peu de parties, nommées clairement, dans l'ordre. »
   - Capture : `screen-30.png`.
   - Fichiers probables : `A/session/SessionScreen.kt`, `M/StarterWizard.kt`.
5. **La fiche bouge selon la partie.** Pour une partie jouée une seule fois, la ligne « Celle-ci / Toutes » manque et les boutons remontent. Le siège a touché Dupliquer au lieu de Renommer.
   - Acceptation : « Les boutons de la fiche d'une partie sont toujours à la même place. »
   - Capture : `screen-136.png`.
   - Fichier probable : `A/session/PartSheet.kt`.
6. **« Toutes les 4 » ferme la fiche sans rien dire.**
   - Acceptation : « Après Toutes les 4, je vois ce qui a changé. »
   - Capture : `screen-100.png`.
   - Fichier probable : `A/session/PartSheet.kt`.
7. **« Retirer » enlève la ligne sans confirmation.** Seul un « Annuler » passager permet de revenir en arrière.
   - Acceptation : « Retirer une partie me laisse clairement la récupérer. »
   - Capture : `screen-48.png`.
   - Fichiers probables : `A/session/PartSheet.kt`, `A/session/SessionScreen.kt`.
8. **Le nombre de parties change selon l'écran** (23, 10 ou 43).
   - Acceptation : « Le nombre de parties est le même partout. »
   - Captures : `screen-164.png`, `screen-176.png`.
   - Fichiers probables : `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt`.
9. **▶ « cette partie » ne joue que 8 mesures en boucle** pour un Couplet de 16 mesures. Il faudra vérifier si le banc y est pour quelque chose.
   - Acceptation : « ▶ cette partie joue toute la partie. »
   - Capture : `screen-114.png`.
   - Fichiers probables : `A/session/PartSheet.kt`, `A/rhythm/RhythmViewModel.kt`.

### Hésitations notées
- Aucun choix de style après « Partir de zéro » (écran 4).
- L'écran texte ne décrit pas les notes (écran 118).

## Audio
- MP3 du morceau, hors dépôt : `/tmp/claude-0/-home-user-pocket-studio/d6061977-6022-52cc-a5d8-b1f28eedcf07/scratchpad/tour12-dubstep.mp3`. C'est le rendu du banc, sans les pads live.
- Aucun défaut audio relevé, donc aucun extrait.
