# P-68 : rapport (mots et traductions, petits défauts)

Branche `eq/p-68`, base `caaf86ef6` (intégration `1cfde605e` et tête finie `60f12704ef` fusionnées, zones de textes reprises de `e4b9d2364b`). Dernier code : `1077fd0454ffbb605453d5ac396f5a09f929c907`.
État : 13 points tentés (dont 5 partiels, les lignes voulues sont plus bas), 3 déjà faits, 1 texte proposé (S-64-4). Aucun code de l'appli : des textes et des tests.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-01-1 | une phrase qui cite un bouton emploie le mot écrit sur ce bouton. | tenté, partiel (`hi/restes`) |
| S-25-7 | En italien, polonais, turc et arabe, « fondu » se dit avec un seul mot partout. | tenté, partiel (le bouton « Fondu » : `board`, `remixvoix`, `restes`) |
| S-63-4 | En arabe, la boucle porte le même mot partout. | tenté |
| S-64-4 | Je lis dans le journal des décisions ce que l'appli fait vraiment : on peut écrire notes et glissés sur un pad 808. | texte proposé plus bas, rien d'écrit dans `docs/DECISIONS.md` |
| S-91-13 | En turc, « Canaux sans piste libre » dit bien le mot « piste ». | tenté |
| S-n2-4 | En polonais et en arabe, « Plus de brique libre pour les 3 derniers bouts. » est bien accordé au nombre. | déjà fait, preuve : `P68DejaFaitTest#noFreeBrickAgreesWithTheNumberInPolishAndArabic` |
| S-mots-2 | Arabe, hindi, japonais, chinois : les mots de musique sont courants et les mêmes partout (Mix, nappe, fill, chapitre, badge). | tenté, partiel (`ar/tuto`) |
| S-t17mots-2 | Arabe, indonésien, italien : les dossiers « Musique › » et « Documents › » portent un seul nom dans toute l'appli. | tenté |
| S-t17mots-3 | Refaire un passage et rétablir une action portent deux mots différents en arabe, anglais, espagnol, indonésien, néerlandais et portugais. | tenté, partiel (`c18t_85`, `c18t_35`) |
| S-t17mots-4 | En chinois, « 采样 » ne se lit pas deux fois de suite ; en arabe, la techno industrielle porte le même nom partout. | tenté |
| S-tuto3-1 | Allemand : les onze phrases « Tippe auf „Kopieren“ … » sont correctes. | tenté (quatre étaient encore fausses) |
| S-tuto5-5 | Japonais et coréen : « famille » et « toucher » se disent avec les mêmes mots dans le tuto et la bibliothèque. | tenté |
| N-tuto4-3 | En turc, les tutos ne disent plus « Sürgünün altında » pour ce qui est sous le curseur. | déjà fait, preuves : `Tour9L5bTutoWordsTest` (13 sur 13 sur la base) et `P68DejaFaitTest#theTurkishToursSayWhatIsUnderTheSlider` |
| N-47b-1 | « Toccalo di nuovo dopo » en italien, aucun mot anglais en hindi. | tenté |
| N-t17-mots-1 | En hindi, le suivi des essais montre le même titre d'étape à jour qu'en français. | tenté |
| N-tuto-3-1 | Je lis le tuto en turc, hindi ou espagnol : pas de « %16 swing » répété, « de chaque couplet » est bien accordé, « casilla » a son vrai singulier. | tenté, partiel (l'espagnol est dans `es/tuto`, interdit ; hindi hors du tuto) |
| S-69-8 | Aucun texte inutilisé ne reste dans les traductions (ancien refus des fondus). | déjà fait, preuve : `P68DejaFaitTest#theOldRefusalOfTheFadesIsGone` |

## Rouge puis vert
- `8a046749c` rouge: P-68 a quoted button keeps the word written on it, S-01-1 (P68BoutonsTest#theSentencesNameTheButtonTheyQuote)
- `5fa6fa519` vert: P-68 a quoted button keeps the word written on it, S-01-1 (P68BoutonsTest#theSentencesNameTheButtonTheyQuote)
- `22c98291d` rouge: P-68 a fade has one word in it, pl, tr and ar, S-25-7 (P68FonduTest#aFadeHasOneWordInItalianPolishTurkishAndArabic)
- `cdea03b0f` vert: P-68 a fade has one word in it, pl, tr and ar, S-25-7 (P68FonduTest#aFadeHasOneWordInItalianPolishTurkishAndArabic)
- `b79d72830` rouge: P-68 the Arabic loop has one word, S-63-4 (P68BoucleArabeTest#theLoopIsNeverTheRepetition)
- `bf0b5b7fa` vert: P-68 the Arabic loop has one word, S-63-4 (P68BoucleArabeTest#theLoopIsNeverTheRepetition)
- `ddf4cb944` rouge: P-68 the words of music in ar, hi, ja and zh, S-mots-2 and S-t17mots-4 (P68MotsMusiqueTest#theArabicMixIsTheTabsWord)
- `ad3ad330b` vert: P-68 the words of music in ar, hi, ja and zh, S-mots-2 and S-t17mots-4 (P68MotsMusiqueTest#theArabicMixIsTheTabsWord)
- `d5b5ffe90` rouge: P-68 one name per folder and a retake that is not a redo, S-t17mots-2 and S-t17mots-3 (P68DossiersTest#theFoldersHaveOneNameInArabicIndonesianAndItalian)
- `486a42f4d` vert: P-68 one name per folder and a retake that is not a redo, S-t17mots-2 and S-t17mots-3 (P68DossiersTest#theFoldersHaveOneNameInArabicIndonesianAndItalian)
- `46ef51960` rouge: P-68 small slips of the tours and two messages, S-tuto3-1, S-tuto5-5, N-47b-1, N-tuto-3-1, S-91-13 (P68PhrasesTest#theGermanCopySentencesHaveOneVerb)
- `f7272a7c1` vert: P-68 small slips of the tours and two messages, S-tuto3-1, S-tuto5-5, N-47b-1, N-tuto-3-1, S-91-13 (P68PhrasesTest#theGermanCopySentencesHaveOneVerb)
- `6b97dd388` rouge: P-68 the Hindi checklist's title is the French one's, N-t17-mots-1 (P68RecetteHindiTest#theHindiMilestoneSaysWhatTheFrenchOneSays)
- `7c03958f9` vert: P-68 the Hindi checklist's title is the French one's, N-t17-mots-1 (P68RecetteHindiTest#theHindiMilestoneSaysWhatTheFrenchOneSays)
- `fb599b7b7` test: P-68 the points already repaired, S-n2-4, S-69-8 and N-tuto4-3 (P68DejaFaitTest)
- `bbc4d69dc` rouge: P-68 the Hindi verse before a postposition and the Arabic fill of the Mode simple, N-tuto-3-1 (P68PhrasesTest#theHindiVerseAndTheArabicFillReadWell)
- `d58b561ff` vert: P-68 the Hindi verse before a postposition and the Arabic fill of the Mode simple, N-tuto-3-1 (P68PhrasesTest#theHindiVerseAndTheArabicFillReadWell)
- `e3b519f19` Revert "vert: P-68 the Hindi verse before a postposition and the Arabic fill of the Mode simple, N-tuto-3-1 (P68PhrasesTest#theHindiVerseAndTheArabicFillReadWell)"
- `1077fd045` vert: P-68 the Hindi verse before a postposition and the Arabic fill of the Mode simple, N-tuto-3-1 (P68PhrasesTest#theHindiVerseAndTheArabicFillReadWell)

Preuves : `docs/audits/ultra/rouges-constates/<sha du vert>/` (huit dossiers).

## Non pris (la ligne voulue)
1. **S-01-1**, `hi/restes` (interdit), « « Partager » renomme « %s » en « %s ». » : “शेयर करें” → “शेयर करो”, le mot du bouton.
2. **S-25-7**, « Fondu », dans `board` et `remixvoix` (hors de la fiche ; la même clé, à changer ensemble) : it « Dissolvenza » → « Fade », pl « Wyciszenie » → « Fade », tr « Geçiş » → « Fade ». Dans `restes` (interdit), « Comment le fichier est fabriqué… » : it « le dissolvenze » → « i fade », pl « wyciszenia » → « fade'y », tr « geçişler » → « fade'ler ».
3. **S-mots-2**, `ar/tuto` (interdit) : « Tout le vocabulaire… » « المزج والماستر » → « المكس والماستر » ; « Créer la piste Nappe » « أنشئ مسار الباد » → « أنشئ مسار الخلفية الهادئة ».
4. **S-t17mots-2**, « Movies › » dans `rep_t17_partage` (la phrase ne nomme que Musique et Documents) : ar « الأفلام › », id et it « Film › ».
5. **S-t17mots-3**, `c18t_85`, « Piste gelée : « Dégeler » pour refaire un passage. » (hors de la fiche) : ar « لإعادة مقطع » → « لإعادة تسجيل مقطع », en « to redo a passage » → « to retake a passage », es « rehacer » → « regrabar », id « untuk mengulang satu potongan » → « untuk merekam ulang satu potongan », pt-BR « refazer » → « regravar ». `c18t_35`, « Arrête d'abord l'enregistrement pour refaire ta prise. » : en « to redo your take » → « to retake your take » (ou « to record your take again »), id « untuk mengulang rekamanmu » → « untuk merekam ulang ». De même « celle à refaire » dans `audio`.
6. **N-tuto-3-1**, `es/tuto` (interdit), trois lignes : « casilla(s) %s » (deux) et « en la(s) casilla(s) %s ». Le nombre n'est pas connu du texte : il faut deux clés, « case %s » → « casilla %s » et « cases %s » → « casillas %s », donc une ligne de code. En hindi, « मुखड़ा » reste au cas direct devant une postposition (« मुखड़े » voulu) dans `guide` (27), `model` (15), `home` (3), `learn` (1), `nav` (1), et « अंतरा » (« अंतरे » voulu) dans `model` (2), `guide` (1) : hors du tuto, que nomme la phrase. Dans le tuto (`tuto_*`), c'est fait devant से, में, के, को, पर, की, का, ने, तक, वाला ; restent cinq tournures mineures vues à la dernière relecture : « अंतरा जैसा » → « अंतरे जैसा » (2 dans `tuto_autres`, 1 dans `tuto_house`), « मुखड़ा जितने » → « मुखड़े जितने » (`tuto_house`, « Couplet et Pré-refrain font 16 mesures… »), « मुखड़ा और अंतरे में » → « मुखड़े और अंतरे में » (`tuto_hiphop`, « Une nappe sombre, discrète… »).
7. Vu en passant, hors de la fiche : `it/song`, « Touche un pad pour lancer son son, retouche-le pour l'arrêter… » : « ritoccalo per fermarlo » → « toccalo di nuovo per fermarlo » (« ritoccare » veut dire « retoucher une photo »).
8. **S-mots-2**, deux mots arabes trouvés par la relecture (zones hors de la fiche) : `fin8`, « Toute la chanson passe par la tranche « %s » du mixeur… » : « في المازج » → « في لوحة المكس » ; `masterpro`, « Toutes les pistes ont la même longueur… » : « تعيد المزيج » → « تعيد المكس ».
9. Ancien, trouvé par la relecture, `ar/tuto_techno`, « Bouton : Créer la partie « Intro ». Une Intro légère et régulière… » : « مقدمة خفيف ومنتظم: الـDJ يستخدمه للمزج » → « مقدمة خفيفة ومنتظمة: الـDJ يستخدمها للمزج » (accord au féminin, aucun point de la fiche).

## S-64-4 : ligne proposée pour `docs/DECISIONS.md`
La ligne 884 dit encore : « 2026-10-29 · Tuto, styles 808 : la basse du tuto est une piste 808 écrite au piano roll (l'assistant la joue sur un pad) ; le bouton dit « Créer la piste 808 » · on ne peut pas écrire notes et glissés sur un pad · retour : `TutoTarget.trackKind`. »

Proposée, sous l'ancienne :
> 2026-12-31 · Correction de la ligne du 2026-10-29 (« on ne peut pas écrire notes et glissés sur un pad ») : depuis C18T-64 (2026-12-23), l'outil « Hauteur » écrit la note de chaque coup d'un pad 808 ; les glissés d'un pad 808 existent (l'assistant les écrit, le moteur les joue), mais aucun écran ne permet encore de les poser ou de les changer à la main. La piste 808 du tuto reste une piste au piano roll · la phrase d'origine n'était plus vraie · retour : aucun, texte seul.

**À trancher par le chef** : la phrase d'acceptation dit « notes et glissés ». Pour les glissés à la main, ce n'est pas vrai aujourd'hui ; je n'ai pas écrit le contraire.

## À savoir
- Le mot choisi partout : arabe, boucle = « حلقة » (« تكرار » reste sur le bouton « Boucler » et pour « en boucle », imposé par `Sons23ArabicLoopButtonTest` et `T1811BarsTest`), nappe = « خلفية هادئة » (imposé par `RepMotsWordsTest`), fill = « حشوة طبول », onglet Mix = « المكس » ; fondu = « fade » en it, pl, tr ; chinois, nappe = « Pad » en Mode pro.
- **Le Mode simple garde ses mots** (`mots_simples`) : une autre table, faite pour ça. En chinois la nappe y reste « 铺底音色 », en arabe « Mix » y reste « مزج » (« Fill » et « Fills » y sont maintenant « حشوة طبول » et « حشوات طبول »). À trier si on veut le même mot dans les deux modes.
- Deux anciens tests changés, chacun avec la phrase qui le remplace dans un commentaire : `Tour6LanguagesTest` (« Rehacer compases 5-8 » → « Regrabar compases 5-8 », S-t17mots-3) et `Tour6TutoForeignWordsTest#chapterTitlesAreInTheLanguagesScript` (un titre de chapitre peut porter le mot de l'appli pour la nappe, « Pad » en chinois, S-mots-2). Le second est élargi pour ce seul mot, en chinois seulement.
- Le commit « vert » `P68PhrasesTest#theHindiVerseAndTheArabicFillReadWell` a été fait une première fois sans compiler (un nom de langue faux dans un test). Il est annulé par un revert puis refait ; le rouge a été rejoué sur ce revert, le parent du bon vert. Rien de cassé n'est resté.
- Les zones `p_68` restent vides : aucune clé neuve.
- **Relu par personne de langue maternelle** : aucune des traductions changées (ar, de, en, es, hi, id, it, ja, ko, nl, pl, pt-BR, tr, zh-CN). Les moins sûres : « خلفية هادئة » accordé au féminin dans les longues phrases arabes, « fade'y » / « fade'ler » en polonais et turc, et le titre hindi de la recette.
- Rien n'a été vu sur un téléphone.
- Vu par la dernière relecture, laissés : `ja/t18_17`, « Favoris dans d'autres familles » dit « 種類 » là où les autres textes disent « ファミリー » ; `hi/nav` a aussi un « अंतरा वाला » (à compter avec les cas hors du tuto de N-tuto-3-1).

## Vérifications
Jouées sur `1077fd045` (les commits suivants ne changent que `docs/`) :
- `:project-model:test` en entier : 2638 tests, 0 rouge, 1 sauté (aucun test du lot n'est sauté).
- Appli, tests P68 et anciens tests des textes touchés : 10 classes, 112 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés du banc).
- `scripts/bench/tuto-sweep.sh` (le lot change 18 fichiers de textes du tuto) : 0 chapitre bloqué, 0 grave ; des finitions seulement (8 deja-fait-faux, 5 nom-cite-absent, 14 texte-coupe).
- Juge du chantier du self-test : 1208 écarts dans l'ensemble du dépôt, aucun ne nomme P-68.
- `scripts/bench/pre-vol.sh p 68` reste RECALÉ : des fichiers et des preuves rouges venus des bases fusionnées, plus les deux points suivants.
- Pas de siège de contrôle du tuto (les sièges IA sont suspendus) : `pre-vol.sh` le réclame, donc RECALÉ sur ce point.
- `scripts/bench/lots-ouverts.sh` n'a pas pu répondre (GitHub ne sert plus les objets 051b50a98 et 34d9df74e). Comparaison des noms de fichiers à la main avec les branches `eq/p-*` ouvertes : un seul fichier commun, `tr/c18t_91.json`, avec P-08 ; la fusion d'essai passe sur ce fichier et garde la traduction de ce lot. Ses deux conflits (`RvmNoteTakes.kt`, `RvmNotes.kt`) existent déjà entre P-08 et la base.
- La CI du paquet n'a pas été jouée ici.

## Tests
Dans `project-model` (hors des lignes « chemin », réservées à l'appli) : `P68BoutonsTest` (S-01-1), `P68FonduTest` (S-25-7), `P68BoucleArabeTest` (S-63-4), `P68MotsMusiqueTest` (S-mots-2, S-t17mots-4), `P68DossiersTest` (S-t17mots-2, S-t17mots-3), `P68PhrasesTest` (S-tuto3-1, S-tuto5-5, N-47b-1, N-tuto-3-1, S-91-13) et `P68DejaFaitTest` (S-n2-4, S-69-8, N-tuto4-3).

tests: *P68RecetteHindiTest*
fichiers: scripts/bench/garde-classes.txt, app/src/main/assets/recette.hi.json, app/src/test/java/com/pocketstudio/app/P68RecetteHindiTest.kt, docs/audits/ultra/p-68-rapport.md, docs/audits/ultra/p-68-relecture.md, docs/audits/ultra/rouges-constates/1077fd0454ffbb605453d5ac396f5a09f929c907/TEST-com.pocketstudio.model.i18n.P68PhrasesTest.xml, docs/audits/ultra/rouges-constates/1077fd0454ffbb605453d5ac396f5a09f929c907/rouge.txt, docs/audits/ultra/rouges-constates/1077fd0454ffbb605453d5ac396f5a09f929c907/vert.xml, docs/audits/ultra/rouges-constates/486a42f4d3a2f5c878990185a3319aa815448ba2/TEST-com.pocketstudio.model.i18n.P68DossiersTest.xml, docs/audits/ultra/rouges-constates/486a42f4d3a2f5c878990185a3319aa815448ba2/rouge.txt, docs/audits/ultra/rouges-constates/486a42f4d3a2f5c878990185a3319aa815448ba2/vert.xml, docs/audits/ultra/rouges-constates/5fa6fa5190ca073b102e03cc14b261230e899552/TEST-com.pocketstudio.model.i18n.P68BoutonsTest.xml, docs/audits/ultra/rouges-constates/5fa6fa5190ca073b102e03cc14b261230e899552/rouge.txt, docs/audits/ultra/rouges-constates/5fa6fa5190ca073b102e03cc14b261230e899552/vert.xml, docs/audits/ultra/rouges-constates/7c03958f9815c97f728ce21da48e324eb1808bc3/TEST-com.pocketstudio.app.P68RecetteHindiTest.xml, docs/audits/ultra/rouges-constates/7c03958f9815c97f728ce21da48e324eb1808bc3/rouge.txt, docs/audits/ultra/rouges-constates/7c03958f9815c97f728ce21da48e324eb1808bc3/vert.xml, docs/audits/ultra/rouges-constates/ad3ad330bc0f2832a808dce425c6f40c6b7f885a/TEST-com.pocketstudio.model.i18n.P68MotsMusiqueTest.xml, docs/audits/ultra/rouges-constates/ad3ad330bc0f2832a808dce425c6f40c6b7f885a/rouge.txt, docs/audits/ultra/rouges-constates/ad3ad330bc0f2832a808dce425c6f40c6b7f885a/vert.xml, docs/audits/ultra/rouges-constates/bf0b5b7fa5437be7d7d0d10ea688d8563c531385/TEST-com.pocketstudio.model.i18n.P68BoucleArabeTest.xml, docs/audits/ultra/rouges-constates/bf0b5b7fa5437be7d7d0d10ea688d8563c531385/rouge.txt, docs/audits/ultra/rouges-constates/bf0b5b7fa5437be7d7d0d10ea688d8563c531385/vert.xml, docs/audits/ultra/rouges-constates/cdea03b0f963d588d6b02af4c6d7d51cdfacc643/TEST-com.pocketstudio.model.i18n.P68FonduTest.xml, docs/audits/ultra/rouges-constates/cdea03b0f963d588d6b02af4c6d7d51cdfacc643/rouge.txt, docs/audits/ultra/rouges-constates/cdea03b0f963d588d6b02af4c6d7d51cdfacc643/vert.xml, docs/audits/ultra/rouges-constates/f7272a7c17845ccc69118b9b7a09fa42c49143b3/TEST-com.pocketstudio.model.i18n.P68PhrasesTest.xml, docs/audits/ultra/rouges-constates/f7272a7c17845ccc69118b9b7a09fa42c49143b3/rouge.txt, docs/audits/ultra/rouges-constates/f7272a7c17845ccc69118b9b7a09fa42c49143b3/vert.xml, project-model/src/main/resources/i18n/ar/access.json, project-model/src/main/resources/i18n/ar/browser.json, project-model/src/main/resources/i18n/ar/c04.json, project-model/src/main/resources/i18n/ar/c18t_09.json, project-model/src/main/resources/i18n/ar/c18t_18.json, project-model/src/main/resources/i18n/ar/c18t_25.json, project-model/src/main/resources/i18n/ar/c18t_47.json, project-model/src/main/resources/i18n/ar/c18t_65.json, project-model/src/main/resources/i18n/ar/c18t_69.json, project-model/src/main/resources/i18n/ar/extract.json, project-model/src/main/resources/i18n/ar/f57.json, project-model/src/main/resources/i18n/ar/finish.json, project-model/src/main/resources/i18n/ar/guide.json, project-model/src/main/resources/i18n/ar/home.json, project-model/src/main/resources/i18n/ar/learn.json, project-model/src/main/resources/i18n/ar/mixer.json, project-model/src/main/resources/i18n/ar/mixsimple.json, project-model/src/main/resources/i18n/ar/mode.json, project-model/src/main/resources/i18n/ar/model.json, project-model/src/main/resources/i18n/ar/mots_simples.json, project-model/src/main/resources/i18n/ar/nav.json, project-model/src/main/resources/i18n/ar/partage.json, project-model/src/main/resources/i18n/ar/parts.json, project-model/src/main/resources/i18n/ar/record.json, project-model/src/main/resources/i18n/ar/rep_aide.json, project-model/src/main/resources/i18n/ar/rep_t17_live.json, project-model/src/main/resources/i18n/ar/rhythm.json, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/ar/synth.json, project-model/src/main/resources/i18n/ar/t18_10.json, project-model/src/main/resources/i18n/ar/tools.json, project-model/src/main/resources/i18n/ar/tuto_autres.json, project-model/src/main/resources/i18n/ar/tuto_bass.json, project-model/src/main/resources/i18n/ar/tuto_hiphop.json, project-model/src/main/resources/i18n/ar/tuto_techno.json, project-model/src/main/resources/i18n/ar/ultra1_export.json, project-model/src/main/resources/i18n/ar/write.json, project-model/src/main/resources/i18n/de/tuto_autres.json, project-model/src/main/resources/i18n/de/tuto_techno.json, project-model/src/main/resources/i18n/en/record.json, project-model/src/main/resources/i18n/es/record.json, project-model/src/main/resources/i18n/hi/c18t_47.json, project-model/src/main/resources/i18n/hi/masterpro.json, project-model/src/main/resources/i18n/hi/tuto_autres.json, project-model/src/main/resources/i18n/hi/tuto_bass.json, project-model/src/main/resources/i18n/hi/tuto_hiphop.json, project-model/src/main/resources/i18n/hi/tuto_house.json, project-model/src/main/resources/i18n/hi/tuto_rep3.json, project-model/src/main/resources/i18n/hi/tuto_techno.json, project-model/src/main/resources/i18n/id/extract.json, project-model/src/main/resources/i18n/id/mixer.json, project-model/src/main/resources/i18n/id/record.json, project-model/src/main/resources/i18n/id/ultra1_export.json, project-model/src/main/resources/i18n/it/c18t_25.json, project-model/src/main/resources/i18n/it/c18t_47.json, project-model/src/main/resources/i18n/it/extract.json, project-model/src/main/resources/i18n/it/masterpro.json, project-model/src/main/resources/i18n/it/mixer.json, project-model/src/main/resources/i18n/it/ultra1_export.json, project-model/src/main/resources/i18n/ja/padlive.json, project-model/src/main/resources/i18n/ja/remixbout.json, project-model/src/main/resources/i18n/ja/tuto_rep5.json, project-model/src/main/resources/i18n/ja/tuto_techno.json, project-model/src/main/resources/i18n/ko/model.json, project-model/src/main/resources/i18n/ko/padlive.json, project-model/src/main/resources/i18n/ko/tuto_rep5.json, project-model/src/main/resources/i18n/nl/record.json, project-model/src/main/resources/i18n/pl/c18t_25.json, project-model/src/main/resources/i18n/pl/masterpro.json, project-model/src/main/resources/i18n/pl/mixer.json, project-model/src/main/resources/i18n/pl/parts.json, project-model/src/main/resources/i18n/pl/plurals.json, project-model/src/main/resources/i18n/pt-BR/padlive.json, project-model/src/main/resources/i18n/pt-BR/record.json, project-model/src/main/resources/i18n/tr/c18t_25.json, project-model/src/main/resources/i18n/tr/c18t_91.json, project-model/src/main/resources/i18n/tr/masterpro.json, project-model/src/main/resources/i18n/tr/tuto_hiphop.json, project-model/src/main/resources/i18n/zh-CN/guide.json, project-model/src/main/resources/i18n/zh-CN/remixbout.json, project-model/src/main/resources/i18n/zh-CN/tools.json, project-model/src/main/resources/i18n/zh-CN/tuto_bass.json, project-model/src/main/resources/i18n/zh-CN/tuto_house.json, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68BoucleArabeTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68BoutonsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68DejaFaitTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68DossiersTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68FonduTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68MotsMusiqueTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/P68PhrasesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/Tour6LanguagesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/tuto/Tour6TutoForeignWordsTest.kt
chemin: Suivi des essais en hindi | test: P68RecetteHindiTest#theHindiMilestoneSaysWhatTheFrenchOneSays
corrige: S-01-1 | gravité: mineur
corrige: S-25-7 | gravité: mineur
corrige: S-63-4 | gravité: mineur
corrige: S-91-13 | gravité: mineur
corrige: S-mots-2 | gravité: mineur
corrige: S-t17mots-2 | gravité: mineur
corrige: S-t17mots-3 | gravité: mineur
corrige: S-t17mots-4 | gravité: mineur
corrige: S-tuto3-1 | gravité: mineur
corrige: S-tuto5-5 | gravité: mineur
corrige: N-47b-1 | gravité: mineur
corrige: N-t17-mots-1 | gravité: mineur
corrige: N-tuto-3-1 | gravité: mineur

## Relais du paquet 56
La branche a repris le paquet 56 (fusion `ca301f5a6b5d7f90574f68679cc9ee8cfbee6638`) ; les textes de P-42 et `garde-classes.txt` y sont gardés des deux côtés. Joué sur cette fusion :
- appli, `P68RecetteHindiTest` et tests P42 : 14 tests ; `:project-model`, `I18nCatalogTest` et `KoreanRegisterTest` : 17 tests ; 0 rouge, 0 sauté ;
- `:project-model:test`, classes P68, P42 et Tour6 : 120 tests, 0 rouge, 0 sauté ;
- le balayage du tuto, qui remplace la ligne « Pas de siège de contrôle du tuto » ci-dessus :

`scripts/bench/garde-classes.txt` est dans la liste « fichiers: » pour la seule fusion : ses lignes viennent de REP-DEMO (`866e4d53f0`), et le fichier est mot pour mot celui du paquet (`65075a1d46`). Le lot n'y ajoute aucune classe.

controle: tuto-sweep-68 | code testé: ca301f5a6b5d7f90574f68679cc9ee8cfbee6638 | bloqués: 0 | graves neufs: 0
