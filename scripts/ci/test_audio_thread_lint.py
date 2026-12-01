#!/usr/bin/env python3
"""Fast test of scripts/ci/audio-thread-lint.py (tour 11, G14) on toy engine trees. Seconds.
    python3 -I scripts/ci/test_audio_thread_lint.py
G14: « Quick checks » fails when the engine's render path takes a lock, writes a log or calls JNI; the real tree passes."""
import os
import subprocess
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
LINT = os.path.join(ROOT, "scripts", "ci", "audio-thread-lint.py")

CLEAN_HOST = """
#include <mutex>
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, "x", __VA_ARGS__)
bool AudioHost::start() {
    std::lock_guard<std::mutex> guard(lock_);  // control thread: allowed
    LOGW("start");
    return true;
}
oboe::DataCallbackResult AudioHost::onAudioReady(oboe::AudioStream* stream, void* audioData, int32_t numFrames) {
    // a comment naming std::mutex and LOGW( is not code
    const char* text = "printf( lock_guard";
    engine_.process(nullptr, 0, 1, static_cast<float*>(audioData), numFrames, 2);
    return oboe::DataCallbackResult::Continue;
}
"""

CLEAN_CORE = """
#include <atomic>
float Synth::random(uint32_t& state) { state ^= state << 13; return 0.0f; }
void Synth::render(float* l, float* r, int n) {
    for (int i = 0; i < n; ++i) l[i] = random(state_);
    char buf[8]; snprintf(buf, sizeof(buf), "%d", n);
}
"""


class LintTest(unittest.TestCase):
    def tree(self, core=CLEAN_CORE, host=CLEAN_HOST, header=""):
        root = tempfile.mkdtemp()
        self.addCleanup(subprocess.run, ["rm", "-rf", root])
        cpp = os.path.join(root, "engine", "src", "main", "cpp")
        os.makedirs(os.path.join(cpp, "core"))
        os.makedirs(os.path.join(cpp, "android"))
        with open(os.path.join(cpp, "core", "Synth.cpp"), "w") as f:
            f.write(core)
        with open(os.path.join(cpp, "android", "AudioHost.cpp"), "w") as f:
            f.write(host)
        with open(os.path.join(cpp, "android", "AudioHost.h"), "w") as f:
            f.write(header)
        return root

    def run_lint(self, root):
        proc = subprocess.run([sys.executable, "-I", LINT, "--root", root], capture_output=True, text=True)
        return proc.returncode, proc.stdout + proc.stderr

    def assert_refused(self, root, needle):
        rc, out = self.run_lint(root)
        self.assertEqual(rc, 1, out)
        self.assertIn(needle, out)

    def test_clean_toy_tree_passes(self):
        rc, out = self.run_lint(self.tree())
        self.assertEqual(rc, 0, out)
        self.assertIn("OK", out)

    def test_lock_in_core_is_refused(self):
        core = CLEAN_CORE.replace("snprintf", "std::lock_guard<std::mutex> g(m_); snprintf")
        self.assert_refused(self.tree(core=core), "Synth.cpp:6")

    def test_log_in_core_is_refused(self):
        self.assert_refused(self.tree(core=CLEAN_CORE + "void f() { __android_log_print(4, \"t\", \"x\"); }\n"), "log")
        self.assert_refused(self.tree(core=CLEAN_CORE + "void f() { fprintf(stderr, \"x\"); }\n"), "log")

    def test_jni_in_core_is_refused(self):
        self.assert_refused(self.tree(core="#include <jni.h>\n" + CLEAN_CORE), "JNI")
        self.assert_refused(self.tree(core=CLEAN_CORE + "void f(JNIEnv* env, jobject o) { env->CallVoidMethod(o, id); }\n"), "JNI")

    def test_libc_rand_in_core_is_refused(self):
        # Bionic's rand() takes a mutex (engine/src/main/cpp/core/ps_rand.c); Synth::random(state) is ours.
        self.assert_refused(self.tree(core=CLEAN_CORE + "int f() { return rand() % 4; }\n"), "rand")

    def test_lock_in_the_output_callback_is_refused(self):
        host = CLEAN_HOST.replace("engine_.process", "std::lock_guard<std::mutex> g(lock_);\n    engine_.process")
        self.assert_refused(self.tree(host=host), "onAudioReady")

    def test_log_in_an_inline_callback_is_refused(self):
        header = ("class InputCallback : public oboe::AudioStreamDataCallback {\n"
                  "    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* s, void* d, int32_t n) override {\n"
                  "        LOGI(\"frames %d\", n);\n"
                  "        return oboe::DataCallbackResult::Continue;\n"
                  "    }\n};\n")
        self.assert_refused(self.tree(header=header), "AudioHost.h:3")

    def test_missing_callback_cannot_be_checked(self):
        rc, out = self.run_lint(self.tree(host="bool AudioHost::start() { return true; }\n"))
        self.assertEqual(rc, 2, out)

    def test_the_real_tree_passes(self):
        rc, out = self.run_lint(ROOT)
        self.assertEqual(rc, 0, out)


if __name__ == "__main__":
    unittest.main()
