relu : 72f0030359cfbba435a7508b0ab069c30d6c8f21

# Relecture neuve : lot C18T-24

Faite par un relecteur neuf, en lecture seule, en trois passages : le lot à 9658cd1a, puis la suite `9658cd1a..43409241`, puis le rapport `43409241..72f00303`. « Réglé » veut dire : tenu à la lecture du code et des tests, pas constaté par un testeur.

## Trouvé au premier passage
1. Moyen, réglé en partie : après « Retirer du morceau », la poubelle répétait la même consigne, car la version d'avant tient encore la chanson (C18-remix-89 qui revient). Cette version est maintenant nommée à part (rouge 38c8a068, vert e56f38fb). La consigne de la fenêtre reste fausse : voir « Reste ».
2. Mineur, réglé : la ligne `tests:` du rapport oubliait `C18t33PoubelleTest`, `StemStoreTest` et `StemStorePinsTest`.
3. Mineur, réglé : le test du .zip sans sa chanson séparée ne lisait pas la phrase.

## Trouvé au second passage, relu au troisième
- Mineur, réglé en 72f00303 : les lignes voulues pour `RemixScreen.kt` ne tenaient ni la corbeille ni plusieurs morceaux.

## Reste
- Moyen, hors liste : `RemixScreen.kt`, `songInUse`, garde une consigne impossible à suivre quand seule la version d'avant tient la chanson. Aucune donnée perdue. Lignes voulues dans le rapport, ni compilées ni testées.
- Mineur, hors liste, passager : le morceau ouvert peut être nommé deux fois dans la même fenêtre.
- Mineur : une chanson séparée dont il manque une piste passe pour présente.
- Mineur : le même manque est dit trois fois à l'export depuis Mes projets.
- Mineur, antérieur au lot : `beforeSessionName` coupe un nom en plein mot sur une copie de copie.

## Self-test et garde transverse (joués par l'équipe, non recoupés par le relecteur)
- `scripts/bench/selftest.sh` sur 43409241 : 401 verts, 0 rouge, 168 sautés. Depuis, seul le rapport a changé.
- `scripts/bench/garde-transverse.sh` sur 43409241 : 48 classes, 757 tests, verts ; sa partie « langues » est rouge (code 1) à cause du seul `I18nCatalogTest.noTranslationIsLeftUnused`.
- `:project-model:test` en entier sur 43409241 : 2412 tests, 1 rouge, ce même test : 17 clés, toutes héritées, aucune de `c18t_24.json`.

Verdict : 0 bloquant, 0 grave
