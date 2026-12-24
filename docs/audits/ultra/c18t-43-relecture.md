# Relecture neuve du lot C18T-43

relu : 6ef1d8255bef72de303921cc1668e118226bd913

## Constats

- MINEUR, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:4826 (avec 2832, 2914 et 313-316) : la bulle du Guide reste pendant toute une prise. Scénario : le Guide montre le bouton d'enregistrement, je le touche sans faire « Compris ». Démarrer une prise ne change aucune des trois valeurs surveillées (page, Guide ouvert, pads live) : la bulle reste, garde sa place au-dessus des barres et dit « Le Guide t'attend dans sa barre, en bas », alors que cette barre est cachée pendant la prise. Avant le lot, elle partait seule après 8 s. « Compris » ou Retour la ferment. Le rapport ne le signale pas.
- MINEUR, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:376-382 : l'échec de la pose d'un son n'est pas dit hors de Rythme. Scénario : depuis le Clavier, le Guide ouvre la feuille d'un pad, je choisis un son et sa préparation échoue (mémoire, fichier illisible). L'échec va dans `sampleTask`, que RhythmScreen.kt:1777 affiche, mais ni la feuille ni la page Clavier. Avant le lot, le Guide menait à Rythme, où le message se voyait. Une pose réussie, elle, est bien annoncée. Le rapport ne le signale pas.
- MINEUR, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt:816 : V1-164 n'est pas tenue si la batterie est coupée. Scénario : la piste Batterie est coupée et j'écoute un seul tambour. La ligne teste « coupée » en premier : elle affiche « coupée » et ne dit pas quel tambour est écouté seul. Le test theListSaysWhichDrumIsHeardAlone ne couvre pas ce cas.

## Pas vérifié

- Rien n'a été lancé (ni test, ni Gradle, ni appli) : tout vient de la lecture du code. Je n'ai donc pas vu les tests rouges avant puis verts après.
- Téléphone couché, grande police et TalkBack : lus dans le code seulement, pas vus à l'écran.
- Le vrai clavier du téléphone, un vrai clavier MIDI et le vrai refus du micro par Android.
- Le son réellement entendu quand on écoute seul un tambour d'une batterie coupée : seul le texte de la ligne a été vérifié.
- Les traductions : les 11 clés sont présentes dans les 14 langues, rien de faux ne saute aux yeux, mais aucun locuteur natif ne les a relues.
- Les limites déjà écrites dans le rapport (onglet touché dans les 600 ms, message par-dessus la bulle, 303 sans pas, V1-235 dans TrackBar.kt, limites des tests) ne sont pas recomptées comme constats.

Verdict : 0 bloquant, 0 grave
