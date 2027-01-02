relu : 6b76aad4d0015a7bac4b783f437b6dd22d3310de

# Relecture neuve du lot C18T-28B

Lecture seule. Aucun test lancé, aucun son écouté : tout ce qui suit vient de la lecture du code, des tests, du rapport et des journaux. Le code a été relu sur 18861cc29c. De là à 6b76aad4d0, seuls six fichiers de `docs/` changent (le dernier commit ne touche que le rapport) : le code relu est celui de la tête.

## Le dernier changement : l'annulation de l'attente de ▶ (`RvmRemixPush.kt:52`)

Je n'ai pas trouvé de cas où elle annule à tort.
- Export ou capture : la fonction sort avant cette ligne, l'attente n'est pas touchée.
- Chanson posée ensuite : le morceau a de nouveau une chanson, la condition est fausse.
- Autre projet : `AppRoot.kt` (`switchProject`) vide les ViewModel et recrée l'écran ; l'attente repart de zéro.
- Elle n'agit que si le projet ouvert n'a plus de chanson : il n'y a alors plus rien à attendre.

## Constats

1. Moyen, déjà là, avoué au rapport (phrase 125). `SongSections.kt:139` : une chanson trop loin du tempo, découpée en parties, garde des bornes calculées avec le rapport brut. Ces bornes ne suivent donc pas ce qu'on entend.
2. Moyen, déjà là, avoué au rapport (phrase 144). `StemBoardRouter.kt:774` (`pieceSound`) : un bout pris par le sélecteur de sons pendant le calage n'attend pas et ne prévient pas. La phrase est tenue par le tableau des pistes, pas par ce chemin.
3. Mineur, déjà là, maintenant écrit dans les restes du rapport, justement (à côté de la phrase 180). `RvmUseSong.kt:42-89` et `RvmTogglePlay.kt:50-55` : ▶ pendant le chargement de la chanson A, puis choix direct de la chanson B sans retirer A. L'attente reste, B démarre seule une fois chargée. La phrase ne parle que de retirer ou de ■ ; aucun test ne couvre ce cas.
4. Mineur, dû au lot, avoué. `RvmStemBoard.kt:70` : tout le tableau attend pendant le calage, même pour un envoi qui n'en dépend pas.
5. Mineur, dû au lot, avoué (V1-012). `RvmTempo.kt:23` : une horloge MIDI qui bouge relance le calage de toute la chanson.
6. Rapport périmé : repris. L'en-tête cite les bonnes têtes fusionnées (toutes vérifiées dans l'historique), et la phrase fausse sur 97c9bb24c5 a disparu.
7. Liste « fichiers: » du rapport : repris dans 6b76aad4d0. Les 35 fichiers venus avec `eq/c18t-74` y sont. Comparé à l'intégration 8ddb2b7071, il ne manque plus aucun fichier hors `docs/`, et il n'y a pas de doublon.
8. Phrase sur les briques (125) : reprise dans 6b76aad4d0, juste : trop tôt si la chanson est bien plus lente que le morceau (vers la moitié pour 85 contre 174), trop tard dans l'autre sens.

## Journaux relus

- Self-test : vert, 401 verts, 0 rouge, 168 sautés ; son fichier de preuve porte bien 18861cc29c.
- Écoute en direct : 37 lignes « ok », aucune alerte.
- Garde transverse : 757 tests de l'appli, 0 rouge, mais « langues » rouge et sortie en erreur, comme le rapport le dit. Le résultat gardé montre un seul rouge, `noTranslationIsLeftUnused`, pour trois textes anglais de `tuto_house.json` : pas dû au lot.
- Tests ciblés : `BUILD SUCCESSFUL`. Le journal est coupé et les résultats ont été remplacés depuis : je n'ai pas pu y compter les 73 anciennes classes ni voir si les tests du modèle en faisaient partie.
- Le lot a bien 29 tests dans l'appli.

## Tests

- 57 : le test prouve que la copie est demandée, pas que la hauteur est gardée à l'oreille (avoué).
- 210 et les tests « control » passent sans la correction : attendu, le rapport le dit.

## Effet de la fusion

Aucun fichier du lot n'est changé par la fusion de c18t-74. Dans `RhythmViewModel.kt`, `RvmSampleJob.kt` et `RvmUndoDone.kt`, je n'ai vu aucun croisement avec le code du lot.

## Pas vérifié

- Les tests ciblés classe par classe, et le pré-vol.
- Les 5 captures rouges dites identiques à celles de la base.
- Le son réel (76, 211, 57) : la chaîne Kotlin vers moteur est cohérente à la lecture, rien de plus.
- `StemPlayer::retime()` (venu de 28A), pas relu en détail.
- Les autres fichiers Kotlin apportés par la fusion, seulement survolés.

Verdict : 0 bloquant, 0 grave
