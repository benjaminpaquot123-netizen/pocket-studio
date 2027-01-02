/* Lock-free replacement for rand() inside DaisySP (compiled with -Drand=ps_fast_rand).
 * Bionic's rand() takes a mutex, which is forbidden on the audio thread.
 * No thread-local storage either: its first use on a new audio thread makes bionic allocate and
 * lock (the library is loaded with dlopen).
 *
 * A drum voice draws from a state of its own while it renders (ps_rand_enter / ps_rand_leave):
 * its noise is then the same whatever the callback's size and whichever voices play with it.
 * That state lives in a slot owned by the rendering thread (found by pthread_self, a plain read),
 * so the export's worker thread and the live audio thread never draw from each other's state:
 * an export made while the song plays is the same file every time (report 0.22.1-7).
 * Outside a voice (or with every slot taken), one shared state, read and written with relaxed
 * atomics: two threads may now and then draw the same number, harmless for noise. */
#include <pthread.h>
#include <stdatomic.h>
#include <stdint.h>
#include <stdlib.h>

#define PS_RAND_SLOTS 8
#define PS_RAND_SEED 0x9E3779B9u

static _Atomic uint32_t ps_rand_state = PS_RAND_SEED;
static _Atomic uintptr_t ps_rand_owner[PS_RAND_SLOTS];  /* 0: free, else the owning thread */
static _Atomic uint32_t ps_rand_slot_state[PS_RAND_SLOTS];

static uint32_t ps_rand_next(uint32_t x) {
    x ^= x << 13;
    x ^= x >> 17;
    x ^= x << 5;
    return x;
}

static uintptr_t ps_rand_self(void) {
    return (uintptr_t)pthread_self();
}

int ps_fast_rand(void) {
    const uintptr_t self = ps_rand_self();
    _Atomic uint32_t* state = &ps_rand_state;
    for (int i = 0; i < PS_RAND_SLOTS; ++i) {
        if (atomic_load_explicit(&ps_rand_owner[i], memory_order_relaxed) == self) {
            state = &ps_rand_slot_state[i];
            break;
        }
    }
    const uint32_t x = ps_rand_next(atomic_load_explicit(state, memory_order_relaxed));
    atomic_store_explicit(state, x, memory_order_relaxed);
    return (int)(x % ((uint32_t)RAND_MAX + 1u));
}

/* The calling thread draws from `state` (0: the seed) until ps_rand_leave. Returns the slot, or -1
 * when every slot is taken (the caller then swaps the shared state with ps_rand_exchange). */
int ps_rand_enter(uint32_t state) {
    const uintptr_t self = ps_rand_self();
    for (int i = 0; i < PS_RAND_SLOTS; ++i) {
        uintptr_t expected = 0;
        if (atomic_compare_exchange_strong_explicit(&ps_rand_owner[i], &expected, self,
                                                    memory_order_acquire, memory_order_relaxed)) {
            atomic_store_explicit(&ps_rand_slot_state[i], state ? state : PS_RAND_SEED, memory_order_relaxed);
            return i;
        }
    }
    return -1;
}

/* Frees the slot from ps_rand_enter; returns the state it reached. */
uint32_t ps_rand_leave(int slot) {
    const uint32_t state = atomic_load_explicit(&ps_rand_slot_state[slot], memory_order_relaxed);
    atomic_store_explicit(&ps_rand_owner[slot], 0, memory_order_release);
    return state;
}

/* The shared state swapped for `state` (never 0); returns the one it had. */
uint32_t ps_rand_exchange(uint32_t state) {
    return atomic_exchange_explicit(&ps_rand_state, state ? state : PS_RAND_SEED, memory_order_relaxed);
}
