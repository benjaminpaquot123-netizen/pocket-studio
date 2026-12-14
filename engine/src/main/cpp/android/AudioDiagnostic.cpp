// AUDIO-FULL: why the phone gave (or refused) the MMAP / exclusive output. Read on demand by the
// « Moteur seul » report, never from the audio thread: it allocates, reads system properties and
// opens short-lived streams that are never started.
#include "AudioHost.h"

#include <dlfcn.h>
#include <sys/system_properties.h>

#include <android/api-level.h>

#include <cstdio>
#include <cstring>
#include <mutex>
#include <string>

namespace ps {

namespace {

void line(std::string& out, const char* key, const std::string& value) {
    out += key;
    out += '=';
    out += value;
    out += '\n';
}
void line(std::string& out, const char* key, int value) { line(out, key, std::to_string(value)); }

const char* formatText(oboe::AudioFormat f) {
    switch (f) {
        case oboe::AudioFormat::Float: return "float";
        case oboe::AudioFormat::I16: return "i16";
        case oboe::AudioFormat::I24: return "i24";
        case oboe::AudioFormat::I32: return "i32";
        default: return "other";
    }
}
const char* sharingText(oboe::SharingMode s) { return s == oboe::SharingMode::Exclusive ? "exclusive" : "shared"; }
const char* perfText(oboe::PerformanceMode p) {
    return p == oboe::PerformanceMode::LowLatency ? "lowlatency" : p == oboe::PerformanceMode::PowerSaving ? "powersaving" : "none";
}

void property(std::string& out, const char* name) {
    char value[PROP_VALUE_MAX] = {0};
    __system_property_get(name, value);
    line(out, (std::string("prop.") + name).c_str(), value);
}

// Android 16+: the phone's own MMAP rule per output type (1 never, 2 auto, 3 always). Not in
// the NDK headers this builds against, so looked up at run time; absent = nothing written.
void platformPolicies(std::string& out) {
    void* lib = dlopen("libaaudio.so", RTLD_NOW);
    if (lib == nullptr) return;
    using PlatformPolicy = int32_t (*)(int32_t deviceType, int32_t direction);
    using AppPolicy = int32_t (*)();
    const auto mmap = reinterpret_cast<PlatformPolicy>(dlsym(lib, "AAudio_getPlatformMMapPolicy"));
    const auto exclusive = reinterpret_cast<PlatformPolicy>(dlsym(lib, "AAudio_getPlatformMMapExclusivePolicy"));
    const auto app = reinterpret_cast<AppPolicy>(dlsym(lib, "AAudio_getMMapPolicy"));
    if (app != nullptr) line(out, "mmap.app_policy", app());
    // AudioDeviceInfo types: speaker, wired headset, wired headphones, A2DP, USB device, USB headset, BLE headset.
    constexpr int kTypes[] = {2, 3, 4, 8, 11, 22, 26};
    constexpr int kDirectionOutput = 0;
    for (int type : kTypes) {
        if (mmap != nullptr) line(out, ("policy." + std::to_string(type)).c_str(), mmap(type, kDirectionOutput));
        if (exclusive != nullptr) line(out, ("exclusive." + std::to_string(type)).c_str(), exclusive(type, kDirectionOutput));
    }
    dlclose(lib);
}

// Never started: only there so a probe is opened the way the real output is (callback mode).
class SilentCallback : public oboe::AudioStreamDataCallback {
public:
    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* stream, void* audioData, int32_t numFrames) override {
        std::memset(audioData, 0, static_cast<size_t>(numFrames) * static_cast<size_t>(stream->getBytesPerFrame()));
        return oboe::DataCallbackResult::Stop;
    }
};

struct Probe {
    const char* name;
    oboe::AudioFormat format;
    int rate;  // 0 = the phone's own
    oboe::Usage usage;
    oboe::SharingMode sharing;
    oboe::SampleRateConversionQuality src;
    bool forceMmap = false;  // v32: MMAP mandatory, no fallback to the ordinary path
};

// v32: while alive, AAudio must open an MMAP stream or fail (policy 3, always), so the system's own
// error comes back instead of a silent fallback. Process-wide, so held only around one open and
// restored at once. The setter is not in the NDK headers this builds against: looked up at run time.
class MandatoryMmap {
public:
    MandatoryMmap() {
        lib_ = dlopen("libaaudio.so", RTLD_NOW);
        if (lib_ == nullptr) return;
        set_ = reinterpret_cast<int32_t (*)(int32_t)>(dlsym(lib_, "AAudio_setMMapPolicy"));
        const auto get = reinterpret_cast<int32_t (*)()>(dlsym(lib_, "AAudio_getMMapPolicy"));
        if (set_ == nullptr) return;
        if (get != nullptr) before_ = get();
        active_ = set_(kAlways) == 0;
    }
    ~MandatoryMmap() {
        if (active_) set_(before_);
        if (lib_ != nullptr) dlclose(lib_);
    }
    MandatoryMmap(const MandatoryMmap&) = delete;
    MandatoryMmap& operator=(const MandatoryMmap&) = delete;
    bool active() const { return active_; }

private:
    static constexpr int32_t kAlways = 3;
    void* lib_ = nullptr;
    int32_t (*set_)(int32_t) = nullptr;
    int32_t before_ = 0;  // unspecified: the phone's own rule
    bool active_ = false;
};

constexpr Probe kProbes[] = {
    {"float-48000-media", oboe::AudioFormat::Float, 48000, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::Medium},
    {"float-48000-sans-conversion", oboe::AudioFormat::Float, 48000, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"float-auto-media", oboe::AudioFormat::Float, 0, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"float-auto-jeu", oboe::AudioFormat::Float, 0, oboe::Usage::Game, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"float-auto-partage", oboe::AudioFormat::Float, 0, oboe::Usage::Media, oboe::SharingMode::Shared, oboe::SampleRateConversionQuality::None},
    {"i16-48000-media", oboe::AudioFormat::I16, 48000, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"i16-auto-media", oboe::AudioFormat::I16, 0, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"i32-auto-media", oboe::AudioFormat::I32, 0, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"i24-auto-media", oboe::AudioFormat::I24, 0, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"i24-48000-media", oboe::AudioFormat::I24, 48000, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None},
    {"mmap-obligatoire-float-48000", oboe::AudioFormat::Float, 48000, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None, true},
    {"mmap-obligatoire-i24-auto", oboe::AudioFormat::I24, 0, oboe::Usage::Media, oboe::SharingMode::Exclusive, oboe::SampleRateConversionQuality::None, true},
    {"mmap-obligatoire-partage", oboe::AudioFormat::Float, 0, oboe::Usage::Media, oboe::SharingMode::Shared, oboe::SampleRateConversionQuality::None, true},
};

void readOpened(char* text, size_t size, oboe::AudioStream* stream) {
    std::snprintf(text, size, "%d,%s,%s,%d,%d,%s,%s,", oboe::OboeExtensions::isMMapUsed(stream) ? 1 : 0,
                  sharingText(stream->getSharingMode()), perfText(stream->getPerformanceMode()),
                  stream->getFramesPerBurst(), stream->getSampleRate(), formatText(stream->getFormat()),
                  formatText(stream->getHardwareFormat()));
}

// One line per trial: mmap,sharing,perf,burst,rate,format,hw_format,code,text, then what was asked:
// sharing,format,rate,mmap. `code` and `text` are the system's own result of the open (0, OK).
// A mandatory-MMAP trial holds `hostLock` from the policy change to its restore: the policy is
// process wide, and the app's own output or mic must not reopen under it (no legacy fallback).
void probe(std::string& out, const Probe& p, std::mutex& hostLock) {
    static SilentCallback silent;
    oboe::AudioStreamBuilder builder;
    builder.setDirection(oboe::Direction::Output)
        ->setPerformanceMode(oboe::PerformanceMode::LowLatency)
        ->setSharingMode(p.sharing)
        ->setFormat(p.format)
        ->setChannelCount(2)
        ->setSampleRateConversionQuality(p.src)
        ->setUsage(p.usage)
        ->setContentType(oboe::ContentType::Music)
        ->setDataCallback(&silent);
    if (p.rate > 0) builder.setSampleRate(p.rate);
    if (p.forceMmap) builder.setAudioApi(oboe::AudioApi::AAudio);
    const std::string key = std::string("probe.") + p.name;
    const std::string asked = std::string(",") + sharingText(p.sharing) + "," + formatText(p.format) + "," +
                              (p.rate > 0 ? std::to_string(p.rate) : std::string("auto")) + "," +
                              (p.forceMmap ? "obligatoire" : "auto");
    std::shared_ptr<oboe::AudioStream> stream;
    oboe::Result result;
    char text[128] = "";
    if (p.forceMmap) {
        std::lock_guard<std::mutex> guard(hostLock);
        MandatoryMmap mandatory;
        if (!mandatory.active()) {
            line(out, key.c_str(), "0,failed,none,0,0,none,none,0,MMAP obligatoire indisponible" + asked);
            return;
        }
        result = builder.openStream(stream);
        if (stream) {
            readOpened(text, sizeof(text), stream.get());
            stream->close();
        }
    } else {
        result = builder.openStream(stream);
    }
    const std::string code = std::to_string(static_cast<int>(result)) + "," + oboe::convertToText(result);
    if (result != oboe::Result::OK || !stream) {
        line(out, key.c_str(), "0,failed,none,0,0,none,none," + code + asked);
        return;
    }
    if (!p.forceMmap) {
        readOpened(text, sizeof(text), stream.get());
        stream->close();
    }
    line(out, key.c_str(), text + code + asked);
}

}  // namespace

