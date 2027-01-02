# REP-BANC-REJEUX : un seul self-test pour tous les rejeux d'un paquet

Rôle : CORRECTEUR (banc). Branche `eq/rep-banc-rejeux`.
Base : tête finie de REP-BANC-SCRIPTS (`origin/eq/rep-banc-scripts` f5bc8a84b) + intégration du moment. Si BANC-SCRIPTS pousse une correction, fusionne sa tête avant ton « fini ». Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; raison et mesures : `docs/audits/ultra/METHODE-RAPIDE.md` (réglage R2).

## Défaut
`scripts/bench/rejeu-defauts.sh` joue six rejeux à la fois et redemande un self-test complet à chaque série (lignes 65 et 72 avant BANC-SCRIPTS) : la porte d'un paquet paie plusieurs fois le même self-test.

## Phrases d'acceptation
1. Les 13 rejeux se jouent derrière un seul self-test, dont le tampon nomme tous leurs dossiers.
2. Un tampon copié d'ailleurs, d'un autre commit, ou qui ne nomme pas le dossier joué reste refusé.
3. Un self-test rouge empêche tous les rejeux, comme aujourd'hui.
4. Le nombre de rejeux joués et leur verdict sont les mêmes qu'avant (aucun rejeu sauté).

## Fichiers permis
`scripts/bench/rejeu-defauts.sh`, `scripts/bench/selftest.sh` et leurs seuls tests existants (`git ls-files scripts | grep -i 'test.*\(rejeu\|selftest\)'`). Interdits : `lots-ouverts.sh` (REP-BANC-RELAIS), `entree-paquet.sh`, `porte-paquet.sh`, `ci.yml`. Hors liste = « bloqué ».

## Preuves
Commit « rouge: … » puis « vert: … ». Self-test et 13 rejeux verts, `scripts/bench/controles-rapides.sh` vert, durée avant et après écrite dans le « fini ». Relecture neuve en dernier, qui cherche surtout comment un faux tampon pourrait passer.
