# Tour 9 · lot écrans-1214 v2 : relecture neuve

relu : 261aac0e (diff debdd395..261aac0e, app/src), par un sous-agent neuf, à l'aveugle, en lecture seule.
Garde transverse sur v2 : VERT (14 classes, 550 tests). Tests ciblés : verts (79 tests).

Mineurs (non corrigés, notés) :
- A3 : la phrase « toutes les tranches gardent la même hauteur » n'a pas de test direct ; le code la tient (bouton hors de strip_$index, mesuré par la sonde de FitFaders).
- A2 : le bouton est dans le cadre ombré du groupe Batterie, qui devient environ 50 dp plus haut que ses voisins ; les faders restent alignés (à voir sur la capture).
- A2 : la tête « ▸ » et le nouveau bouton font la même action ; TalkBack les annonce deux fois.
- A3 : le bouton suppose que la piste 0 est la batterie (supposition déjà faite plus haut dans Console.kt).
- A1 : delay(150) avant bringIntoView ; ça marche, mais c'est fragile. C'est une coroutine de l'interface, rien dans le thread audio.
- A4 : le test vérifie seulement une borne haute (cartes dans la moitié haute).

Verdict : 0 bloquant, 0 grave
