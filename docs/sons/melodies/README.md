# Écouter des sons de mélodie (lots SON-MÉLODIES)

Outils dans `scripts/son/melodies/`. Tout ce qui sort (packs, WAV, MP3, page) reste hors git.

1. `packs.sh DIR` : télécharge les packs publiés dans DIR (relancé, il ne retélécharge rien).
2. Écrire `docs/sons/melodies/<lot>.json` :
   `{"lot": "<lot>", "d_abord": ["dubstep"], "styles": {"dubstep": {"avant": {...}, "a": {...}, "b": {...}}}}`.
   Une case : `{"sound": "<son écrit comme dans les recettes>", "piste": n, "etiquette": "3 mots",`
   `"fx": [...] facultatif, "keys": [bas, haut] pour un instrument lib: (défaut 36-96)}`.
   Les packs `sel_*` installés dans DIR sont acceptés le temps du rendu.
3. `verifier.py` : un son sert à 2 styles au plus, jamais deux styles d'une même famille,
   jamais deux fois dans un fichier ; A et B viennent de deux pistes différentes.
4. `rendre.sh <lot> <colonne> OUT --packs DIR` pour chaque colonne (avant, a, b) :
   une passe Gradle, l'écoute en direct, un WAV par style dans `OUT/<colonne>/wav/`.
   Refus net (code 3, rien de rendu) si un son échantillonné manque dans DIR.
   StyleRecipes.kt est remis comme avant, même en cas d'arrêt.
5. `mesurer.py OUT` : `OUT/mesures.json` (LUFS, crête, côtés/centre, écart de timbre, alertes).
6. `extrait.py OUT` : `OUT/mp3/<style>-<colonne>.mp3`, même passage de 20 s, -16 LUFS, crête < -1 dBFS.
7. `page.py <lot> OUT/mp3` : `OUT/mp3/page.html`, à publier en page Artifact privée avec les MP3
   en fichiers joints et `capabilities: {db: {}}`. Les choix vont dans la collection `choix`
   (document `<style>-<colonne>`) ; le chef les relit avec ArtifactData `list`.

Machine neuve : `git submodule update --init --recursive` (sources du moteur) avant le premier rendu.
Tests : `scripts/son/melodies/tests/run.sh`.
