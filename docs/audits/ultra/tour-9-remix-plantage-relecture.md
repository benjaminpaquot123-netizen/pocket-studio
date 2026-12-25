# Tour 9 : relecture neuve du lot REMIX-PLANTAGE (2026-12-17)

Relecture à l'aveugle par un sous-agent neuf (diff `b68c3503..` sur `app/`, `SeparationJob.kt`, `docs/lots/REMIX-PLANTAGE.md`).

Verdict : OK, aucun défaut bloquant.

1. Course signalée : le marqueur était posé quand l'état valait encore « au repos » ; un écran Remix créé à cet instant (`RemixViewModel` appelle `recover()`) aurait affiché « interrompue » à tort. **Corrigé** : l'état passe « occupé » (`DownloadingModel(0f, name)` ou `Decoding(name)`) avant la pose du marqueur (`SeparationService.kt`).
2. Course déjà existante, élargie : après « Annuler », l'état `Cancelled` n'est plus « occupé » alors que le travail finit encore ; un `recover()` pendant cette attente dirait « interrompue ». Gêne faible, non traitée dans ce lot (à noter pour un lot Remix).
3. Fin normale, échec, annulation, appareil non pris en charge, génération en cours : le `finally` efface le marqueur. Refus « service occupé » et simple téléchargement du modèle : aucun marqueur posé.
4. Test sain (serveur libéré, attente bornée, `@After` remet tout à zéro). Suggestion appliquée : le test vérifie aussi que l'échec du téléchargement efface le marqueur.
5. Règles : code et commentaires en anglais ; données de test factices ; aucun nom de chanson, lien ni audio dans git.
