# AUDIO-FULL : pourquoi le téléphone refuse le chemin audio rapide

Fiche FABLE-AUDIO-FULL, branche `eq/fable-audio-full`, 2026-12-11.
Rien de ce document n'a encore été mesuré sur le téléphone de Benjamin : ce sont des lectures de code et de documentation. Le diagnostic codé ici sert justement à trancher.

## Pour Benjamin, en 5 lignes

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

## Cause la plus probable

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
