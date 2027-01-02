package com.pocketstudio.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * Lot P-33, the engine's audio tracks (AudioTracks.cpp), built as it is and played on its own: a take moved keeps its attack
 * (S-n1-1), starts without a click (S-37-2), ends without one (N-n1-1), and what goes on after the song's end (S-86-8).
 */
class P33MoteurTest {
    private fun of(name: String): Double = heard.getValue(name)

    @Test fun aMovedTakeKeepsItsAttackRightOnItsNewStart() {
        assertTrue("on the start: ${of("attack_on_start")} dB", of("attack_on_start") > -0.5)
        assertTrue("after it: ${of("attack_after_start")} dB", of("attack_after_start") > -0.5)
    }

    @Test fun aMovedTakeKeepsItsAttackOutOfTheRoomsNoiseOrAShortSilence() =
        assertTrue("${of("attack_from_little")} dB", of("attack_from_little") > -0.5)

    /** A start on a wave that crosses zero does not leap: nothing to soften. */
    @Test fun aStartWhereTheWaveIsAtZeroKeepsItsLevel() = assertTrue("${of("wave_at_zero")} dB", of("wave_at_zero") > -0.5)

    @Test fun aTakeMovedEarlierStartsWithoutAClick() = assertTrue("${of("moved_jump")}", of("moved_jump") < 0.02)

    @Test fun aTakeCutDeadEndsWithoutAClick() = assertTrue("${of("cut_end_jump")}", of("cut_end_jump") < 0.01)

    @Test fun aTakeStoppedByItsCutEndDoesNotClickEither() = assertTrue("${of("cut_end_stop_jump")}", of("cut_end_stop_jump") < 0.01)

    /** Control: a loop whose passes join is untouched; a frame short of its loop (a tempo rounds it), no hole either. */
    @Test fun aLoopWhosePassesJoinStaysWhole() {
        assertEquals(0.0, of("loop_seam_24000"), 1e-6)
        for (n in listOf(23999, 23998)) assertTrue("$n: ${of("loop_seam_$n")}", of("loop_seam_$n") < 0.01)
    }

    /** What « Geler la piste » leaves after the song: a whole number of seconds, eight at most, told by its last frames. */
    @Test fun aFrozenTracksLongTailRingsOnAfterTheSong() {
        for (left in listOf(48000, 96000, 384000)) assertEquals("$left", 1.0, of("song_end_$left"), 0.0)
    }

    /** Frozen, then the song made shorter: the bars taken off never come back after its end. */
    @Test fun aSongMadeShorterAfterTheFreezeStopsAtItsEnd() {
        for (left in listOf(96000, 144000, 384000)) assertEquals("$left", 0.0, of("song_end_shorter_$left"), 0.0)
    }

    /** « Normaliser » on a frozen sound: its last note still goes on. */
    @Test fun aFrozenTrackMadeLouderRingsOnToo() {
        for (seconds in listOf(2, 8)) for (gain in listOf(37, 310)) assertEquals("$seconds s, $gain %", 1.0, of("song_end_louder_${seconds}_$gain"), 0.0)
    }

    /** « Fondu à la fin » is heard over the song's end, however long the tail: over one second after it, as ever. */
    @Test fun aFrozenTracksFadeIsHeardAtTheSongsEnd() {
        for (seconds in listOf(1, 2, 8)) assertEquals("$seconds", 0.15, of("song_end_faded_$seconds"), 0.01)
    }

    /** « Garder la sélection » from further in: whole eighths go into its start, the rest into its place. */
    @Test fun aFrozenTrackCutAtItsStartRingsOnToo() {
        for (cut in listOf(4800, 12000, 16000)) assertEquals("$cut", 1.0, of("song_end_cut_$cut"), 0.0)
    }

    /** « Décaler » moves its end too, by 300 ms at most. */
    @Test fun aFrozenTrackMovedALittleRingsOnToo() {
        for (by in listOf(-14400, -240, 480, 14400)) assertEquals("$by", 1.0, of("song_end_moved_$by"), 0.0)
    }

