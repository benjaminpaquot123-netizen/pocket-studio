# REP-PAGE-AUDIO : rapport (en cours, bloqué sur un fichier)

Base : a3c3aae48c. Sur la base, 9 classes anciennes de la page jouées : 36 tests, 0 rouge.

## Où on en est
- Défaut 3 (moyen) : réparé, vert 10e2372b08. Au-dessus de 130 % de lettres (téléphone × interface), « … arrive à la prochaine mesure… » se pose par-dessus le haut de la page : rien ne descend. Avant : 56 dp à 150 %, 70 dp à 200 %. À 100 et 130 % : déjà vert, inchangé.
- Défauts 1 (grave) et 2 (moyen) : test rouge écrit (`RepPageAudioReachTest`, 6 rouges sur 7 ; le français sous le message est déjà fait), pas encore corrigés : il manque l'accord pour un fichier.

## Ce qui bloque
L'en-tête « ← Retour au morceau / Ma voix » (`SimpleAudioHead`, `app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt:55-82`) se dessine avant ma page et prend toute la place : le titre, serré à côté du retour, s'écrit une lettre par ligne (253 dp de haut à 130 × 200 %). « Partie : A » défile déjà avec la page depuis 10e2372b08 ; cela ne suffit pas (32 dp restants à 130 × 150 %, 0 à 130 × 200 %).

Lignes voulues, essayées puis retirées (la seconde partie est dans un fichier permis) :

```diff
diff --git a/app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt b/app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt
index 1b4116c84c..2aafb1cb33 100644
--- a/app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt
+++ b/app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt
@@ -8,6 +8,7 @@ import androidx.compose.foundation.layout.Arrangement
 import androidx.compose.foundation.layout.Box
 import androidx.compose.foundation.layout.Column
 import androidx.compose.foundation.layout.ColumnScope
+import androidx.compose.foundation.layout.FlowRow
 import androidx.compose.foundation.layout.Row
 import androidx.compose.foundation.layout.fillMaxWidth
 import androidx.compose.foundation.layout.heightIn
@@ -52,9 +53,11 @@ import kotlinx.coroutines.launch
 
 @Composable
 @NonRestartableComposable
-internal fun ColumnScope.SimpleAudioHead(shell: Shell) {
+internal fun ColumnScope.SimpleAudioHead(shell: Shell, inPage: Boolean = false) {
     val trail = shell.trail
     val audioPage by shell.audioPageState
+    // Lot REP-PAGE-AUDIO: in very big letters « Ma voix » draws it itself, at the top of what scrolls.
+    if (!inPage && audioPage == 0 && voicePageScrollsWhole()) return
     val go = shell.go
     val trailBack = shell.trailBack
     val guideTakesBack = shell.guideTakesBack
@@ -65,7 +68,8 @@ internal fun ColumnScope.SimpleAudioHead(shell: Shell) {
     val backLabel = if (audioPage == 1) tr("Mon morceau") else trail.last?.label ?: tr("Accueil")
     val audioBack = { if (audioPage == 1) { trail.clear(); go(AppTab.Morceau) } else trailBack() }
     androidx.activity.compose.BackHandler(enabled = !guideTakesBack, onBack = audioBack)
-    Row(Modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
+    // The title goes under the way back when they do not fit side by side (one letter a line at 200 % before).
+    FlowRow(Modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
         TextButton(onClick = audioBack, modifier = Modifier.heightIn(min = 48.dp).testTag("remix_back")) {
             Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
             Text(" " + backLabel)
diff --git a/app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt b/app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt
index 1c8a504f18..00b06814ed 100644
--- a/app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt
+++ b/app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt
@@ -150,6 +150,7 @@ internal fun ColumnScope.VoicePage(shell: Shell) {
     } else Box(Modifier.fillMaxSize()) {
         com.pocketstudio.app.sounds.PresetStars {
             tracks(Modifier) {
+                if (simple) SimpleAudioHead(shell, inPage = true)
                 PartHeaderLine(rhythmVm, simple, keepsNotePlace = true, waitingApart = true)
                 if (!simple) VoiceDotLine()
             }
```

Avec elles : `RepPageAudioReachTest`, `RepPageAudioWaitingTest`, `SimpleModeAuditTest`, `RepEtage1cAudioBigTextTest`, `Cma89RecordStaysPutTest` : 28 tests, 0 rouge. Hauteur de la liste, message fermé, interface 130 % : 312 dp à 150 %, 253 dp à 200 % (fr, de, nl) ; avec le message, interface 100 %, lettres 200 % : 214 dp en allemand, 252 en français et néerlandais.
Effet voisin : `FlowRow` sert aussi à l'en-tête du Remix du Mode simple ; quand le titre tient à côté du retour, rien ne change.

## Ce qui resterait hors du lot
Interface 130 %, lettres 200 % ET message affiché : la barre du haut, le message et les barres du bas prennent tout, la page fait 0 dp jusqu'à « Compris ». De même à 130 % × 100 % avec le message (déjà ainsi sur la base).

## Pas encore fait
garde-transverse, self-test, captures finales, relecture neuve, pré-vol : après l'accord.
