// Runner of the CHERCHE-18 red tests (zone « moteur »). It stays out of CMakeLists.txt on purpose: these tests are
// red today. The build command is in docs/audits/ultra/cherche-18/moteur.md. Usage: cherche18 [test name]
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <string>
#include <vector>

#include "Engine.h"

static int g_failures = 0;
#define CHECK(cond)                                                          \
    do {                                                                     \
        if (!(cond)) {                                                       \
            std::printf("  CHECK failed line %d: %s\n", __LINE__, #cond);    \
            ++g_failures;                                                    \
        }                                                                    \
    } while (0)

#include "cherche18_moteur_tests.inc"

int main(int argc, char** argv) {
    const char* only = argc > 1 ? argv[1] : nullptr;
    struct Test { const char* name; void (*fn)(); };
    const Test tests[] = {PS_CHERCHE18_TESTS};
    int red = 0;
    for (const auto& t : tests) {
        if (only && std::strcmp(only, t.name) != 0) continue;
        const int before = g_failures;
        t.fn();
        const bool ok = g_failures == before;
        red += ok ? 0 : 1;
        std::printf("[%s] %s\n", ok ? " OK " : "FAIL", t.name);
    }
    return red == 0 ? 0 : 1;
}
