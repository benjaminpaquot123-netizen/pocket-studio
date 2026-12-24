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

Reste à jouer : lot F (6 sièges), puis le rejeu de Ec au lot G.

## Lot E
- Self-test vert : 369 verts, 0 rouge, 136 sautés. Banc : 14 min 58, `--max-workers=3`, aucun fichier hors des sièges, aucun plantage, aucun gel.
- Contrôle après les 3 premiers sièges : 1 arrêt par le banc sur 3 (Ec), le lot continue.
- `incidents-lot.tsv` est vide (aucun geste groupé dans une même commande), mais des gestes sont partis à plusieurs dans un même message, sans lecture de l'écran entre eux. Avoués dans les rapports : Ea (groupes de 2 à 5), Eb (#6-7), Ed (#10), Ee (#82), Ef (#41-42, #71, #94, #96). À savoir au tri.
- Consigne de conduite ajoutée au brief, pas la même pour tous : a, b et c l'ont reçue sans l'avertissement « 5 écrans identiques = siège fermé » ; f avec cet avertissement ; d et e avec, en plus, « un seul appel par message ».
- Coût : environ 44,8 $, discussion comprise, estimé d'après les jetons avec un tarif supposé (`get_session` ne donne pas de prix). Sous les 45 $, mais de justesse : l'estimation ne permet pas de l'affirmer au dollar près.
