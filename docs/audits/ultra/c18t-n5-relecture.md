relu : b3b1b2c3693d6888f8af922d3cd696de4826bba0

# C18T-N5 : relecture neuve (un relecteur, trois passages)

Relecture par lecture du code et de git, sans lancer de test de l'appli. Code relu : fe65b7105 et 7cae48d93, la fusion 0e9fde1c9, puis f709e01b8 et 770c3cb9b, puis le rapport b3b1b2c36. Aucun code n'a changé entre 770c3cb9b et b3b1b2c36.

## Points du lot
- **Fusion : rien de perdu trouvé.** `PadLiveScreen.kt` est à l'octet près celui du lot, et le code de l'appli côté intégration est déjà contenu dans la base commune. Les deux fichiers de docs en conflit gardent toutes les lignes de l'intégration.
- **1. C18-rythme-268 : tenue à la lecture.** `releaseHeld` envoie un lâcher par touche tenue ; la prise ferme la note au dernier. Un lâcher en trop ne fait rien. CC 120 et 123 passent par la même fonction.
- **2. Couleurs dites : tenue.** Mêmes mots, même ordre, même rôle et même état « choisi » que l'écran Pistes.
- **3. AIL-36 : tenue dans les fichiers du lot**, avec les noms du basson des 14 catalogues. Aucun mot trop large trouvé. « Basse et basson » reste une basse.
- **4. V1-268 : tenue dans l'appli installée, pas pour la version publiée** (constat 1). versionCode et numéro inchangés ; le hindi dit les cinq lignes du français.
- **5. Compte des restants : juste pour la pastille « ↓ N autres ».** L'écran où le testeur a lu « 1/11 » n'est pas établi (constat 5).
- **Rapport : les chiffres concordent avec les journaux.** Le rouge hérité est jugé par comparaison du code avant et après le lot, le test n'a pas été vu joué sur la base.

## Constats
1. Ouvert, moyen, ancien, hors liste. `ci.yml:905` et `:885` : la version publiée dit encore « 0.22.N ». Les lignes voulues sont justes.
2. Fermé par 770c3cb9b. « Fagott », « fagotto » et les autres noms du basson n'étaient pas reconnus.
3. Ouvert, moyen, ancien, hors liste. Basson encore pris pour une basse dans `TutoChecks.kt`, `LivePadsFullScreen.kt` et `GuideStart.kt`. Lignes voulues justes à la lecture, pas compilées.
4. Ouvert, mineur, ancien, hors liste. `GuideNav.kt:205` : un basson grave n'est jamais proposé comme mélodie.
5. Ouvert, moyen, supposé, déclaré dans le rapport. On ne sait pas quel écran affichait « 1/11 » ; le tuto et le Guide sont cités comme pistes.
6. Ouvert, mineur, déclaré. `C18tN5UnpluggedTest` ne joue ni la cellule ni la prise Live.
7. Fermé pour les commentaires des tests. Ouvert, mineur, déclaré : le test de « Moteur seul » lit le texte du code.
8. Ouvert, mineur, déclaré. Noms de couleurs recopiés de `AudioTracksScreen.kt` dans `TrackBar.kt`.
9. Ouvert, mineur, ancien, déclaré. Noms rares du basson non reconnus (« Fagoty », « Fagotten », « 大管 »…).
10. Fermé. L'import manquant est écrit dans le rapport pour les trois fichiers.
11. Fermé. La ligne voulue sur « contre » garde « Contre-chant basson » comme contre-chant.

Verdict : 0 bloquant, 0 grave
