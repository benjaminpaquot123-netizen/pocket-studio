# P-37 : relecture neuve

relu : f06aae65e32431f251b8a4a7a59ae80fe32f4ddc

Avant le relais du paquet 54, le lot seul avait été relu sur e09ab30e1c76d797378648108da34790fafb2382.

Deux relecteurs neufs, en lecture seule, sans test lancé : le premier sur bb47e4e700, le second sur la tête finale (aucun code changé depuis).

## Premier temps (bb47e4e700)

1. mineur : une rangée entière en attente perdait encore la courbe du master et des bus. Réparé (rouge d3d54ec1f9, vert 229696594c).
2. détail : l'avertissement du master plein revenait sans nouvelle demande. Réparé (mêmes commits).
3. détail : `theSentenceIsTranslated` passait aussi sans la correction. Resserré : comparé au catalogue.
4. détail : deux inexactitudes de texte (décision, rapport). Corrigées.
5. détail, choix gardé : la même phrase pour un import raté et pour la référence du projet illisible.

## Second temps (e09ab30e1c)

1. détail, reste ouvert (`MasterPro.kt:327`) : « Retirer » puis « Annuler » avant la fin de la lecture lit le même fichier deux fois ; le son est le bon.
2. détail, d'avant ce lot, reste ouvert (`clearReference`) : « Retirer » dans un ancien panneau viderait la référence d'un autre projet ; presque inatteignable à l'écran.
3. détail : le vert de f7ddbe59a2 est dans 8d097d26fb, dont le titre parle de « Remettre » ; bb47e4e700 le nomme.
4. La fenêtre d'environ 30 ms des courbes, d'avant ce lot, est signalée dans le rapport.

Vérifié et bon : `asked` / `noRoom`, `reading` sans état bloqué, cases, rangées, master et bus comme `pushSlot`, `pushPartCurves` et le moteur ; textes ; fichiers tous dans la fiche.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### p-37 : relecture de la fusion de relais

Tête lue : f06aae65e3 (compte rendu), sur la fusion 88cd40433b (parents ef2081d167 = origin/eq/p-37, et e6ec7953d8).

#### Lu et vu
- Conflits : seulement des i18n ajoutés des deux côtés (`p_01`, `p_02`, `p_03`, `p_04`, `p_07`, `p_37`, dans les 14 langues), un côté vide `{}`, l'autre rempli ; le côté rempli est gardé.
- Hors i18n, aucun fichier ne diffère des deux parents à la fois : pas de texte de code fusionné.
- i18n (script) : 3996 JSON valides, aucun doublon dans un fichier, aucune clé perdue. Les clés présentes dans deux fichiers ont la même valeur (comparée en anglais seulement).
- Code de l'appli lu : `MasterPro.kt`, `RvmAutomationPush.kt:46` (`somethingWaits()` existe, `RvmRestage.kt:35`), `MuteSolo.kt:63` (« remettre » / « couper »).
- « Activer » reste utilisé et traduit (`LiveFx.kt:548`, `LiveXy.kt:578`) ; aucun test trouvé ne l'attend encore pour le muet.
- rep-restes-pistes dessous : `RvmAutomation.kt` a le même contenu (87e54879) dans la base, dans ce lot et dans e6ec7953d8 ; rien de perdu.
- Le commit de compte rendu ne touche que `docs/audits/ultra/p-37-rapport.md` ; sa ligne « fichiers: » correspond au diff.
- Aucun lien symbolique ; fichiers json, kt et md seulement ; ni audio, ni secret vu.

#### Constats
- Bloquant : aucun. Grave : aucun.
- Mineur (empilement) : f06aae65e3 n'est pas dans p-38, t18-16 ni t18-08. Faire entrer la seule tête du haut perdrait cette ligne « fichiers: » (comme 075e26f029 de p-05).

#### Non vérifié
- Aucun test joué, rien compilé. Qualité des traductions non jugée. Le code des tests n'a pas été relu ligne à ligne.

Verdict : 0 bloquant, 0 grave
