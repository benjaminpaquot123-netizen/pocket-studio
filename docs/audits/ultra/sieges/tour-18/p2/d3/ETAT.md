# Tour 18, paquet 2, discussion 3 : état

Commit testé : `308c62f7447d11ffa23755ca7d52f796996da0ff` (appli et banc), figé jusqu'au « fini ». Aucune autre branche n'est fusionnée ici.
Les rapports du lot E écrivent `fa5fe232d` : c'est ce même code, plus les seuls textes de découpe de la discussion.

| Siège | État | Gestes | Création | Note |
|---|---|---|---|---|
| Ea | fini | 60 | finie | mission réussie, 6 fonctions notées sur 6 (REM-045 « en partie ») ; P040 tenue |
| Eb | fini | 61 | en partie | mission partielle selon le banc (manque le son), 6 sur 6 (MOR-033 et MOR-034 « en partie ») ; P037 tenue |
| Ec | coupé par le banc à 21 gestes, à rejouer au lot G | 21 | en partie | « rien ne change (5 écrans identiques) » : trois touches et deux glissés sans effet sur le même écran, faute de conduite du testeur et non du banc ; seules SYN-092 et ACC-007 jugées |
| Ed | fini | 90 | finie | mission partielle selon le banc (crête −0,4 dBTP pour −1 au plus), 6 sur 6 (REM-120 « en partie ») ; P099 non tenue |
| Ee | fini | 118 | en partie | mission partielle selon le banc (pad « Voix » : non ; le testeur a vu des bouts de voix sur 3 pads : à vérifier au tri), 6 sur 6 (REM-081 « en partie », REM-084 « pas jugé ») ; P078 tenue |
| Ef | fini | 96 | finie | mission partielle selon le banc (pad « Voix » : non ; même doute que Ee), 6 sur 6 (REM-048 et REM-058 « en partie ») ; P076 tenue |
| Fa | fini | 113 | finie | mission réussie, 6 fonctions notées sur 6, toutes « oui » ; P040 « pas vue » |
| Fb | fini | 118 | en partie | mission réussie, 6 sur 6 (MOR-037, MOR-040 et ACC-066 « en partie ») ; P037 et P038 « pas vue » ; maladresse « partir au milieu d'une action » non faite |
| Fc | fini | 62 | finie | mission partielle selon le banc (premier son en 3 gestes, visé 1), 6 sur 6 (LIV-083 « en partie » : changer le son d'un pad efface son mode, son groupe et son volume, vu 2 fois) ; P069 et P070 « pas vue » |
| Fd | fini | 107 | finie | mission partielle selon le banc (aucun réglage du son trouvé en Simple), 6 sur 6 (SYN-023 « en partie ») ; P028 non tenue |
| Fe | fini | 70 | finie | mission partielle selon le banc (pad « Voix » : non, posé puis annulé par le testeur), 6 sur 6 (REM-078 « non », vu 2 fois) ; P120 non tenue pour « → Pad » |
| Ff | fini | 90 | finie | mission réussie, 6 sur 6, toutes « oui » ; P084 tenue |

Reste à jouer : le rejeu de Ec au lot G (siège Ga, brief `briefs/Ga.txt`, même brief avec le seul dossier changé).

## Lot E
- Self-test vert : 369 verts, 0 rouge, 136 sautés. Banc : 14 min 58, `--max-workers=3`, aucun fichier hors des sièges, aucun plantage, aucun gel.
- Contrôle après les 3 premiers sièges : 1 arrêt par le banc sur 3 (Ec), le lot continue.
- `incidents-lot.tsv` est vide (aucun geste groupé dans une même commande), mais des gestes sont partis à plusieurs dans un même message, sans lecture de l'écran entre eux. Avoués dans les rapports : Ea (groupes de 2 à 5), Eb (#6-7), Ed (#10), Ee (#82), Ef (#41-42, #71, #94, #96). À savoir au tri.
- Consigne de conduite ajoutée au brief, pas la même pour tous : a, b et c l'ont reçue sans l'avertissement « 5 écrans identiques = siège fermé » ; f avec cet avertissement ; d et e avec, en plus, « un seul appel par message ».
- Coût : environ 44,8 $, discussion comprise, estimé d'après les jetons avec un tarif supposé (`get_session` ne donne pas de prix). Sous les 45 $, mais de justesse : l'estimation ne permet pas de l'affirmer au dollar près.

## Lot F
- Self-test vert : 369 verts, 0 rouge, 136 sautés. Banc : 14 min 26, `--max-workers=3`, aucun fichier hors des sièges, aucun plantage, aucun gel, aucun siège coupé.
- Les rapports du lot F écrivent `327f92140` : même code, plus les seuls textes du lot E.
- `incidents-lot.tsv` est vide. Écarts avoués, malgré la consigne « un seul appel par message » : Fa (écrans 5, 88-89 et la fin), Fb (50-51, 115-116), Fc (gestes 3 et 4), Fd (écrans 1, 13-14, 80), Fe (geste 5), Ff (écran 21, et un `head` sur `mesures.json` après `fin`).
- À vérifier au tri : Fd dit que « Compris » a été refusé quatre fois (« un autre élément est par-dessus ») alors que l'image montre le bouton découvert ; Fa a deux défauts marqués `banc?` (rythme, son).
- Consigne de conduite ajoutée au brief : la même pour les six sièges.
- Coût : environ 51 $, même estimation à tarif supposé (total à ce stade : environ 96 $).