std::string AudioHost::outputDiagnostic(bool withProbes) {
    std::string out;
    line(out, "sdk", android_get_device_api_level());
    line(out, "ask.api", "aaudio");
    line(out, "ask.sharing", "exclusive");
    line(out, "ask.perf", "lowlatency");
    line(out, "ask.rate", 48000);
    line(out, "ask.format", "float");
    line(out, "ask.channels", 2);
    line(out, "ask.usage", "media");
    bool holdsExclusive = false;
    {
        // The output's own facts under the lock; the probes after it (they touch no member and
        // would hold the lock for about a second).
        std::lock_guard<std::mutex> guard(lock_);
        if (output_) {
            line(out, "got.api", output_->getAudioApi() == oboe::AudioApi::AAudio ? "aaudio" : "opensles");
            line(out, "got.sharing", sharingText(output_->getSharingMode()));
            line(out, "got.perf", perfText(output_->getPerformanceMode()));
            line(out, "got.rate", output_->getSampleRate());
            line(out, "got.format", formatText(output_->getFormat()));
            line(out, "got.channels", output_->getChannelCount());
            line(out, "got.burst", output_->getFramesPerBurst());
            line(out, "got.buffer", output_->getBufferSizeInFrames());
            line(out, "got.capacity", output_->getBufferCapacityInFrames());
            line(out, "got.hw_rate", output_->getHardwareSampleRate());
            line(out, "got.hw_format", formatText(output_->getHardwareFormat()));
            line(out, "got.hw_channels", output_->getHardwareChannelCount());
            line(out, "got.device", output_->getDeviceId());
            line(out, "got.session", static_cast<int>(output_->getSessionId()));
            const bool mmap = oboe::OboeExtensions::isMMapUsed(output_.get());
            line(out, "got.mmap", mmap ? 1 : 0);
            holdsExclusive = mmap && output_->getSharingMode() == oboe::SharingMode::Exclusive;
            auto latency = output_->calculateLatencyMillis();
            line(out, "got.latency_ms", latency ? static_cast<int>(latency.value() + 0.5) : -1);
        } else {
            line(out, "got.api", "none");
        }
        line(out, "fallback", outputFallbackText());
    }
    line(out, "mmap.supported", oboe::OboeExtensions::isMMapSupported() ? 1 : 0);
    line(out, "mmap.enabled", oboe::OboeExtensions::isMMapEnabled() ? 1 : 0);
    platformPolicies(out);
    for (const char* name : {"aaudio.mmap_policy", "aaudio.mmap_exclusive_policy", "aaudio.hw_burst_min_usec",
                             "ro.audio.spatializer_enabled", "ro.board.platform", "ro.soc.model", "ro.product.model"}) {
        property(out, name);
    }
    // Nothing is refused when the output already holds MMAP exclusive, and a second exclusive
    // request on that endpoint could take it away from the running output: no probe then.
    if (withProbes && !holdsExclusive) {
        for (const auto& p : kProbes) probe(out, p, lock_);
    } else {
        line(out, "probes", "skipped");
    }
    return out;
}

}  // namespace ps
