# R1 (v25) : cause du domino « touché sous une autre fenêtre »

Rapport : BenStudio Test v25, commit testé 3c6abd3a5 (téléphone de Benjamin).

## Cause : robot (zone bentest), pas l'appli

- Premier scénario fautif : `t10_rec_tutoa_61` (test 10 sur 112). Il réussit, mais il
  laisse ouvert le choix du tuto (`tuto_chooser`), qui est une fenêtre de dialogue à part.
- Avant chaque test, `Remise.avantEtape` ne remettait le studio à zéro qu'après un échec
  ou devant un plein écran ou une feuille (`_sheet`). Une fenêtre de dialogue n'entrait pas
  dans ces cas. À partir de `t10_rec_tutob_57`, chaque scénario touche donc
  `top_projects` ou `tab_*` sous le dialogue, et la règle « un doigt ne l'atteindrait pas »
  le refuse (82 des 84 « non mesurés »).
- Même après un échec, `Remise.avant()` s'arrêtait dès qu'il lisait les repères du studio
  (`space_bar`…). Ces repères se lisent aussi sous le dialogue, donc la boucle ne fermait
  jamais la fenêtre.
- Côté appli, rien à corriger : `tuto_chooser_back` ferme le choix (TutoPanel.kt:2315),
  et le retour le ferme aussi (scénarios `motive_tuto_retour`, `moyen_tuto_simple`).

## Correction

- `Remise` ferme toute fenêtre restée ouverte comme le ferait un doigt. Pour une fenêtre
  connue, il touche son bouton visible (`tuto_chooser_back`). Pour une fenêtre inconnue,
  il fait un retour. Il le fait avant chaque test et dans la boucle de reprise, et il
  l'écrit en NOTE dans le carnet.
- Le studio n'est déclaré « prêt » que si aucune fenêtre ne le couvre.
- `InAppDriver.sousUneFenetre` dit si au moins deux repères du studio sont couverts. Ce
  seuil évite de prendre la pastille de retours pour un dialogue.
- La règle « touché sous une autre fenêtre » reste inchangée.
- Test : `app/src/test/java/com/pocketstudio/bentest/RepriseV25Test.kt`.

Scénarios débloqués attendus : les 82 « touché sous une autre fenêtre », à partir de
`t10_rec_tutob_57`.

## Relecture neuve (sous-agent, code seul)

Rien de grave : la boucle de fermeture est bornée (4 essais au plus), aucun retour n'est
pressé sur un studio dégagé, la règle « touché sous une autre fenêtre » est intacte, et les
petites fenêtres (pastille, bulles) ne sont pas prises pour un dialogue. Points mineurs
laissés tels quels :
- `tuto_chooser` existe aussi dans la page Nouveau projet. Le refermer là est sans danger,
  mais la note du carnet dit alors « par-dessus le studio ».
- Le seuil réel de `sousUneFenetre` (au moins deux repères, tous couverts) n'a pas de test
  unitaire : le faux téléphone le simule.
- La fermeture dans la boucle `avant()` n'est pas testée seule, parce que `avantEtape`
  ferme le dialogue avant elle.
