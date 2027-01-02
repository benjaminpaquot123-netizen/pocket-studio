# Décisions : REP-DECOUPE-APPROOT (2026-12-29)

- **Un objet `Shell` porte l'état partagé, pas des paramètres.** Raison : un lot qui a besoin d'un état de plus écrit dans son fichier, sans rouvrir `AppRoot.kt`. Prix : 249 noms dans `AppRootShell.kt`. Retour arrière : le commit de la découpe, seul.
- **Chaque morceau est `@NonRestartableComposable`.** Raison : une lecture y redessine la même portée que le code écrit sur place (seule exception connue, la barre du haut : voir le rapport). Retour arrière : retirer l'annotation, morceau par morceau, si une mesure le demande.
- **Le corps des morceaux n'est ni rangé ni raccourci.** Raison : la preuve « identique » ne tient qu'ainsi ; nettoyer viendra avec les lots qui touchent chaque écran.
- **`rememberPadSoundPicker` devient `rememberPadFileImport`.** Raison : il ouvre les fichiers du téléphone, il ne choisit aucun son de l'appli ; la règle « un seul choix de sons » reste intacte. Retour arrière : le commit « vert ».
- **Position gardée par Android (`rememberSaveable`) : les clés automatiques changent.** Conséquence : un écran mis de côté par Android juste avant la mise à jour rouvre à son état de départ, une seule fois. Les projets ne sont pas concernés.
