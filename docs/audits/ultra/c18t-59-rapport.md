# Lot C18T-59 : les accords du morceau (rapport)

Branche `eq/c18t-59`, base `eq/base-c18t` ddcdae61 avec `eq/c18t-18` 5cf21c4d. Rouge 57b512b0, vert 3baeff07 (les dix défauts) ; puis, après les relectures : rouge 3faf6b39, vert ff28cebd ; rouge b4e6239e, vert f3f3e670 ; rouge c9100dd0, vert edfa29f2 ; rouge eef879bb, vert d43e6c34 ; rouge fce99605, vert c4c66723. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 10 défauts de la fiche. Déjà faits : aucun. Non pris : aucun.
- Rouge prouvé sur le code d'origine : 15 tests sur 25 côté modèle, 2 sur 3 côté appli ; les autres sont des témoins verts.
- Zones de textes : commit 113649d7, recopie de 2050eff0 demandée par le chef (d'où `I18n.kt` et les fichiers de zones dans la branche, non écrits par ce lot). Le lot n'ajoute aucun texte.
- Choix écrits dans `docs/decisions/c18t-59.md` : le 808 de l'assistant suit d'office (pas de case à cocher, il faudrait `SongChords.kt`), donc même si toutes les pistes sont décochées ; une piste cochée en retard rejoint les accords dès qu'on la coche.
- Relectures (un même sous-agent, qui n'a pas écrit le code, cinq passages) : la deuxième a trouvé un grave venu d'une correction du lot (une basse tenue sur une seule note prise pour un renversement), réparé ; les suivantes ont trouvé des moyens (Sub coché seul, Basse 2 à une autre octave, Basse 2 laissée hors de plusieurs changements), réparés aussi, chacun avec son test rouge.
- Limites restantes, mineures, non réparées : (1) une copie de crash ou de roulement partagée par deux scènes ne suit que la première (lu dans le code, pas constaté sur un morceau) ; (2) une « Basse 2 » mise en tierces, montée d'une octave sur quelques mesures, ou une mesure d'une seule note changée à la main, retrouve la basse quand on décoche puis recoche ; au-delà de deux octaves d'écart, elle reste détachée ; (3) la 303 de « retro techno » laissée en « Epic » puis cochée sur « House » reste où elle est ; (4) une mélodie de l'assistant à peine à côté des accords reste où elle est ; (5) le 808 d'un morceau fait à la main ne bouge pas ; (6) une basse faite à la main qui tient une seule note de l'accord rejoint la fondamentale.
- Fin de lot, sur c4c66723 (seuls des textes de `docs/` ont changé depuis) : `:project-model:test` entier, 1756 tests, 1 rouge, 1 sauté ; tests du lot et anciens tests ciblés côté appli, 225 tests, 0 rouge, 37 sautés ; self-test vert (391 verts, 0 rouge, 168 sautés) ; garde transverse rouge (48 classes, 754 tests), par les deux rouges hérités ci-dessous.
- Rouges hérités, annoncés par le chef, non réparés : `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés orphelines d'autres lots, dans home.json et record.json) et `Tour8KeyboardBigFontTest#phone360At200` (réparé par C18T-10).
- Rien n'a été écouté : les preuves portent sur les notes écrites, pas sur le son.
- Clés orphelines : aucune du lot.

tests: *C18t59FollowLaterTest
fichiers: app/src/test/java/com/pocketstudio/app/rhythm/C18t59FollowLaterTest.kt docs/decisions/c18t-59.md project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt project-model/src/main/kotlin/com/pocketstudio/model/Demos.kt project-model/src/main/kotlin/com/pocketstudio/model/Harmony.kt project-model/src/main/kotlin/com/pocketstudio/model/learn/SoundGlossary.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t59Bass808Test.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t59ExamplesTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t59GuardTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t59ReviewTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t59SceneChordsTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t59SubTest.kt 
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_18.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes d'autres lots), aucun commit du lot ne les écrit.

## Chemins

chemin: Accords du morceau, piste cochée « suit les accords » après coup, puis Appliquer | test: C18t59FollowLaterTest#aTrackAskedToFollowLaterJoinsTheChordsWhenTheyAreAppliedAgain
chemin: Accords du morceau, piste cochée après coup, puis une autre suite | test: C18t59FollowLaterTest#aTrackAskedToFollowLaterPlaysTheNextProgression
chemin: Accords du morceau, piste cochée pendant l'essai | test: C18t59FollowLaterTest#control_aTrackAskedToFollowDuringTheTrialPlaysTheChords

Les autres défauts sont prouvés dans `:project-model:test`, classes C18t59Bass808Test (348, 349, 351), C18t59SceneChordsTest (119, 203, 15), C18t59SubTest (412), C18t59ExamplesTest (352, 353), C18t59GuardTest et C18t59ReviewTest (suites des relectures).

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-rythme-348 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer, et le dossier des rejeux est hors de la liste de la fiche ; preuve rouge (57b512b0) puis vert (3baeff07) par C18t59Bass808Test#theBassOnThe808PadFollowsTheNewChords
corrige: C18-rythme-349 | gravité: moyen
corrige: C18-rythme-119 | gravité: moyen
corrige: C18-rythme-203 | gravité: moyen
corrige: C18-rythme-329 | gravité: moyen
corrige: C18-rythme-352 | gravité: moyen
corrige: C18-rythme-412 | gravité: moyen
corrige: C18-rythme-351 | gravité: mineur
corrige: C18-rythme-353 | gravité: mineur
corrige: C18-rythme-15 | gravité: mineur
