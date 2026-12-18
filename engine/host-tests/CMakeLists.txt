cmake_minimum_required(VERSION 3.22)
project(pocket_studio_engine_host_tests C CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(CORE_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../src/main/cpp/core)
file(GLOB CORE_SOURCES CONFIGURE_DEPENDS ${CORE_DIR}/*.cpp ${CORE_DIR}/*.c)
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/daisysp.cmake)
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/open303.cmake)
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/libsamplerate.cmake)
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/signalsmith.cmake)
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/plaits.cmake)
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/freekicks.cmake)

add_library(ps_core STATIC ${CORE_SOURCES} ${DAISYSP_SOURCES} ${OPEN303_SOURCES} ${LIBSAMPLERATE_SOURCES} ${PLAITS_SOURCES} ${FREEKICKS_SOURCES})
target_include_directories(ps_core PUBLIC ${CORE_DIR})
target_include_directories(ps_core SYSTEM PUBLIC ${DAISYSP_INCLUDES} ${LIBSAMPLERATE_INCLUDES})
set_source_files_properties(${CMAKE_CURRENT_LIST_DIR}/../src/main/cpp/core/AcidTrack.cpp ${CMAKE_CURRENT_LIST_DIR}/core/AcidTrack.cpp ${OPEN303_SOURCES} PROPERTIES INCLUDE_DIRECTORIES "${OPEN303_INCLUDES}")
set_source_files_properties(${CMAKE_CURRENT_LIST_DIR}/../src/main/cpp/core/AcidTrack.cpp ${CMAKE_CURRENT_LIST_DIR}/core/AcidTrack.cpp PROPERTIES COMPILE_OPTIONS "-fno-strict-aliasing")
# Signalsmith (MIT, header-only): time-stretch, and the FFT of the analysers (onsets, tempo, key).
set_source_files_properties(${CORE_DIR}/TimeStretch.cpp ${CORE_DIR}/OnsetDetector.cpp ${CORE_DIR}/Analysis.cpp PROPERTIES INCLUDE_DIRECTORIES "${SIGNALSMITH_INCLUDES}")
# TinySoundFont (MIT, single header) is compiled in SoundFontPlayer.cpp only.
set_source_files_properties(${CORE_DIR}/SoundFontPlayer.cpp PROPERTIES INCLUDE_DIRECTORIES "${CMAKE_CURRENT_SOURCE_DIR}/../third_party/TinySoundFont" COMPILE_OPTIONS "-Wno-unused-parameter;-Wno-unused-function;-Wno-sign-compare;-Wno-unused-variable")
target_compile_options(ps_core PUBLIC ${DAISYSP_FORCE_INCLUDE})
# Third-party code is not held to our warning level.
set_source_files_properties(${DAISYSP_SOURCES} PROPERTIES COMPILE_OPTIONS "-w")
# Open303 type-puns floats through pointers: never let the optimiser assume strict aliasing there.
set_source_files_properties(${OPEN303_SOURCES} PROPERTIES COMPILE_OPTIONS "-w;-fno-strict-aliasing")
# Same math flags as the device build (engine/src/main/cpp/CMakeLists.txt).
target_compile_options(ps_core PRIVATE -Wall -Wextra -Werror -O3 -ffast-math -fno-finite-math-only)

add_executable(engine_tests engine_tests.cpp)
target_link_libraries(engine_tests PRIVATE ps_core)
target_compile_options(engine_tests PRIVATE -Wall -Wextra -Werror)
target_compile_definitions(engine_tests PRIVATE
    PS_REFERENCE_DIR="${CMAKE_CURRENT_SOURCE_DIR}/reference"
    PS_SAMPLES_DIR="${CMAKE_CURRENT_SOURCE_DIR}/../../app/src/test/resources/real-projects/brouillon-jumpup/samples"
    PS_OUTPUT_DIR="${CMAKE_CURRENT_BINARY_DIR}/renders")

enable_testing()
add_test(NAME engine_tests COMMAND engine_tests)

set_source_files_properties(${CORE_DIR}/PlaitsSynth.cpp ${CORE_DIR}/PlateReverb.cpp PROPERTIES COMPILE_OPTIONS "${PLAITS_SYSTEM_INCLUDE_FLAGS}" COMPILE_DEFINITIONS "${PLAITS_DEFINITIONS}")

# HIIR (WTFPL, header-only): oversampling in the master chain and the drive effects.
include(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/hiir.cmake)
target_include_directories(ps_core SYSTEM PUBLIC ${HIIR_INCLUDES})

# Song-analysis corpus runner: writes onsets/tempo/key results as JSON (see analysis_corpus.h).
add_executable(analysis_reference analysis_reference.cpp)
target_link_libraries(analysis_reference PRIVATE ps_core)
target_compile_options(analysis_reference PRIVATE -Wall -Wextra -Werror)
target_compile_definitions(analysis_reference PRIVATE
    PS_SAMPLES_DIR="${CMAKE_CURRENT_SOURCE_DIR}/../../app/src/test/resources/real-projects/brouillon-jumpup/samples")

# Audit stage 0: the engine's threads together (audio and UI), for ThreadSanitizer
# (scripts/host-tests-tsan.sh); built here too so that it always compiles.
add_executable(thread_tests thread_tests.cpp)
target_link_libraries(thread_tests PRIVATE ps_core)
target_compile_options(thread_tests PRIVATE -Wall -Wextra -Werror)

# MOTEUR-V21 (docs/lots/MOTEUR-V21.md): one small test program per defect, run right after it is
# built, so that scripts/host-tests.sh (which builds everything) fails when one of them fails.
foreach(v21 moteur_v21_freqshift moteur_v21_output moteur_v29_hotpath)
    add_executable(${v21} ${v21}.cpp)
    target_link_libraries(${v21} PRIVATE ps_core)
    target_include_directories(${v21} PRIVATE ${CMAKE_CURRENT_SOURCE_DIR}/../src/main/cpp/android)
    target_compile_options(${v21} PRIVATE -Wall -Wextra -Werror -O2)
    add_test(NAME ${v21} COMMAND ${v21})
    add_custom_command(TARGET ${v21} POST_BUILD COMMAND ${v21} VERBATIM)
endforeach()
# MS29-02: the smoother is checked under the engine's own float flags (CMakeLists of ps_core).
target_compile_options(moteur_v29_hotpath PRIVATE -O3 -ffast-math -fno-finite-math-only)
# Lot I (2026-12-09): the shifter's cost is counted in trig calls, not timed (moteur_v21_freqshift.cpp).
target_link_options(moteur_v21_freqshift PRIVATE
    -Wl,--wrap=cos,--wrap=sin,--wrap=sincos,--wrap=cosf,--wrap=sinf,--wrap=sincosf)

# Lot K2/K3 (2026-12-09): render costs counted in basic blocks run (cost_count.cpp), not timed: the
# same verdict on every machine and under any load. The engine's own sources are compiled a second
# time with -fsanitize-coverage=trace-pc; linked before ps_core, these copies are the ones used
# (third-party code is not counted). Not under the sanitizers (CXXFLAGS -fsanitize=...): their
# runtime brings its own coverage hooks, and their checks would change the count.
# moteur_v21_loadburst (K3-1) reads the engine's clock from the same count (a virtual clock).
if(NOT CMAKE_CXX_FLAGS MATCHES "-fsanitize=")
    add_library(ps_core_counted OBJECT ${CORE_SOURCES})
    target_link_libraries(ps_core_counted PRIVATE ps_core)
    target_compile_options(ps_core_counted PRIVATE -Wall -Wextra -Werror -O3 -ffast-math -fno-finite-math-only
        -fsanitize-coverage=trace-pc)
    # Counted objects first: their copies of the headers' inline functions are the ones kept.
    add_executable(cost_count $<TARGET_OBJECTS:ps_core_counted> cost_count.cpp)
    target_link_libraries(cost_count PRIVATE ps_core)
    target_compile_options(cost_count PRIVATE -Wall -Wextra -Werror -O2)
    target_link_options(cost_count PRIVATE -Wl,--wrap=_ZNSt6chrono3_V212steady_clock3nowEv)
    add_test(NAME cost_count COMMAND cost_count)
    # Lot MOTEUR-CHARGE-2: every engine source counted, third-party DSP included, for the counted
    # live player (engine/bench, ps_live_counted). Not built by default.
    add_library(ps_core_full_counted OBJECT EXCLUDE_FROM_ALL ${CORE_SOURCES} ${DAISYSP_SOURCES} ${OPEN303_SOURCES}
        ${LIBSAMPLERATE_SOURCES} ${PLAITS_SOURCES} ${FREEKICKS_SOURCES})
    target_link_libraries(ps_core_full_counted PRIVATE ps_core)
    target_compile_options(ps_core_full_counted PRIVATE -O3 -ffast-math -fno-finite-math-only -fsanitize-coverage=trace-pc)
    add_custom_command(TARGET cost_count POST_BUILD COMMAND cost_count VERBATIM)
    # Lot K4 (2026-12-09): engine_tests' timed checks judged on the counted clock (counted_clock.cpp).
    # The test file goes in a library linked after the counted objects, so that the counted copies of
    # the inline functions are kept; its main is pulled from the library.
    add_library(engine_tests_counted_main STATIC counted_clock.cpp)
    target_link_libraries(engine_tests_counted_main PRIVATE ps_core)
    target_compile_options(engine_tests_counted_main PRIVATE -Wall -Wextra -Werror)
    target_compile_definitions(engine_tests_counted_main PRIVATE
        PS_REFERENCE_DIR="${CMAKE_CURRENT_SOURCE_DIR}/reference"
        PS_SAMPLES_DIR="${CMAKE_CURRENT_SOURCE_DIR}/../../app/src/test/resources/real-projects/brouillon-jumpup/samples"
        PS_OUTPUT_DIR="${CMAKE_CURRENT_BINARY_DIR}/renders")
    add_executable(engine_tests_counted $<TARGET_OBJECTS:ps_core_counted>)
    set_target_properties(engine_tests_counted PROPERTIES LINKER_LANGUAGE CXX)
    target_link_libraries(engine_tests_counted PRIVATE engine_tests_counted_main ps_core)
    target_link_options(engine_tests_counted PRIVATE -Wl,--wrap=_ZNSt6chrono3_V212steady_clock3nowEv)
    add_test(NAME engine_tests_counted COMMAND engine_tests_counted)
    add_executable(moteur_v21_loadburst $<TARGET_OBJECTS:ps_core_counted> moteur_v21_loadburst.cpp)
    target_compile_definitions(moteur_v21_loadburst PRIVATE PS_COUNTED_CLOCK=1)
    # The engine's steady_clock::now() reads the counted work (moteur_v21_loadburst.cpp).
    target_link_options(moteur_v21_loadburst PRIVATE -Wl,--wrap=_ZNSt6chrono3_V212steady_clock3nowEv)
else()
    add_executable(moteur_v21_loadburst moteur_v21_loadburst.cpp)
endif()
target_link_libraries(moteur_v21_loadburst PRIVATE ps_core)
target_compile_options(moteur_v21_loadburst PRIVATE -Wall -Wextra -Werror -O2)
add_test(NAME moteur_v21_loadburst COMMAND moteur_v21_loadburst)
add_custom_command(TARGET moteur_v21_loadburst POST_BUILD COMMAND moteur_v21_loadburst VERBATIM)

# Lot sondes (2026-12-09): the callback's probes (time-share bins, frames range, CPU time), run after build.
add_executable(callback_probes callback_probes.cpp)
target_link_libraries(callback_probes PRIVATE ps_core)
target_compile_options(callback_probes PRIVATE -Wall -Wextra -Werror -O2)
add_test(NAME callback_probes COMMAND callback_probes)
add_custom_command(TARGET callback_probes POST_BUILD COMMAND callback_probes VERBATIM)
