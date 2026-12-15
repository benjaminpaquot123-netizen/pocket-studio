# Tour 9 : lot « remix-1214 » (rapport)

Base : `ccr-80af1a1b-mn0wec` (32e062f4f). Branche : `eq/remix-1214` (même tête que `eq/tour-9-remix-1214`). Tout est « tenté » (pas encore constaté par un testeur neuf).

- B1 : l'avertissement de mémoire du Remix dit « mémoire vive (RAM) » dans les 14 langues (4 clés : appareil trop petit, pas assez libre, contrôle du service, plein pendant la séparation). Rouge e7ca7345, vert 0d3433c6.
- B2 : la mémoire libre s'arrondit au dixième par en dessous, le besoin par au-dessus : jamais deux nombres égaux. Rouge e7ca7345, vert 0d3433c6.
- B3 : pendant la séparation, SeparationAnim montre batterie, basse, voix puis reste, une piste de plus à chaque quart (Canvas, hauteurs calculées une fois, rien d'alloué par image). Rouge e7ca7345, vert 0d3433c6. Captures de référence Remix réenregistrées (e4658675).

tests: *RemixMemoryWordingTest *SeparationAnimTest *RemixMemoryTest *RemixOneBarTest *SeparationServiceTest *F21CancelSaysCancelledTest
fichiers: app/screenshots/remix.png app/screenshots/tablet/land_remix.png app/screenshots/tablet/remix.png app/screenshots/tablet8/land_remix.png app/screenshots/tablet8/remix.png app/src/main/java/com/pocketstudio/app/remix/RemixMemory.kt app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt app/src/main/java/com/pocketstudio/app/remix/SeparationAnim.kt app/src/main/java/com/pocketstudio/app/remix/SeparationService.kt app/src/test/java/com/pocketstudio/app/remix/RemixMemoryWordingTest.kt app/src/test/java/com/pocketstudio/app/remix/SeparationAnimTest.kt docs/audits/ultra/tour-9-remix-1214-rapport.md docs/audits/ultra/tour-9-remix-1214-relecture.md project-model/src/main/resources/i18n/

## Chemins

chemin: Remix, appareil de 4 Go | test: RemixMemoryWordingTest#theWarningSaysRam
chemin: Remix, avertissement de mémoire (toutes les quantités) | test: RemixMemoryWordingTest#neverTheSameTwoNumbers
chemin: Remix, séparation au début | test: SeparationAnimTest#theFourStemsAppearWhileSeparating
chemin: Remix, séparation vers la fin | test: SeparationAnimTest#allFourShownNearTheEnd