    @Test fun anOrdinaryRecordingStopsWithTheSong() {
        for (left in listOf(12000, 30000, 57600, 140000, 432000)) assertEquals("$left", 0.0, of("song_end_$left"), 0.0)
        assertEquals("one that starts after the song does", 0.0, of("song_end_late"), 0.0)
        assertEquals("one that ends in silence after whole seconds", 0.0, of("song_end_quiet"), 0.0)
        assertEquals("one still singing whole seconds after the song", 0.0, of("song_end_loud"), 0.0)
    }

    private companion object {
        /** The program's lines, « name value ». Built once for the class. */
        val heard: Map<String, Double> by lazy {
            val dir = Files.createTempDirectory("p33").toFile()
            try {
                val core = File("../engine/src/main/cpp/core")
                val source = File(dir, "p33.cpp").apply { writeText(PROGRAM) }
                val exe = File(dir, "p33")
                run("g++", "-std=c++20", "-O1", "-I", core.path, source.path, File(core, "AudioTracks.cpp").path, "-o", exe.path)
                run(exe.path).lines().filter { it.isNotBlank() }.associate { it.substringBefore(' ') to it.substringAfter(' ').toDouble() }
            } finally {
                dir.deleteRecursively()
            }
        }

        fun run(vararg command: String): String {
            val p = ProcessBuilder(*command).redirectErrorStream(true).start()
            val said = p.inputStream.bufferedReader().readText()
            check(p.waitFor() == 0) { said.take(2000) }
            return said
        }

        val PROGRAM = """
        #include <cmath>
        #include <cstdio>
        #include <vector>
        #include "AudioTracks.h"
        namespace ps {
        // The engine's own makes it at another rate if need be (a library): the rate is the same here.
        Sample* Sample::create(const float* d, int64_t frames, int channels, int, int) {
            auto* s = new Sample();
            s->data_.assign(d, d + frames * channels);
            s->frames_ = frames;
            s->channels_ = channels;
            return s;
        }
        }
        using namespace ps;
        using V = std::vector<float>;
        constexpr int R = 48000;
        struct Rig {
            AudioTracks a;
            V out;
            std::vector<V> l{AudioTracks::kTracks, V(256)}, r{AudioTracks::kTracks, V(256)};
            Rig(const V& d, bool song, int start, int offset, int loop, int ch = 1) {
                a.prepare(R);
                a.install(0, Sample::create(d.data(), int64_t(d.size()) / ch, ch, R, R));
                a.setParam(0, AudioTracks::Song, song);
                a.setParam(0, AudioTracks::Start, float(start));
                a.setParam(0, AudioTracks::Offset, float(offset));
                a.setParam(0, AudioTracks::LoopSteps, float(loop));
            }
            void block(int n) {
                float *pl[AudioTracks::kTracks], *pr[AudioTracks::kTracks];
                for (int k = 0; k < AudioTracks::kTracks; ++k) {
                    std::fill(l[k].begin(), l[k].end(), 0.0f);
                    std::fill(r[k].begin(), r[k].end(), 0.0f);
                    pl[k] = l[k].data(), pr[k] = r[k].data();
                }
                a.render(pl, pr, n);
                out.insert(out.end(), l[0].begin(), l[0].begin() + n);
            }
            // Steps of 6000 frames, in blocks of 250.
            void steps(int from, int to) {
                for (int s = from; s < to; ++s) for (int b = 0; b < 24; ++b) {
                    if (b == 0) a.onStep(0, s, s, 6000.0);
                    block(250);
                }
            }
            void free(int frames) { for (int i = 0; i < frames; i += 250) block(250); }
        };
        float jump(const V& v, int from, int to) {
            float p = 0;
            for (int i = std::max(1, from); i < std::min(to, int(v.size())); ++i) p = std::max(p, std::fabs(v[i] - v[i - 1]));
            return p;
        }
        // The energy of the 5 ms from `at`, against the take's own, in dB.
        double kept(const V& take, int cut) {
            double worst = 0;
            for (bool song : {false, true}) {
                Rig g(take, song, 2, -cut, 0);
                g.steps(0, 8);
                double a = 1e-12, b = 1e-12;
                for (int i = 0; i < 240; ++i) a += std::pow(g.out[12000 + i], 2), b += std::pow(take[cut + i], 2);
                worst = std::min(worst, 10 * std::log10(a / b));
            }
            return worst;
        }
        // Silence, then a sound that rises over `rise` frames.
        V attack(int at, int rise, double hz, float noise = 0) {
            V v(R);
            uint32_t seed = 1;
            for (int i = 0; i < R; ++i) {
                seed = seed * 1664525u + 1013904223u;
                v[i] = noise * (float(seed >> 16) / 32768.0f - 1.0f);
                if (i >= at) v[i] += 0.5f * std::min(1.0f, float(i - at + 1) / float(rise)) * float(hz > 0 ? std::sin(6.283185307 * hz * (i - at) / R) : 1.0);
            }
            return v;
        }
        // As « Geler la piste » ends a sound that goes on `seconds` after the song (Freeze.withoutSilence).
        void frozen(V& d, int seconds) {
            std::fill(d.end() - 480, d.end(), 0.0f);
            const int mark[] = {3, 1, 4, 1, 5, 9, 2, 6, seconds};
            for (int i = 0; i < 9; ++i) d[d.size() - 9 + size_t(i)] = float(mark[i]) / 4194304.0f;
        }
        int main() {
            double w = 0;
            // A few frames after the new start, the file itself beginning there or the room's noise before it.
            for (int lead : {4, 12, 24, 40}) for (int rise : {1, 24, 48, 96}) for (double hz : {0.0, 60.0, 200.0}) for (int cut : {2, 20, 2400})
                w = std::min(w, kept(attack(cut + lead, rise, hz), cut));
            std::printf("attack_after_start %.2f\n", w);
            w = 0;
            for (int rise : {1, 24}) for (double hz : {0.0, 200.0}) for (int cut : {200, 2400}) w = std::min(w, kept(attack(cut, rise, hz), cut));
            std::printf("attack_on_start %.2f\n", w);
            w = 0;
            // A wave crossing zero at the new start.
            for (double hz : {60.0, 100.0, 440.0}) w = std::min(w, kept(attack(0, 1, hz), int(std::lround(R / hz * 4))));
            std::printf("wave_at_zero %.2f\n", w);
            // The same out of a room's noise, or of a silence shorter than a millisecond after another sound.
            w = 0;
            for (int lead : {0, 4, 12, 24, 40}) for (int rise : {1, 24, 48, 96}) for (int gap : {8, 20, 40}) {
                V d = attack(2400 + lead, rise, 0.0);
                for (int i = 0; i < 2400 - gap; ++i) d[i] = 0.2f;
                if (lead > 0) w = std::min(w, kept(d, 2400));
                w = std::min(w, kept(attack(2400 + lead, rise, 0.0, 0.003f), 2400));
            }
            std::printf("attack_from_little %.2f\n", w);
            // In full sound: no jump (S-37-2). Slope of the wave itself at most, and a flat sound rises.
            float worst = 0;
            for (bool song : {false, true}) for (double hz : {0.0, 60.0, 100.0, 440.0}) for (int cut = 2400; cut < 2900; cut += 37) {
                const V d = attack(0, 1, hz);
                Rig g(d, song, 2, -cut, 0);
                g.steps(0, 4);
                worst = std::max(worst, jump(g.out, 11990, 13000) - jump(d, 2, 5000));
            }
            std::printf("moved_jump %.4f\n", worst);
            // A take cut dead (N-n1-1): its end.
            worst = 0;
            for (bool song : {false, true}) for (int n : {20000, 20003, 24000}) for (int ch : {1, 2}) {
                Rig g(V(size_t(n * ch), 0.4f), song, 0, 0, 0, ch);
                g.steps(0, 6);
                worst = std::max(worst, jump(g.out, 100, 30000));
                if (g.a.playing(0)) worst = 9;
            }
            std::printf("cut_end_jump %.4f\n", worst);
            // Stopped, or started over, while the end comes down.
            worst = 0;
            for (int back = -200; back <= 400; back += 50) {
                Rig g(V(24000 - back, 0.4f), true, 0, 0, 0);
                g.steps(0, 4);
                g.a.stop();
                g.free(1000);
                worst = std::max(worst, jump(g.out, 100, 26000));
            }
            std::printf("cut_end_stop_jump %.4f\n", worst);
            // Controls: a loop whose passes join stays whole to the frame, a frame short of its loop too.
            for (int n : {24000, 23999, 23998}) {
                worst = 0;
                Rig g(V(n, 0.4f), false, 0, 0, 4);
                g.steps(0, 12);
                for (int i = 100; i < 70000; ++i) worst = std::max(worst, std::fabs(g.out[i] - 0.4f));
                std::printf("loop_seam_%d %.4f\n", n, worst);
            }
            // The song's end: song of 8 steps; what is left of the clip then rings on, or is cut.
            for (int left : {48000, 96000, 384000, 12000, 30000, 57600, 140000, 432000}) {
                V d(48000 + left, 0.3f);
                if (left > R && left % R == 0) frozen(d, left / R);
                Rig g(d, true, 0, 0, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.a.setOn(0, false);
                g.free(2000);
                g.a.stop(true);
                g.free(2000);
                std::printf("song_end_%d %d\n", left, int(g.a.playing(0)));
            }
            for (int by : {-14400, -240, 480, 14400}) {  // a frozen track moved
                V d(48000 + 2 * R, 0.3f);
                frozen(d, 2);
                Rig g(d, true, 0, by, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.free(2000);
                std::printf("song_end_moved_%d %d\n", by, int(g.a.playing(0)));
            }
            for (int cut : {4800, 12000, 16000}) {  // the start of a frozen track cut off (AudioClip.afterCutStart)
                V d(size_t(48000 + 3 * R - cut), 0.3f);
                frozen(d, 3);
                const int eighths = int(std::lround(cut / 12000.0));
                Rig g(d, true, eighths * 2, cut - eighths * 12000, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.free(2000);
                std::printf("song_end_cut_%d %d\n", cut, int(g.a.playing(0)));
            }
            for (int left : {96000, 144000, 384000, 0}) {  // frozen with a second after the song, made shorter since; 0: a recording
                V d(48000 + (left > 0 ? left : 96000), 0.3f);
                frozen(d, 1);
                if (left == 0) std::fill(d.end() - 480, d.end(), 0.0f);
                Rig g(d, true, 0, 0, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.free(2000);
                if (left > 0) std::printf("song_end_shorter_%d %d\n", left, int(g.a.playing(0)));
                else std::printf("song_end_quiet %d\n", int(g.a.playing(0)));
            }
            for (int seconds : {2, 8}) for (float gain : {0.37f, 3.1f}) {  // « Normaliser » on a frozen sound
                V d(48000 + size_t(seconds * R), 0.3f);
                frozen(d, seconds);
                for (float& x : d) x *= gain;
                Rig g(d, true, 0, 0, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.free(2000);
                std::printf("song_end_louder_%d_%d %d\n", seconds, int(gain * 100), int(g.a.playing(0)));
            }
            for (int seconds : {1, 2, 8}) {  // « Fondu à la fin », 2 s: how loud the song's end is
                V d(48000 + size_t(seconds * R), 0.3f);
                frozen(d, seconds);
                Rig g(d, true, 0, 0, 0);
                g.a.setParam(0, AudioTracks::FadeOut, 96000);
                g.steps(0, 8);
                std::printf("song_end_faded_%d %.3f\n", seconds, g.out[47990]);
            }
            {   // a recording that goes on for whole seconds by chance, still singing at its end
                Rig g(V(48000 + 96000, 0.3f), true, 0, 0, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.free(2000);
                std::printf("song_end_loud %d\n", int(g.a.playing(0)));
            }
            for (int left : {48000}) {  // a recording that starts later than the song
                Rig g(V(24000 + left, 0.3f), true, 4, 0, 0);
                g.steps(0, 8);
                g.a.stop(true);
                g.free(2000);
                std::printf("song_end_late %d\n", int(g.a.playing(0)));
            }
        }
        """.trimIndent()
    }
}
