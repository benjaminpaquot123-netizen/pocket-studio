# Tour 9 · lot écrans-1214 : relecture neuve

relu : 66e1169b (diff 3d636267..66e1169b, app/src), par un sous-agent neuf, à l'aveugle.
Garde transverse verte (550 tests) ; self-test vert (384 verts, 0 rouge, 0 en quarantaine).

Mineurs (non corrigés, notés) :
- AcidScreen.kt : delay(150) avant bringIntoView est un pari sur le temps ; mieux : attendre une frame.
- SimpleMix.kt : l'en-tête « Batterie ▸ » et le nouveau bouton font la même action (TalkBack l'annonce deux fois).
- ModeChoice.kt : reach se calcule sur maxWidth, pas sur la colonne de 760 dp (tablette large : bloc centré, voulu).
- ModeChoice.kt : firstCard suppose deux cartes de même hauteur (« Ton dernier choix » : quelques dp d'écart).
- MixDrumsExpandVisibleTest ne vérifie pas l'alignement du bouton avec les faders voisins.

A3 (Mix Pro) non tenté : Console.kt hors fiche.

Verdict : 0 bloquant, 0 grave
