relu : 4575c3cb0

# Relecture neuve : lot REP-COUPE

Faite par un sous-agent qui n'a pas écrit le code, par lecture seule (tests non lancés par lui, écran réel et TalkBack non regardés). Six passages.

1. Premier passage : 1 grave et 7 mineurs. Le grave : changer de piste écrasait le bout de l'autre piste ; corrigé. Les mineurs sont corrigés ou notés au rapport ; trois restent des preuves partielles (T15-R11, T15-R7, T15-R2).
2. À 651bddf0 : 1 grave (N1) et 5 mineurs. N1 : le passage suivi d'une piste à l'autre était écrit dans le projet et revenait en bouts fantômes à la réouverture. Rouge 7dd130d0, vert 32c954bd : regarder une piste n'écrit plus rien.
3. À 3c4713d1 : N1, N4, N5, N6 corrigés ; 3 mineurs neufs. P1 (« Annuler » depuis la première piste montrait un autre bout) : rouge f4531b21, vert 5a618cde. P3 (une espace) : corrigé.
4. À 7020c126 : P1 et P3 corrigés, aucun défaut neuf.
5. À 930c7f26 : liste des fichiers du rapport vraie et complète, code inchangé depuis 7020c126.
6. À 4575c3cb0, par un autre sous-agent neuf, pour la seule ligne changée : « म्यूट » devient « चुप » dans `i18n/hi/rep_coupe.json` (rouge de F58HindiSimpleTest au pré-vol du paquet 43). Sens, accord et cohérence justes, aucun défaut.

## Restes mineurs, écrits au rapport

- P2 (`CutModel.kt`, `sent`) : un envoi refusé depuis une piste seulement regardée y pose quand même le passage ; l'ancien bout reste à l'atelier.
- N3 (`CutModel.kt`, `settle`) : après « Annuler », déplacer le bout revenu peut faire un double à l'atelier, jamais une perte.
- N2 : à la réouverture, chaque piste retrouve son propre bout (choix écrit dans `docs/decisions/rep-coupe.md`).

Verdict : 0 bloquant, 0 grave
