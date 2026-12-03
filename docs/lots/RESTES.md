# RESTES : note du correcteur (2026-12-03, branche eq/restes depuis eq/paquet-st2 f98df4ddc)

## R7 ps_live et ps_render ne se compilent pas
Avant (rouge), conteneur neuf, sous-modules non récupérés :
`cmake -S engine/bench -B build` → « file failed to open for reading … Open303/Source/DSPCode/rosic_MipMappedWaveTable.cpp »
puis « Open303 generateMipMap patch no longer applies ». Cause : le sous-module Open303 (et les autres de
engine/third_party) n'est pas récupéré ; avec Open303 récupéré, les deux patchs s'appliquent tels quels.
Après (vert) : open303.cmake récupère les sous-modules de engine/third_party quand Open303 manque
(`git submodule update --init --depth=1 -- engine/third_party`), sinon message clair. Même conteneur, sous-modules
désinitialisés : configure 0, `cmake --build --target ps_render ps_live` 0, ps_live et ps_render produits.
