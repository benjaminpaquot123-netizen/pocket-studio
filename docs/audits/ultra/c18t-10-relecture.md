# Relecture du lot C18T-10
relu : 39b62d2c63b6d5f6869f3a279f2c82a46b0d69e7

Deuxième passe : `git diff 2af73052 HEAD` ne contient qu'un test et le rapport, aucun code d'appli. Lecture seule, aucun Gradle lancé par moi.

## Constats restants
1. **Moyen, mesuré par l'auteur, ouvert (lot à part)** : `record/RecordBar.kt:191` et `RunningBar`. À 336 dp de barre et 200 %, elle passe de 147 à 267 dp au départ d'une prise (+120), contre 190 à 267 avant le lot (+77).
   - 336 dp, c'est la largeur de la barre sur le téléphone de 360 dp, celui du défaut ajouté : le rapport ne le dit pas.
   - Hérité pour la hauteur de la prise, aggravé de 43 dp pour le saut. Le rapport le dit juste.
   - La phrase « les touches se voient entières et se jouent » n'est prouvée qu'au repos : `phone360At200` ne lance aucune prise. Pendant la prise, les touches sont sans doute encore coupées, comme avant : la page ne glisse que de la hauteur de la barre des pistes (`synth/SynthScreen.kt:501`). Déduit du code, non mesuré. À écrire à côté de la phrase dans le rapport.
   - Pas grave à mes yeux : le repos est réparé, et la barre de prise n'est pas plus haute qu'avant.
2. **Mineur, ouvert** : `generate/GenerateScreen.kt` (Checking). Après « Annuler », rien ne change à l'écran avant la fin du fichier en cours. Le rapport dit le délai, pas l'absence de retour visuel.
3. **Mineur, déclaré** : `analysis/Spectrum.kt:83`. Un ronflement de 50 Hz peut s'afficher comme un sol grave (vu en simulation).
4. **Mineur, déclaré en partie** : `C18t10AccordeurTest` ne joue que des sons de synthèse. L'octave trop haute quand la 2e harmonique domine (déjà là avant le lot) n'est pas au rapport.
5. **Mineur, ouvert** : `generate/GenerateScreen.kt`. La question se ferme si le téléphone tourne ; rien n'est perdu.

## Constats fermés
- **Ancien 2 (arrêt non prouvé)** : fermé. `aCancelledCheckStopsAndKeepsTheModel` appelle le vrai `verify` après `cancel()`, avec un modèle abîmé. Sans la relecture de `cancelled`, `verify` rend `false` et supprime le modèle. Le résultat rouge sur le disque (« expected null, but was:<false> ») colle avec ce cas. Limites : annulation posée avant le premier fichier, pas entre deux ; l'arrêt entre la vérification et la fabrication n'est pas testé, et le rapport le dit.
- **Ancien 7 (hindi)** : retiré, c'était une erreur de ma part. Les questions voisines ont la même forme (« ये साउंड डिलीट करें? », « ये टेक फेंक दें? », et une dizaine d'autres).
- **Ancien 8 (`RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`)** : hérité, confirmé par lecture. À 130 %, la barre au repos suit le même code qu'avant (la branche neuve commence à 150 %), et le test échoue avant de jouer une note. Le rapport dit vrai et explique l'absence dans « tests: ». Ce rouge reste à trancher par le chef.

## Preuves vues sur le disque
- Mesures avec le `RecordBar.kt` de la base (190, 86 et 91 au repos ; 267 et 225 en prise) : conformes au rapport.
- Self-test : 391 verts, 0 rouge, 168 sautés.
- Capture du Clavier à 200 % sur 360 dp : touches entières au repos.

## Non vérifié
- Aucune trace sur le disque : les mesures avec le `RecordBar.kt` du lot (147 colle avec le code), le passage vert du nouveau test, le rejeu du rouge hérité avec `cea5f6f1`.
- La cause donnée au rouge hérité (l'en-tête), les touches pendant une prise à 200 %, vrai téléphone et vraie basse, CI, fusion avec C18T-01.

Verdict : 0 bloquant, 0 grave
