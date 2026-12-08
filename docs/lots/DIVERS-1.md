# Lot DIVERS-1

Branche `eq/l33-divers1`, base `b6de6c41`.

| Défaut | État | Commits | Note |
|---|---|---|---|
| SEA-07 (noms de parties sur une ligne, grande police ou tablette) | non reproduit | 9836b721 | Déjà réglé au tour 11 (mo1, mo10 : boutons sous un nom long). Test-garde `Divers1PartNamesOneLineTest` : téléphone à 130 %, police 200 %, tablette en italien ; lignes de partie, lignes de section et boutons « + X · Nom ». |
| SEA-12 (même nombre de parties partout) | non reproduit | ef290792 | Déjà réglé par CS-8 / N16. Test-garde `Divers1PartsCountTest`. |
| SONS-28 (étiquette d'octave = touches affichées) | non reproduit | e1fa90b1 | Déjà réglé par SEA-19. Test-garde `Divers1FloatOctaveTest`. |
| DIALOG-111 (« Ce qui joue » : piste muette, courbe d'une autre partie) | fait | a8ee1648 (rouge), 3f43db0b (vert) | Une piste coupée, ou qu'un autre solo rend muette, le dit en ambre ; une courbe sur un effet qui ne joue pas dans la partie le dit. Règles mute/solo copiées du moteur (`Mixer.cpp`). Nouvelle zone i18n `divers1` (14 langues). |

Vérifications de fin : voir le message « fini ».

Hors lot, vu en passant : `:project-model:test` `I18nCatalogTest` signale deux points qui ne touchent pas ce lot (traductions de `nav.json` que rien n'affiche ; un `tr()` à variable dans `ui/AppRoot.kt`, `SoundPacks.KIND_LABELS`).
