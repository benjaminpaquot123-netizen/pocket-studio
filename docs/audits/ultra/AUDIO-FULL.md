# AUDIO-FULL : pourquoi le téléphone refuse le chemin audio rapide

Fiche FABLE-AUDIO-FULL, branche `eq/fable-audio-full`, 2026-12-11.
La première section est mesurée sur le téléphone de Benjamin. Le reste a été écrit avant, à partir du code et de la documentation.

## Résultat mesuré sur le téléphone (v31, 2026-12-11 14:22, haut-parleur, rien de branché)

Rapport « Moteur seul » 0.22.31 afa5792, Xiaomi 2611FPNFAG, Android 17. Mon hypothèse de départ était fausse : le téléphone n'interdit pas le chemin direct sur le haut-parleur.

1. Demandé : AAudio exclusif, basse latence, 48000 Hz, float, 2 canaux.
2. Obtenu : AAudio partagé, basse latence, 48000 Hz, float, MMAP non, rafale 192, tampon 384 (capacité 1536) ; le téléphone annonce une rafale native de 144 et « audio pro : oui ».
3. La règle du téléphone autorise le MMAP et l'exclusif sur le haut-parleur, le Bluetooth A2DP et l'USB ; elle les interdit sur le casque filaire. MMAP supporté : oui, activé : oui.
4. Pourtant les 8 réglages essayés (float, 16 bits, 32 bits, fréquence libre, usage jeu, partagé) retombent tous sur le chemin normal, même en partagé : c'est l'ouverture du chemin direct elle-même qui échoue côté système, pas un de nos réglages, ni une autre appli qui tiendrait l'exclusif.
5. Raison exacte : pas encore connue. Android retombe en silence sur le chemin normal sans donner le code d'erreur à l'appli.
6. Charge : 0 coupure sur les 3 morceaux ; pire bloc 94 % (techno), 71 % (acid techno), 94 % (pop) ; charge moyenne 41 %, 38 %, 54 % ; tampon pop 576 → 384.
7. Retard mesuré : 86 ms, pour un tampon de 384 échantillons (8 ms) : presque tout le retard vient donc du téléphone après l'appli (traitements du son), pas de notre tampon.
8. Prochaine astuce, côté Benjamin (gratuite) : couper les effets sonores du téléphone (Dolby Atmos, « Son Xiaomi », son spatial) dans Réglages › Son, puis refaire un passage. Piste plausible, pas prouvée : ces effets s'accrochent à la sortie normale et peuvent empêcher le chemin direct. **Écartée (2026-12-11)** : Benjamin confirme que Dolby Atmos et le son Xiaomi étaient déjà coupés pendant le passage v31.
9. Prochaine astuce, côté code (petit lot) : un essai de plus avec « MMAP obligatoire » (plus de repli silencieux, donc l'erreur du système remonte dans le rapport), un essai en 24 bits (le format matériel lu est i24), et la lecture des lignes de journal AAudio de l'appli pendant l'essai.
10. Le casque filaire est écarté (interdit par le téléphone) ; une sortie USB reste une piste sérieuse (autorisée).

## Essais ajoutés pour la v32 (2026-12-11, codés, pas encore joués sur le téléphone)

Le rapport « Moteur seul » garde ses 3 morceaux et sa section « Sortie audio ». Trois ajouts :

1. **Essai « MMAP obligatoire »** (`mmap-obligatoire-float-48000`, `mmap-obligatoire-i24-auto`, `mmap-obligatoire-partage`) : le temps d'une ouverture, l'appli dit au système « MMAP ou rien » (règle 3, toujours), puis remet la règle d'avant. Le système ne peut plus se replier en silence : il rend son code d'erreur, écrit dans le rapport (numéro et texte, par exemple « -889 (ErrorUnavailable) »).
2. **Essais 24 bits** (`i24-auto-media`, `i24-48000-media`) : le format que le matériel dit utiliser, demandé en exclusif.
3. **Journal audio de l'appli** : les lignes audio du journal du téléphone écrites par notre appli pendant les essais (200 au plus). Les lignes du service audio du système lui-même ne sont pas lisibles par une appli.

Le tableau des essais dit pour chacun : demandé, obtenu (MMAP, mode, bloc, fréquence, format et format matériel), code système. Sous le tableau, en clair : quel essai obtient MMAP exclusif, lequel obtient le MMAP sans l'exclusif, ou « Aucun essai n'obtient le MMAP. »

À lire dans le prochain rapport : le code des trois essais « MMAP obligatoire ». Si `mmap-obligatoire-partage` passe et pas les deux autres, seul l'exclusif est refusé ; si aucun ne passe, c'est l'ouverture MMAP elle-même, et le code dit de quel côté chercher.

Non vérifié ici : la partie native ne tourne que sur Android (aucun test automatique) ; la mise en forme du rapport, elle, a ses tests (21 dans `MoteurSeulAudioTest`).

## Rapport reçu le 2026-12-11 17:17 : c'est encore la v31, pas la v32

- Le rapport envoyé comme « v32 » porte la version 0.22.31, commit afa5792 : c'est la v31. Preuves : les 8 essais d'avant seulement, aucun des 5 nouveaux, aucune colonne « Code système », aucun journal audio.
- Les 5 nouveaux essais n'ont donc pas encore tourné sur le téléphone : rien à dire sur « demandé / obtenu / code système » ni sur le journal.
- Ce second passage v31 (17:14, haut-parleur) confirme le premier : AAudio partagé, MMAP non, bloc 192, tampon 384, format matériel i24, règle du haut-parleur « autorisé », les 8 essais sans MMAP.
- Chiffres du second passage : 0 coupure ; latence 83,8 / 86,2 / 83,8 ms ; charge moyenne 45,8 / 39,0 / 51,6 % ; pire bloc 87,0 / 76,6 / 113,7 % (techno / acid techno / pop). Le morceau pop dépasse une fois son bloc sans coupure audible : le tampon de 2 blocs l'absorbe.
- Voie rapide accessible ou non : toujours inconnu. Il faut un passage avec la vraie v32 (le rapport doit afficher 0.22.32 et le tableau à 9 colonnes).

## Pour Benjamin, en 5 lignes (écrit avant la mesure ; les lignes 1 et 3 sont démenties par le résultat ci-dessus)

1. Le son passe par le chemin « normal » du téléphone au lieu du chemin « direct », et c'est très probablement Xiaomi qui interdit le chemin direct sur le haut-parleur : aucune appli ne peut forcer ça.
2. Les réglages essayés dans la v30 ne pouvaient rien changer : ils ne comptent pas dans cette décision du téléphone.
3. La vraie piste, c'est la sortie : un casque filaire ou une sortie USB a souvent droit au chemin direct quand le haut-parleur ne l'a pas.
4. Le rapport « Moteur seul » dit maintenant noir sur blanc ce que l'appli demande, ce qu'elle obtient, et pourquoi c'est refusé ; il essaie aussi 8 réglages d'un coup.
5. Le chemin direct baisse le retard du son, pas la charge du moteur : les blocs à 88-107 % sont un autre sujet.

## Ce que Benjamin devra tester

Dans une version qui contient cette branche : Plus › Moteur seul, trois passages, et m'envoyer le rapport à chaque fois.

1. Sur le haut-parleur du téléphone, rien de branché.
2. Avec un casque filaire branché (adaptateur USB-C ou prise jack).
3. Avec une carte son ou un casque USB, s'il en a un.

À lire dans le rapport, section « Sortie audio » : la ligne « Cause », la ligne « Sorties où le téléphone autorise le MMAP » et le tableau des réglages essayés. Le Bluetooth ne sert à rien ici : il n'a jamais le chemin direct.

## Cause la plus probable (hypothèse d'avant la mesure, démentie : la règle du haut-parleur est « autorisé »)

Le téléphone (2611FPNFAG, famille Xiaomi 18, HyperOS sur Android 17) répond « AAudio partagé, MMAP non, bloc 192, tampon 384 ».

- Dans AAudio, « exclusif » n'existe que sur le chemin MMAP. Sans MMAP, la demande d'exclusif retombe toujours en partagé. Donc la seule question est : pourquoi pas de MMAP ?
- La règle MMAP vient du constructeur (couche matérielle audio), sortie par sortie. Si elle dit « jamais », elle passe avant la demande de l'appli : forcer le MMAP depuis l'appli ne peut pas gagner.
- Un bloc de 192 échantillons avec un tampon de 384 ressemble à une piste rapide (FAST) déjà accordée sur le chemin normal. Les 84 ms seraient alors le retard annoncé par le téléphone lui-même (traitements du son du constructeur sur le haut-parleur), pas un mauvais réglage de l'appli.

Ce qui compte dans la décision MMAP côté AAudio : la règle du téléphone, le mode « basse latence », un format PCM, pas d'identifiant de session. L'appli remplit déjà ces quatre conditions.
Ce qui ne compte pas : la fréquence, le nombre de canaux, l'usage (Media ou Game), le micro.

## Classement des astuces

| Rang | Astuce | Chance sur ce Xiaomi | Preuve | État |
|---|---|---|---|---|
| 1 | Changer de sortie : casque filaire ou USB | 50 à 60 % | La règle MMAP se lit par type de sortie depuis Android 16 (`AAudio_getPlatformMMapPolicy`) ; les constructeurs la ferment d'abord sur le haut-parleur | Diagnostic codé : il liste la règle de chaque sortie |
| 2 | Format 16 bits ou 32 bits au lieu de float | 10 % | Certaines couches matérielles n'ouvrent le MMAP que dans leur format natif | Essayé par le diagnostic (3 essais), pas appliqué au vrai flux |
| 3 | Fréquence laissée au téléphone, sans conversion | 5 % | La fréquence n'entre pas dans la décision ; Oboe ouvre déjà le flux interne sans fréquence imposée en basse latence | Essayé par le diagnostic ; c'était le changement v30, sans effet |
| 4 | Usage « Game » | moins de 5 % | L'usage n'entre pas dans la décision MMAP | Essayé par le diagnostic ; changement v30, sans effet |
| 5 | Forcer le MMAP depuis l'appli | 0 % si la règle dit « jamais » | AOSP : la règle système « jamais » écrase celle de l'appli | Non codé |
| 6 | Batterie sans restriction, mode jeu | 0 % | Ne touchent pas au chemin audio | Déjà essayé par Benjamin, sans effet |
| 7 | Monter la version d'Oboe (1.11.0 vers 1.11.2) | 0 % | Aucune règle spéciale Xiaomi sur le MMAP dans Oboe | Non fait |
| 8 | Débloquer le téléphone (root) pour changer la règle | marche, mais exclu | Cas connu sur une tablette Xiaomi | Exclu |

Les pourcentages sont des estimations, pas des mesures.

## Ce qui est codé

Aucun réglage du vrai flux de sortie n'a changé : rien ne justifie d'en changer un à l'aveugle, et les astuces 2 à 4 sont essayées sans risque par le diagnostic. Si un essai obtient le MMAP sur le téléphone, le rapport le nomme et ce réglage s'appliquera dans un lot suivant.

- `engine/src/main/cpp/android/AudioDiagnostic.cpp` : `AudioHost::outputDiagnostic`. Écrit ce qui est demandé, ce qui est obtenu (partage, mode, fréquence, format, canaux, bloc, tampon, MMAP, retard annoncé), la règle MMAP du téléphone pour chaque sortie (haut-parleur, casque filaire, Bluetooth, USB), les propriétés système lisibles, puis ouvre et referme 8 flux d'essai jamais démarrés (aucun essai si la sortie tient déjà le MMAP exclusif). Hors du thread audio ; rien sous `core/`.
- `engine/src/main/cpp/android/JniBridge.cpp` : la fonction est reliée à la classe de BenStudio Test (`MoteurNatif`), pour ne pas toucher `NativeEngine.kt`.
- `app/src/benTest/java/com/pocketstudio/bentest/MoteurSeul.kt` : la section « Sortie audio » du rapport (Demandé, Obtenu, Cause, sorties autorisées, téléphone, tableau des essais, détail brut). `Robot.kt` : une ligne pour la joindre au rapport.
- `app/src/test/java/com/pocketstudio/bentest/MoteurSeulAudioTest.kt` : 16 tests.

Les 8 essais : float 48000 (réglage actuel), float 48000 sans conversion, float fréquence libre, float fréquence libre en usage jeu, float fréquence libre en partagé, 16 bits 48000, 16 bits fréquence libre, 32 bits fréquence libre.

## Vérifications

- Tests `MoteurSeul*` : 48 sur 48 verts.
- `scripts/bench/garde-transverse.sh` : vert (14 classes, 550 tests), joué avant les trois retouches de la relecture.
- Relecture neuve : rien de grave ; trois points durcis (pas d'essai quand la sortie tient déjà l'exclusif, une propriété vide n'est plus lue comme « interdit », pas de vieux diagnostic après un passage arrêté tôt).
- `./scripts/host-tests.sh` : vert.
- `./gradlew :engine:assembleDebug` : vert.
- Pas vérifié : rien n'a tourné sur un vrai téléphone ; le code natif du diagnostic n'a aucun test automatique (il ne tourne que sur Android).

## Sources

- AAudio, décision MMAP (AOSP) : https://android.googlesource.com/platform/frameworks/av/+/refs/heads/main/media/libaaudio/src/core/AudioStreamBuilder.cpp
- AAudio et MMAP côté constructeur : https://source.android.com/docs/core/audio/aaudio
- Conception de la latence, piste rapide : https://source.android.com/docs/core/audio/latency/design
- Référence NDK (règle MMAP par sortie) : https://developer.android.com/ndk/reference/group/audio
- Oboe, MMAP refusé selon l'appareil : https://github.com/google/oboe/issues/748 , https://github.com/google/oboe/issues/1571 , https://github.com/google/oboe/issues/724
- Tablette Xiaomi avec la règle MMAP à « jamais » : https://github.com/hrydgard/ppsspp/pull/22769
- Identification du téléphone : https://www.gizchina.com/xiaomi-phones/xiaomi-18-just-showed-up-in-the-imei-database
