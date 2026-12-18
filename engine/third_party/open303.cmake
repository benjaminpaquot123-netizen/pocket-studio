# Open303 (Robin Schmidt, MIT) DSP sources. Headers are only included from AcidTrack.cpp:
# they define global macros (PI, INLINE...) we keep out of the rest of the engine.
set(OPEN303_ROOT ${CMAKE_CURRENT_LIST_DIR}/Open303/Source/DSPCode)
file(GLOB OPEN303_SOURCES ${OPEN303_ROOT}/*.cpp ${OPEN303_ROOT}/*.c)
set(OPEN303_INCLUDES ${OPEN303_ROOT})

# A fresh clone without submodules (cloud containers, scripts/live-bench.sh) has empty third_party folders:
# fetch the engine's submodules once, here, before any of them is read (DaisySP lists its files explicitly,
# so it is fine; libsamplerate, signalsmith and TinySoundFont are read after this file).
if(NOT EXISTS ${OPEN303_ROOT}/rosic_MipMappedWaveTable.cpp)
    get_filename_component(_ps_repo ${CMAKE_CURRENT_LIST_DIR}/../.. ABSOLUTE)
    find_package(Git QUIET)
    if(GIT_FOUND AND EXISTS ${_ps_repo}/.gitmodules)
        # Gradle configures every ABI at once: one fetch at a time (a lock in the git dir, never committed),
        # and the ones that waited find the sources there and skip it.
        # The common git dir: worktrees of one clone share their submodules' fetch, and so the lock.
        execute_process(COMMAND ${GIT_EXECUTABLE} rev-parse --path-format=absolute --git-common-dir WORKING_DIRECTORY ${_ps_repo}
                        OUTPUT_VARIABLE _ps_git_dir OUTPUT_STRIP_TRAILING_WHITESPACE RESULT_VARIABLE _ps_git_rc)
        if(NOT _ps_git_rc EQUAL 0 OR _ps_git_dir STREQUAL "")
            set(_ps_git_dir ${CMAKE_BINARY_DIR})
        endif()
        file(LOCK ${_ps_git_dir}/ps-engine-submodules.lock GUARD FILE TIMEOUT 900 RESULT_VARIABLE _ps_lock_rc)
        if(NOT EXISTS ${OPEN303_ROOT}/rosic_MipMappedWaveTable.cpp)
            message(STATUS "Engine submodules missing: git submodule update --init --depth=1 -- engine/third_party")
            execute_process(COMMAND ${GIT_EXECUTABLE} submodule update --init --depth=1 -- engine/third_party
                            WORKING_DIRECTORY ${_ps_repo} RESULT_VARIABLE _ps_sub_rc)
        endif()
        if(_ps_lock_rc EQUAL 0)
            file(LOCK ${_ps_git_dir}/ps-engine-submodules.lock RELEASE)
        endif()
    endif()
    if(NOT EXISTS ${OPEN303_ROOT}/rosic_MipMappedWaveTable.cpp)
        message(FATAL_ERROR "Open303 sources missing (${OPEN303_ROOT}): run "
                            "`git submodule update --init -- engine/third_party` at the repository root")
    endif()
    file(GLOB OPEN303_SOURCES ${OPEN303_ROOT}/*.cpp ${OPEN303_ROOT}/*.c)
endif()

# Patch, applied to a copy so the submodule stays pristine: initPrototypeTable() clears
# tableLength+4 entries of a tableLength array (4 doubles written past its end, found by UBSan).
set(_wt ${OPEN303_ROOT}/rosic_MipMappedWaveTable.cpp)
file(READ ${_wt} _wt_content)
# Re-run the configure (and so the patches) when the pinned source changes.
set_property(DIRECTORY APPEND PROPERTY CMAKE_CONFIGURE_DEPENDS ${_wt})
string(REGEX REPLACE "(for\\(int i=0; i<)\\(tableLength\\+4\\)(; i\\+\\+\\)[ \t\r\n]*prototypeTable\\[i\\] = 0\\.0;)"
       "\\1tableLength\\2" _wt_patched "${_wt_content}")
if(_wt_patched STREQUAL _wt_content)
    message(FATAL_ERROR "Open303 patch no longer applies: check rosic_MipMappedWaveTable.cpp")
endif()
# Second patch: generateMipMap() kept its spectrum and loop indices in function statics, shared by every
# wavetable of the process. Two engines built at once (an export on its own thread, the live engine)
# scribbled over each other: wrong tables, or a native crash (report 0.22.1). Plain locals instead
# (16 KiB on the stack, construction only: never on the audio thread).
set(_wt_before "${_wt_patched}")
string(REGEX REPLACE "static double spectrum\\[tableLength\\];" "double spectrum[tableLength];" _wt_patched "${_wt_patched}")
string(REGEX REPLACE "static[ \t]+int[ \t]+t[ \t]*,[ \t]*i[ \t]*;" "int t, i;" _wt_patched "${_wt_patched}")
string(FIND "${_wt_patched}" "static double spectrum" _wt_left)
string(FIND "${_wt_patched}" "int t, i;" _wt_has_i)
string(REGEX MATCH "static[ \t]+int[ \t]+t[ \t]*," _wt_left_i "${_wt_patched}")
if(_wt_patched STREQUAL _wt_before OR NOT _wt_left EQUAL -1 OR _wt_left_i OR _wt_has_i EQUAL -1)
    message(FATAL_ERROR "Open303 generateMipMap patch no longer applies: check rosic_MipMappedWaveTable.cpp")
endif()
set(_patched_dir ${CMAKE_CURRENT_BINARY_DIR}/open303_patched)
file(WRITE ${_patched_dir}/rosic_MipMappedWaveTable.cpp "${_wt_patched}")
list(REMOVE_ITEM OPEN303_SOURCES ${_wt})
list(APPEND OPEN303_SOURCES ${_patched_dir}/rosic_MipMappedWaveTable.cpp)
