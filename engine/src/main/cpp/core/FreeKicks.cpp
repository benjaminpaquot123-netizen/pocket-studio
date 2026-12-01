#include "FreeKicks.h"

#include <array>
#include <cstddef>
#include <cstdint>
#include <cstring>
#include <vector>

namespace ps::freekicks {

// engine/third_party/freekicks.cmake's generated source.
struct Wav {
    const unsigned char* bytes;
    std::size_t size;
};
extern const Wav kWavs[];
extern const int kWavCount;

namespace {

uint32_t le32(const unsigned char* p) {
    return static_cast<uint32_t>(p[0]) | static_cast<uint32_t>(p[1]) << 8 | static_cast<uint32_t>(p[2]) << 16 |
           static_cast<uint32_t>(p[3]) << 24;
}
uint16_t le16(const unsigned char* p) { return static_cast<uint16_t>(p[0] | p[1] << 8); }

// A RIFF WAV of 16- or 24-bit PCM, mono, as float; empty if it is anything else.
std::vector<float> decode(const unsigned char* b, std::size_t size) {
    std::vector<float> out;
    if (size < 12 || std::memcmp(b, "RIFF", 4) != 0 || std::memcmp(b + 8, "WAVE", 4) != 0) return out;
    int bits = 0, channels = 0, format = 0;
    for (std::size_t at = 12; at + 8 <= size;) {
        const uint32_t length = le32(b + at + 4);
        const unsigned char* body = b + at + 8;
        if (length > size - at - 8) break;
        if (std::memcmp(b + at, "fmt ", 4) == 0 && length >= 16) {
            format = le16(body);
            channels = le16(body + 2);
            bits = le16(body + 14);
        } else if (std::memcmp(b + at, "data", 4) == 0) {
            if (format != 1 || channels != 1 || (bits != 16 && bits != 24)) return out;
            const std::size_t step = static_cast<std::size_t>(bits / 8);
            out.reserve(length / step);
            for (std::size_t i = 0; i + step <= length; i += step) {
                const unsigned char* s = body + i;
                if (bits == 24) {
                    const int32_t v = static_cast<int32_t>(static_cast<uint32_t>(s[0]) << 8 | static_cast<uint32_t>(s[1]) << 16 |
                                                           static_cast<uint32_t>(s[2]) << 24) >> 8;
                    out.push_back(static_cast<float>(v) / 8388608.0f);
                } else {
                    out.push_back(static_cast<float>(static_cast<int16_t>(le16(s))) / 32768.0f);
                }
            }
            return out;
        }
        at += 8 + length + (length & 1u);
    }
    return out;
}

struct Decoded {
    std::array<std::vector<float>, kCount> kicks;
    Decoded() {
        for (int i = 0; i < kCount && i < kWavCount; ++i) kicks[static_cast<std::size_t>(i)] = decode(kWavs[i].bytes, kWavs[i].size);
    }
};

}  // namespace

Table get(int id) {
    static const Decoded decoded;  // thread-safe one-time init
    if (id < 0 || id >= kCount) return {};
    const auto& k = decoded.kicks[static_cast<std::size_t>(id)];
    return {k.data(), static_cast<int>(k.size())};
}

}  // namespace ps::freekicks
