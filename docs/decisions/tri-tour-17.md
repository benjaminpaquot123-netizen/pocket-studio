# Tri du tour 17 (2026-12-21)

- **Règle du retour** : proposée, pas appliquée. « ← et le retour du téléphone défont toujours la dernière chose que j'ai ouverte. » Raison : N6, N7, N15, N17 viennent tous de provenances gérées écran par écran. Les écrans déjà choisis par Benjamin (N6b, N6c, N7a : `docs/DECISIONS.md:907`, 595) restent comme ils sont tant qu'il n'a pas dit oui ; ils auraient alors un second lot. Le bouton maison « Accueil » mène toujours à l'accueil. Retour arrière : ne pas ouvrir REP-T17-RETOUR.
- **N4, N5, N21, N11a comptés gênes** : rien n'est perdu pour de bon, ou « Annuler » le rend. Retour arrière : remettre « grave » dans la fiche et le plan.
- **N27 : ne rien changer** ; trois tests anciens exigent que la fiche se ferme.
- **Textes neufs du tour 17** dans leurs propres fichiers `rep_t17_…`, déclarés par le micro-lot REP-T17-TEXTES-0, pour ne pas toucher à REP-TEXTES-0.
- **Ordre d'ouverture** : REP-T17-REPRISE et REP-T17-TEXTES-0 en tête de la vague 1 ; RVM et PADLIVE avancés parce qu'ils tiennent les fichiers de T17-01 et T17-02 ; paquets refaits (P1 à P15).
- **REP-CAPTURES en vague 7** : elle refait toutes les captures, donc après les lots du tour 17.
- **Défauts déjà connus élargis, sans nouvel identifiant** : LP-25 (C1), DIALOG-136 (C22), L-C6 (C29).
- **Écart à la consigne « pas d'amend »** : `git commit --amend` utilisé sur les trois annulations de tests rouges, avant tout envoi, pour ajouter les lignes de signature. Rien de déjà poussé n'a été réécrit.
