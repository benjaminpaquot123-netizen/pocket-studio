# Lot BENTEST-V15 : « Correctifs depuis v14 » dans BenStudio Test

Fiche du chef (2026-12-03). Branche `eq/bentest-v15` depuis `eq/paquet-st2` (f98df4ddc).
Contrôles : `app/src/benTest/java/com/pocketstudio/bentest/ScenariosV15.kt` (recettes jouées par
`ScenariosTour10.jouerRecette`), groupe « Correctifs depuis v14 », bouton d'accueil « Contrôler les correctifs v15 »,
compteur « Correctifs v15 : n vérifiés, m à revoir ». Test : `V15BenTestTest`.

Sources de la liste : fusions depuis v14 (`git log --first-parent --merges 65b774f30..ccr-80af1a1b-mn0wec` :
son-reprise, sons-d-office, banc-sons+kick, kick-styles, shell, m2, ui-restes+tuto-restes, son-niveaux+rhythm-tete,
son-styles-3, session-synth+mix-export), STABLE-2, paquet te (TUTO-ECRANS, COMPO-SORTIE).

Légende : **contrôle** = le robot rejoue le geste et lit le résultat (vert, rouge, ou gris si le téléphone ne peut
pas le jouer) ; **œil de Benjamin** = un geste existe mais le robot ne sait pas lire le résultat (taille, marge,
place, glisser) ; **écoute de Benjamin** = défaut de son que seule l'oreille juge (le robot vérifie seulement que le
style joue sans trou) ; **sans geste** = défaut interne (tests, banc, outils), rien à voir sur le téléphone.

## Contrôles (21)

| Contrôle | Défaut (lot) | Ce qu'il vérifie |
|---|---|---|
| `v15_fix_cs_g2_dubstep` | CS-G2 (SHELL) | Dubstep se choisit d'une touche pour un nouveau morceau |
| `v15_fix_cs_g2_zero` | CS-G2 (UI-RESTES) | la page du nouveau morceau propose un style pour « Partir de zéro » |
| `v15_fix_cs_g1` | CS-G1 (UI-RESTES) | l'assistant propose la longueur « Moyen » |
| `v15_fix_p_g12` | P-g12 (TUTO-ECRANS 5) | le nouveau morceau demande son nom |
| `v15_fix_p_g15` | P-g15 (UI-RESTES) | « Désactivée » proposée pour le limiteur dans Partager |
| `v15_fix_cs_9` | CS-9 (UI-RESTES) | ▶ d'une partie la fait jouer, le son sort (la boucle de toute la ligne : œil de Benjamin) |
| `v15_fix_p_g7` | P-g7 / CS-6 (SESSION-SYNTH) | la fiche de partie reste ouverte après « rallonger » |
| `v15_fix_cs_5` | CS-5 (SESSION-SYNTH) | la fiche de partie se ferme par « Fait » |
| `v15_fix_cs_7` | CS-7 (SESSION-SYNTH) | retirer une partie demande confirmation |
| `v15_fix_p_g2` | P-G2 / P-g9 (SESSION-SYNTH) | « ajuster » répond dans la chronologie (tout le morceau visible : œil de Benjamin) |
| `v15_fix_p_g10` | P-g10 (SESSION-SYNTH) | la fiche d'une partie s'ouvre depuis la chronologie |
| `v15_fix_son_v15_jungle` | SON-STYLES-3, KICK-STYLES | jungle joue sans trou ni silence |
| `v15_fix_son_v15_afrobeats` | SON-STYLES-3, KICK-STYLES | afrobeats idem |
| `v15_fix_son_v15_phonk` | KICK-STYLES, M2 | phonk idem |
| `v15_fix_son_v15_liquid_dnb` | KICK-STYLES | liquid dnb idem |
| `v15_fix_son_v15_deep_house` | KICK-STYLES | deep house idem |
| `v15_fix_son_v15_pop` | KICK-STYLES | pop idem |
| `v15_fix_son_v15_gabber` | KICK-STYLES | gabber idem |
| `v15_fix_son_v15_trap` | M2 | trap idem |
| `v15_fix_son_v15_grime` | M2, SON-NIVEAUX | grime idem |
| `v15_fix_son_v15_reggaeton` | M2, SON-NIVEAUX | reggaeton idem |

## Œil de Benjamin (geste, mais le robot ne lit pas le résultat)

- G6-2 (SHELL) : la puce « Acid 303 » seulement si le morceau a une 303 (le robot ne sait pas si le morceau en a une).
- T13-toast (SHELL) : « Annuler » de 56 dp à droite (taille).
- S-g10 (SHELL) : ↶ immobile sur tablette (position).
- CS-8 (UI-RESTES) : même nombre de parties partout (« 12 mes. · 0:24 »).
- P-g8 (SESSION-SYNTH) : le drapeau sélectionne sans jouer.
- P-g5 (SESSION-SYNTH) : la piste Basse ouvre en notes seules.
- S-G4, S-g11, P-G1/S-g1, P-g11 (MIX-EXPORT) : glisser à côté du fader, pastille effets, trait d'automation depuis le
  bord, compte des lignes d'automation (glisser et compter).
- P-g14, S-g19/P-g16, S-g20 (MIX-EXPORT) : taille dans Mes fichiers, noms des pistes séparées sans accents, 24 bits
  sans « 32 flottants » caché (après un export complet).
- S-g18, Techno ch.3 « Déplier », textes phonk/grime/EN (TUTO-RESTES) : dans un tuto en cours.
- « Partie : A » caché en Pro pendant un tuto (RHYTHM-TETE, 360 dp, 200 %).
- TUTO-ECRANS 1-4 et 6 : bulle Clap sur une ligne, case au-dessus du panneau (fr, ja, ar, 200 %), S-g21, « Simple ou
  Pro ? » sans grand vide (place à l'écran).
- CS-9 (UI-RESTES) : une partie plus longue que sa scène boucle toute sa ligne (avec « ⟳ Partie » allumé).
- C12 (COMPO-SORTIE) : le haut de l'écran dit « en boucle » quand une partie boucle (dépend de « ⟳ Partie », que le robot
  ne sait pas lire).
- C8 (COMPO-SORTIE) : « Joue dans » ne montre que les parties du morceau ; C9 : « Prêt : <nom> · dans Musique/… »
  après un export.

## Écoute de Benjamin (son)

- KICK-STYLES, KICK-CORRIGE : le kick des styles et du nouveau morceau (les contrôles ci-dessus vérifient seulement
  que le style joue sans trou).
- SON-STYLES-3, SON-INTEGRATION M2, SON-NIVEAUX : timbre et niveaux des styles.
- SONS-D-OFFICE : le style choisi charge ses sons.
- SON-TUTO : les sons des guides.

## Sans geste (interne)

- STABLE-2 (tests instables, lots parallèles de la CI).
- BANC-SONS, FIX-BANC-SONS, OUTIL-ECOUTE, SON-REEL (banc et outils d'écoute).
- FIX-SONS-D-OFFICE, FIX-SESSION-SYNTH, FIX-SS2, FIX-SS3, FIX-UI-RESTES, FIX-UI-RESTES-2, FIX-UI-RESTES-3, FIX-M2
  (corrections de tests et de relecture).
- D3 (SHELL) : tenté, rien de visible.
- COMPO-SORTIE C10, C11, C13, C14 : non retenus.
