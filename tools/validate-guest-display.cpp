#include "GuestDisplaySize.hpp"
#include <cassert>

int main() {
    using namespace nestvane;
    const auto fallback = guestDisplaySize(0, 0, false, 3);
    assert(fallback.width == 640 && fallback.height == 960);
    const auto phone = guestDisplaySize(400, 750, false);
    assert(phone.width == 572 && phone.height == 1074);
    const auto nativePhone = guestDisplaySize(400, 750, false, 3);
    assert(nativePhone.width == 1200 && nativePhone.height == 2250);
    assert(guestDisplayDensity(phone, nativePhone, 160) == 336);
    const auto nativeLandscape = guestDisplaySize(750, 400, false, 3);
    assert(nativeLandscape.width == nativePhone.height && nativeLandscape.height == nativePhone.width);
    const auto tablet = guestDisplaySize(820, 1100, true);
    assert(tablet.width == 1160 && tablet.height == 1556);
    const auto nativeTablet = guestDisplaySize(820, 1100, true, 2);
    assert(nativeTablet.width == 1640 && nativeTablet.height == 2200);
    assert(guestDisplayDensity(tablet, nativeTablet, 232) == 328);
    const auto capped = guestDisplaySize(1500, 3000, true, 2);
    assert(capped.width == 2048 && capped.height == 4096);
    assert(guestDisplayDensity({640, 960}, {4000, 4096}, 160) == 640);
}
