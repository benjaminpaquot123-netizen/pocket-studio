// ps_live_counted (lot MOTEUR-CHARGE-2): ps_live with the audio thread's time COUNTED, not timed.
// Every engine source (ours and the third-party DSP code) is compiled with
// -fsanitize-coverage=trace-pc: each basic block run adds one tick. The maths library is not
// instrumented, so its calls are wrapped (-Wl,--wrap=...) and charged a fixed weight each, close to
// their cost in basic blocks. ps_live reads the thread's CPU time with clock_gettime; under this
// build that clock returns the ticks (one tick = one nanosecond), so --cpu-out and the CPU report
// give the counted cost of each block: the same verdict on every machine and under any load.
#include <chrono>
#include <cmath>
#include <cstdint>
#include <ctime>

static uint64_t g_ticks = 0;

extern "C" void __sanitizer_cov_trace_pc() { ++g_ticks; }

extern "C" int __real_clock_gettime(clockid_t, timespec*);
extern "C" int __wrap_clock_gettime(clockid_t id, timespec* ts) {
    if (id != CLOCK_THREAD_CPUTIME_ID) return __real_clock_gettime(id, ts);
    ts->tv_sec = time_t(g_ticks / 1000000000ull);
    ts->tv_nsec = long(g_ticks % 1000000000ull);
    return 0;
}

// The engine's command time share reads steady_clock::now: the counted clock keeps it deterministic.
extern "C" std::chrono::steady_clock::time_point __wrap__ZNSt6chrono3_V212steady_clock3nowEv() {
    return std::chrono::steady_clock::time_point(std::chrono::nanoseconds(int64_t(g_ticks)));
}

// Weights in basic blocks per call (glibc's vector-free paths, x86-64 and AArch64 alike in order).
#define PS_WRAP1(ret, name, T, w)                                     \
    extern "C" ret __real_##name(T);                                  \
    extern "C" ret __wrap_##name(T x) { g_ticks += w; return __real_##name(x); }
#define PS_WRAP2(ret, name, T, w)                                     \
    extern "C" ret __real_##name(T, T);                               \
    extern "C" ret __wrap_##name(T x, T y) { g_ticks += w; return __real_##name(x, y); }

PS_WRAP1(float, expf, float, 3)
PS_WRAP1(double, exp, double, 4)
PS_WRAP1(float, exp2f, float, 3)
PS_WRAP1(double, exp2, double, 4)
PS_WRAP1(float, logf, float, 3)
PS_WRAP1(double, log, double, 4)
PS_WRAP1(float, log2f, float, 3)
PS_WRAP1(double, log2, double, 4)
PS_WRAP1(float, log10f, float, 4)
PS_WRAP1(double, log10, double, 5)
PS_WRAP1(float, log1pf, float, 4)
PS_WRAP1(double, log1p, double, 5)
PS_WRAP2(float, powf, float, 6)
PS_WRAP2(double, pow, double, 8)
PS_WRAP1(float, tanhf, float, 5)
PS_WRAP1(double, tanh, double, 6)
PS_WRAP1(double, sinh, double, 6)
PS_WRAP1(float, sinf, float, 4)
PS_WRAP1(double, sin, double, 5)
PS_WRAP1(float, cosf, float, 4)
PS_WRAP1(double, cos, double, 5)
PS_WRAP1(float, tanf, float, 5)
PS_WRAP1(double, tan, double, 6)
PS_WRAP2(double, atan2, double, 6)
PS_WRAP1(double, sqrt, double, 1)

extern "C" void __real_sincosf(float, float*, float*);
extern "C" void __wrap_sincosf(float x, float* s, float* c) { g_ticks += 6; __real_sincosf(x, s, c); }
extern "C" void __real_sincos(double, double*, double*);
extern "C" void __wrap_sincos(double x, double* s, double* c) { g_ticks += 7; __real_sincos(x, s, c); }
