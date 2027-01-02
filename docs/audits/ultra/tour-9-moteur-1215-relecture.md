# Relecture tour-9 moteur-1215
Relu : d61c9426
Périmètre : diff 0fdbdf9c3..5d33865a (AudioHost.h/.cpp, JniBridge.cpp, moteur_v21_output.cpp, rapport). moteur_v21_output compilé seul (g++ -Wall -Wextra -Werror -O2) : « all passed », test M3 compris.

Ce qui tient :
- Codes de l'enum 0 à 6 inchangés ; MMapDenied=7 et NoMMapOnPhone=8 ajoutés à la fin, kLastFallback sur le dernier ; le test verrouille 6, 7, 8.
- fallbackReason : OpenFailed d'abord, puis SharedAsked ; partagé sans MMAP → MMapDenied si le téléphone gère MMAP, sinon NoMMapOnPhone ; partagé avec MMAP → ExclusiveRetryFailed / ExclusiveRefused comme avant ; branche exclusive inchangée. Les anciennes assertions passent mmapUsed=true : aucune cassée.
- Callback audio : rien d'ajouté. Le champ s'écrit à l'ouverture (AudioHost.cpp:113/120) et se lit dans info() en atomique relaxed (AudioHost.cpp:592). Ni verrou, ni allocation, ni log, ni JNI.
- JNI : taille du tableau par sizeof(values), index 18 cohérent (JniBridge.cpp:1101).
- Kotlin : StreamInfo.fromArray (NativeEngine.kt:1329-1348) lit 0 à 17, getOrElse au-delà de 13 : le tableau plus long ne casse rien.
- f073d91f et d61c9426 (docs seuls ; d61c9426 raccourcit le nom de classe de la ligne « chemin: ») : le test cité existe (BugReportTextTest.kt:56, saysEverythingInFrench) et vérifie la ligne du flux du rapport de bug ; le rapport dit toujours vrai.

Remarques :
- mineur, rapport : BugReportTextTest construit StreamInfo directement (BugReportTextTest.kt:45), sans fromArray : il garde le texte de la ligne, pas la lecture du tableau.
- mineur, AudioHost.h:47 : « partagé sans MMAP » est attribué au téléphone ; une sortie Bluetooth/USB sans chemin MMAP donnerait le même texte. Un texte plus prudent serait mieux.
- mineur, AudioHost.h:47 : avec retryFailed et sans MMAP, ExclusiveRetryFailed s'efface derrière MMapDenied (choix figé par le test ; l'essai raté reste dans le journal).
- mineur, AudioHost.h:30 : le commentaire « Order: the first that applies » ne suit plus l'ordre de l'enum (documentaire).
- mineur, NativeEngine.kt:1347 : l'index 18 n'est pas encore lu côté Kotlin (hors périmètre, signalé au chef).

Verdict : 0 bloquant, 0 grave
