#pragma once

#include <algorithm>
#include <cmath>
#include <cstddef>
#include <cstdint>

namespace nestvane {

struct DisplaySize {
    uint32_t width;
    uint32_t height;
};

inline constexpr uint32_t defaultGuestWidth = 640;
inline constexpr uint32_t defaultGuestHeight = 960;
inline constexpr std::size_t displayPixelBudget = std::size_t(defaultGuestWidth) * defaultGuestHeight;
inline constexpr uint32_t maxGuestDisplaySide = 4096;  // renderer and display readback limit

// The default uses a phone-sized pixel budget; on an iPad it grows with the view.
// Performance mode renders at 80% per axis (about 36% fewer pixels). Native resolution takes priority.
inline DisplaySize guestDisplaySize(double width, double height, bool tablet, double nativeScale = 0, bool performance = false) {
    if (width <= 0 || height <= 0) return {defaultGuestWidth, defaultGuestHeight};
    const auto evenPixels = [](double length) {
        return uint32_t(2 * std::clamp(std::lround(length / 2), 1L, long(maxGuestDisplaySide / 2)));
    };
    if (nativeScale > 0) {
        const double scale = std::min(nativeScale, maxGuestDisplaySide / std::max(width, height));
        return {evenPixels(width * scale), evenPixels(height * scale)};
    }
    const double aspect = std::clamp(width / height, 0.25, 4.0);
    const double budget = (tablet ? std::clamp(width * height * 2.0, double(displayPixelBudget), 2400000.0)
                                  : double(displayPixelBudget)) * (performance ? 0.64 : 1.0);
    return {evenPixels(std::sqrt(budget * aspect)), evenPixels(std::sqrt(budget / aspect))};
}

// Scale Android's density with the resolution to keep text and controls about the same size.
inline int guestDisplayDensity(DisplaySize previous, DisplaySize current, int previousDensity) {
    const double ratio = double(std::min(current.width, current.height)) / std::min(previous.width, previous.height);
    return int(std::clamp(std::lround(previousDensity * ratio), 120L, 640L));
}

} // namespace nestvane
