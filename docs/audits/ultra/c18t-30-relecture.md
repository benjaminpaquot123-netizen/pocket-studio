relu : d173813fe8a8096bf8da5d7ca8e1abbc0109e7fe

# Relecture neuve : lot C18T-30 (Remix)

Lecture seule : aucun test lancé, aucun fichier modifié. « Tenu » veut dire : tenu à la lecture du code, pas constaté sur un téléphone.
Relus : le lot à 1962e4ea, puis la retouche `1962e4ea..3cedb4cc` sur `app/src`. R = `app/src/main/java/com/pocketstudio/app`.

## Par défaut
1. V1-105 (chanson prête, dite à l'accueil) : tenu. Le toucher ouvre le Remix, avec ou sans projet ouvert. Réserve : n° 1.
2. C18-remix-29 (sans réseau) : tenu pour les deux modèles, sans texte technique.
3. C18-remix-195 (place pour le modèle) : tenu. Contrôle avant toute requête, reste à recevoir seul compté ; le nombre de Mo est maintenant testé.
4. C18-remix-198 (chanson encore là) : tenu. Elle est cherchée avant le ménage. Réserve : n° 4.
5. C18-remix-28 (séparation arrêtée par Android) : tenu. La fin de passe ne remplace plus la raison. Réserve : n° 2.
6. C18-remix-121 (reprise du téléchargement) : tenu. Le morceau reçu est gardé, sauf si l'utilisateur annule. Réserve : n° 3.
7. C18-remix-40 (nouveau nom) : tenu, le nom est enregistré.
8. C18-remix-68 (« Lecture de… ») : tenu.
9. C18-remix-86 (notification du modèle de génération) : tenu, et le défaut voisin (lecture, export) est réparé.
10. C18-remix-26 (projet qui ne peut pas recevoir) : tenu. Le projet abîmé est montré, grisé ; la raison est maintenant testée.
11. V1-200 (« Un morceau vide ») : tenu, y compris à la réouverture (`placed = true` neutralise `withRemixPlaced`).

## Retouche 3cedb4cc
- Ancien n° 1 (moyen), la notification de lecture ou d'export ouvrait le Remix : réparé (`R/remix/SeparationService.kt:388-393`). La séparation a seule le code 6.
- Codes comparés dans toute l'appli : lecture, export, retours et modèle de génération partagent le code 0 vers `MainActivity`, tous sans extra, donc sans danger. Aucun autre code 6. L'installateur de mise à jour utilise aussi 0, avec un autre intent.
- Son test (`C18t30NotificationGenererTest`) prouve le défaut. Il copie l'intent de la lecture au lieu d'appeler `PlaybackService` : un futur changement de code là-bas lui échapperait.
- Ancien n° 6 (tests faibles) : réparé. `C18t30DestinationTest` exige le nom et la raison ; `C18t30PlaceModeleTest` exige environ 300 Mo (200 à 400).
- Aucune régression vue dans la retouche.

## Constats restants (tous mineurs)
1. `R/remix/RemixFromHome.kt:240` et `313-323` : une chanson déjà vue peut être annoncée « est prête ». Scénario : projet ouvert, Sons › Remix, on sépare une chanson, on s'en sert, puis retour à l'accueil. L'annonce reste jusqu'à ce qu'on la touche. Remède : appeler `seen()` aussi depuis `RemixScreen`.
2. `R/remix/SeparationService.kt:158-161` et `177-189` : Android arrête la séparation, l'utilisateur relance dans les secondes qui suivent. L'ancienne passe écrit son échec par-dessus la nouvelle, poste une notification d'échec, efface la marque « en cours » et supprime `cacheDir/separation`, commun aux deux. La course existait avant ; l'échec affiché et sa notification sont nouveaux. Il faut avoir atteint les 6 h de la journée : rare.
3. `R/download/VerifiedDownload.kt` (`fetch`, `keepWhenStopped`) : même fenêtre au téléchargement. Une lecture bloquée jusqu'à 30 s peut écrire un dernier bloc dans le `.part` déjà repris. L'empreinte est fausse, tout repart de zéro ; aucun modèle abîmé n'est installé.
4. `R/remix/SeparationService.kt:291-301` (`read`) : téléphone plein pendant la lecture, le ménage passe avant la recherche de la chanson connue. On rechoisit une 4e chanson ou plus ancienne, qu'aucun projet n'utilise : elle est supprimée, puis séparée à nouveau.

## Vérifié sans constat
- Fusion 1962e4ea, `R/padlive/PadLiveScreen.kt` : les deux côtés sont gardés.
- Traductions `c18t_30.json` : 6 clés dans chacune des 14 langues, `%d` et `%s` présents, pas de contresens repéré.
- Autres appelants de `VerifiedDownload` : inchangés. Perte de données dans les projets : aucune trouvée.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 3cedb4cc2f à d173813fe8. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-30-rapport.md`, `c18t-30.md`).

Verdict : 0 bloquant, 0 grave
