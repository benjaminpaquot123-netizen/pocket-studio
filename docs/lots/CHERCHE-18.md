# CHERCHE-18 : dix chercheurs de défauts, pendant les réparations (2026-12-22)

Demande de Benjamin (2026-12-22) : « des créateurs de fiches qui vont vraiment pouvoir trouver plein d'autres problèmes sans rentrer en conflit avec les réparations ». Opus, effort élevé.
**Code cherché, figé pour tous : `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160`.** On ne suit pas l'intégration : on note le défaut de ce commit.

## Rôle
Chercheur : il lit le code, il joue l'appli par les tests et le banc, il écrit des fiches. Il ne répare rien. Le rôle est neuf : il n'est ni un testeur (qui ne lit pas le code), ni un correcteur.

## Zones (paquets sous `app/src/main/java/com/pocketstudio/app/`)
1. `moteur` : `engine/`, `audio`, `latency` : sons, timing, silences, sauts, saturation, thread audio.
2. `rythme` : `rhythm`, `instruments`, `sounds`.
3. `notes` : `synth`, `acid`, `midi`, `learn`.
4. `morceau` : `session`, `mixer`, `audiotracks`, `studio`.
5. `remix` : `remix`, `record`, `analysis`, `generate`.
6. `live` : `live`, `padlive`, `playback`.
7. `fichiers` : `library`, `projects`, `export`, `download`, `report`, `retours`, `settings`, `update` : perte de travail, reprise, vie privée d'abord.
8. `tuto` : `tuto`, `guide`, `help`, `onboarding`.
9. `langues` : catalogues i18n des 14 langues, textes coupés, lecture d'écran, contrastes, grandes polices, petit écran, paysage.
10. `parcours` : de bout en bout, dix créations complètes (débutant à pro) qui traversent plusieurs écrans : créer, remixer, enregistrer, quitter, reprendre, partager.
Un défaut vu hors de sa zone : une ligne dans « Vu ailleurs », sans creuser.

## Travail
1. Lire d'abord ce qui est connu : `docs/audits/ultra/PLAN-REPARATIONS.md` (§ 12, les 372 défauts), les fiches `docs/lots/REP-*.md` de sa zone, `docs/RETOURS.md`. Un défaut connu ne se réécrit pas.
2. Chercher par usage réel : gestes rapides ou doubles, retour, rotation, appli tuée, stockage plein, appel entrant, projet vide ou énorme, noms étranges, chaque bouton et chaque état vide.
3. Prouver : un test rouge ciblé, dans un fichier de test NEUF (`Cherche18<Zone><Sujet>Test.kt`, ou un `.inc` neuf côté moteur), ou un rendu mesuré. Sans preuve jouée : « soupçon », rangé à part, jamais compté comme défaut.
4. Faire réfuter les défauts par un relecteur neuf (sous-agent) : ce qu'il réfute sort de la liste.

## Livrables, sur sa seule branche `eq/cherche-<zone>`
- `docs/audits/ultra/cherche-18/<zone>.md` : par défaut : numéro `C18-<zone>-NN`, gravité (grave, gêne, détail), écran, gestes, ce qu'on voit, cause (`fichier:ligne`), phrase d'acceptation vue de l'utilisateur, test rouge (`Classe#méthode`) ; puis « Soupçons », « Vu ailleurs », « Pas regardé » ; dernière ligne « Total : N graves, N gênes, N détails, N soupçons ».
- `docs/lots/C18-<ZONE>-N.md` : lots prêts à ouvrir, 40 lignes au plus, 6 à 15 défauts, fichiers exacts, fichiers interdits, tests de fin, et « Après : » avec les lots REP qui tiennent les mêmes fichiers (Benjamin ne doit voir aucun conflit).

## Interdits
Aucun fichier existant modifié : ni appli, ni moteur, ni banc, ni test, ni catalogue, ni `EN-COURS.md`. Seulement des fichiers neufs. Pas de fusion de l'intégration, pas de CI lancée, pas d'APK. Dépôt public : aucun audio, aucune chanson ni rien qui en dérive, aucun nom de pack ou de vendeur, aucun secret, aucune capture, aucun lien.
Fin : tout est poussé, un seul message au chef « fini <sha> » avec la ligne « Total ». S'arrêter quand deux passages de suite ne trouvent plus rien de prouvé.
