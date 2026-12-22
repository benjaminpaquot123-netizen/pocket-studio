# Relecture neuve : lot REP-ASSISTANT

relu : 90e37fb0

Deux relecteurs neufs, qui n'ont pas écrit le code ; lecture seule, aucun test lancé par eux. Le premier a lu le lot entier, `07d3a80d..f56bd09c`. Le second a lu l'écart `f56bd09c..90e37fb0` (textes seulement, code identique) : liste de fichiers exacte ; son seul point bloquant, la ligne « relu : » restée à f56bd09c, est réglé ici.

- Phrases d'acceptation des 13 défauts relues face au code : aucune non tenue.
- Autres écrans : `PlainWordsLines` sans rôle garde l'ancien comportement (panneau du tuto) ; table coréenne des notes dans le bon ordre.
- Traductions : 5 clés neuves dans les 14 langues, coréen poli, aucun doublon.
- Tests anciens : les trois sièges de l'assistant sont plus stricts, aucun affaibli.
- Fichiers tous dans la liste ; ni audio, ni secret, ni donnée privée, ni nom de modèle.

Mineurs (notés, pas corrigés) :
- `DefaultNames.kt` : en français, une piste que l'utilisateur nomme lui-même « Loop » ou « Double » s'affiche « Boucle » ou « Doublure », comme les autres noms d'office ; le nom enregistré ne change pas.
- `WizardScreen.kt` (`TitleWithButton`) : au-delà de 115 %, une carte repliée ne montre plus « Avec le rythme », passé sous le titre.
- `LibraryScreen.kt` (`newsAtTop`) : écran recréé (rotation) après l'arrivée tardive de la liste, les nouveautés repassent en haut.
- `ja/home.json:222` (hors de la fiche) : « quand tu veux » au lieu de « seulement si tu veux ».
- `hi/rep_assistant.json:5` : « स्नेयर » alors que le pad s'affiche « Snare ».

Verdict : 0 bloquant, 0 grave
