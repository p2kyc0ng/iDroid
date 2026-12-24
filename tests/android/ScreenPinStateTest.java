// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

/** ScreenPinState: a pin the system ended is not put back until the activity was left. */
public final class ScreenPinStateTest {
    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    public static void main(String[] args) {
        // The user leaves a pinned screen: the system ends the pin and asks for the credential,
        // which pauses the activity. The pin was seen active once, after the request.
        ScreenPinState pin = new ScreenPinState();
        check(pin.putsBack(), "nothing ended");
        pin.requested();
        pin.observed(true, true);  // the look a moment after the request
        pin.observed(false, true);  // the pause under the credential
        check(!pin.putsBack(), "the user's exit is not put back");
        pin.returned();
        check(!pin.putsBack(), "nor back in the front");
        pin.observed(false, true);  // the focus that follows
        check(!pin.putsBack(), "nor with focus");
        pin.stopped();  // left for Home
        check(pin.putsBack(), "the next visit asks again");

        // Left before anything saw the pin: not known to have been the user's exit.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(false, true);
        check(pin.putsBack(), "an exit before the pin was seen is not remembered");

        // The credential screen stops the activity, and it comes back after the unlock.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(true, true);
        pin.observed(false, true);
        pin.stopped();
        check(!pin.putsBack(), "that stop is not leaving");
        pin.returned();
        pin.stopped();  // the user goes Home from the unpinned window
        check(pin.putsBack(), "a stop after the return is leaving");

        // The end is first seen at the stop, the pause having found the pin still there.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(false, true);  // a pause with the pin still on
        pin.observed(true, true);
        pin.observed(true, true);
        pin.observed(false, true);
        check(!pin.putsBack(), "seen ended late");
        pin.returned();
        pin.observed(false, true);
        check(!pin.putsBack(), "still not put back");

        // Settings asked for the release: back is pinned again, also when a pause or a focus
        // came between the request and its end.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(true, true);
        pin.releaseAsked();
        pin.observed(true, true);
        pin.observed(false, true);
        check(pin.putsBack(), "our release is put back");
        pin.requested();
        pin.observed(false, true);
        check(pin.putsBack(), "a new request forgets a release not seen ending");

        // The request was not granted (declined, or unavailable): nothing ended.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(false, true);
        pin.observed(false, true);
        pin.stopped();
        check(pin.putsBack(), "a request never granted is not an exit");

        // The screen went off and a system that locks the screen ended the pin.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(true, true);
        pin.observed(false, false);
        pin.stopped();
        check(pin.putsBack(), "ended with the screen off is put back");

        // A pin that was never asked for is not ours to miss.
        pin = new ScreenPinState();
        pin.observed(false, true);
        check(pin.putsBack(), "no request");
        pin.observed(true, true);
        pin.observed(false, true);
        pin.returned();
        check(!pin.putsBack(), "a pin seen active counts without our request");

        // An exit is forgotten by asking again.
        pin = new ScreenPinState();
        pin.requested();
        pin.observed(true, true);
        pin.observed(false, true);
        pin.requested();
        check(pin.putsBack(), "a new request clears the exit");
    }
}
