# C18T-89 : relecture neuve

relu : e0fd268651814517d8fadf6636192685f1d86893

Deux relectures, chacune par un sous-agent neuf, en lecture seule, sur tout le lot depuis 3b102432fa.

## Première (sur 30497f791d) : 0 bloquant, 0 grave

Trois restes, réparés ensuite par un rouge puis un vert (eec6bb037c) : la marque « sans effets » impossible à donner à un ancien son gardé (151) ; « Annuler » offert à côté des mêmes mots dits d'un autre son (135) ; un réglage de la 303 oublié après un autre son puis « Annuler » (407). Les tests du 129 vérifient maintenant aussi que l'appli le dit. La réserve de la règle n° 26 (415) est écrite dans les décisions et le rapport.

## Seconde (sur e0fd268651) : 0 bloquant, 0 grave, 5 détails laissés

1. `RvmMelodyTrack.kt:66-88` : le choix fait sur la première piste n'est pas vidé à l'ouverture d'un autre morceau ; il ne compterait que si ce morceau y porte exactement le même son. Le relecteur n'a pas suivi tout le chemin d'ouverture ; le premier relecteur a lu qu'il y a un ViewModel par projet. Non tranché.
2. `AppRoot.kt:4113` : toucher le moteur déjà allumé compte comme un choix du son de la première piste.
3. `RvmAcidSetting.kt:24` : le même bouton de la 303 tourné deux fois à plus de 600 ms, puis « Annuler » : le premier réglage n'est plus retenu, un son gardé le remplace sans demander. Le synthé a déjà cette limite.
4. `c18t-89.md` et « Limites » du rapport : dans la feuille des sons, le bouton à toucher pour donner la marque affiche « Déjà dans tes favoris », pas « Garder ce son ». Il reste touchable et pose la marque.
5. `AppRoot.kt`, `KeptSynthSounds` : `val context` ne sert plus.

Jugé juste à la lecture : les refus du 129, les trois familles de sons pour « Annuler », la lecture des anciens fichiers, le pas d'annulation unique, les trois « Ramener », la question de la 303 à la racine de l'appli, les 14 langues. Le sample n'a pas de test à lui (129).

## Tests sur e0fd268651

- Self-test : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Garde transverse : 48 classes, 757 tests, verts ; sa partie « langues » est rouge pour le seul `I18nCatalogTest#noTranslationIsLeftUnused`, hérité (les 3 clés de `tuto_house.json`).

Verdict : 0 bloquant, 0 grave
