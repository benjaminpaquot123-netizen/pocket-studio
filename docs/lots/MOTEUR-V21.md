# MOTEUR-V21 : rapport court

Source : rapport BenStudio Test v21 (commit baeac22be), téléphone de Benjamin, haut-parleur.
Fichier du cœur hors liste touché pour E3 : `engine/src/main/cpp/core/Engine.cpp` (boucle des commandes de `Engine::process`).

| Défaut | État | Ce qui a changé | Preuve |
|---|---|---|---|
| E1 sortie partagée, 192 x 5 | tenté (pas de téléphone ici) | `AudioHost` : l'ouverture en exclusif réessaie deux fois (20 ms, 50 ms) quand l'appareil rend un flux partagé (point d'accès encore pris par le flux qu'on vient de fermer), puis garde le partagé et écrit la raison dans le journal du moteur (hors callback). Les décrochages du démarrage d'un flux (chaque mesure de latence rouvre les flux) ne font plus grossir le tampon (fenêtre de 500 ms) ; un test de latence repart du réglage de l'utilisateur (2 rafales). | `engine/host-tests/moteur_v21_output.cpp` (appareil simulé : 2 → 5 rafales avant, reste à 2 après ; repli partagé avec ligne de journal) |
| E2 freq shift 179 % | fait | `FreqShifter` : oscillateur calculé une fois par bloc puis tourné à chaque échantillon (plus de cos et sin par échantillon), filtres de Hilbert en quatre voies. | `moteur_v21_freqshift.cpp` : même son (écart < 2e-5, soit −94 dB, 14 réglages), coût < 0,6 fois l'ancien |
| E3 pics 103 à 140 % | fait sur l'hôte, tenté sur le téléphone | Mesure (minimum par bloc sur 2 ou 3 passages de `ps_live`, 6 styles) : le pire bloc qui revient, dans tous les styles, est vers 1 s, quand les commandes qui chargent le morceau arrivent (milliers de pas, instruments, effets ; 400 à 600 µs sur l'hôte, quelques ms sur le téléphone). Un callback en direct s'arrête maintenant d'appliquer des commandes quand les commandes d'un chargement (transport, pistes, pas, réglages de synthé) ont pris 20 % du temps du bloc ; le reste attend le callback suivant (une scène préparée reste prise d'un bloc). | `moteur_v21_loadburst.cpp` : 4000 commandes coûteuses, pire callback 1761 à 2274 µs avant (bloc 1333 µs), 357 µs après, tout appliqué à la fin. Banc 192 trames ×3 : deep house 29,6 %, grime 58,4 %, industrial 27,2 % (sous 100 %) |
| E4 écart 4,7 blocs | hors moteur (mesure du téléphone) | Le pire callback du moteur mesuré sur le téléphone vaut 140 % d'un bloc (5,6 ms) : il ne retarde le suivant que d'environ 1,4 bloc, pas de 4,7 (18,7 ms). L'écart vient du chemin de sortie partagé (mixeur du système, tampon de 5 rafales), soigné par E1 ; à revoir au prochain BenStudio Test. | lecture du rapport v21 |
| E5 règles du thread audio | fait | Rien d'alloué, aucun verrou, aucun journal ni appel JNI dans le callback : la nouvelle boucle lit seulement l'horloge (sans verrou) ; le journal d'E1 s'écrit à l'ouverture du flux, hors callback. | relecture neuve (dernier commit) |

Risques restants :
- Réglages de mixage : 1024 par callback coûtent environ 0,7 ms sur l'hôte (`Mixer::updateTargets`) et `engine_tests` impose ces 1024 ; les plafonner demande un autre lot (`Mixer.cpp`, `engine_tests.cpp`).
- Relecture (mineur) : le test de latence garde maintenant le tampon appris (corrigé, 8353d54f) ; loadburst prend le meilleur de trois passages en direct.
