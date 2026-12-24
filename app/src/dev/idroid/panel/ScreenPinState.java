// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

/**
 * Remembers who ended Android's screen pinning, so that a pin the system took away is not put
 * back as soon as the window is focused again. Android asks for the device credential to leave
 * a pinned screen and then returns to the pinned app's window, where another
 * {@code startLockTask()} used to close the way out.
 *
 * <p>A pin that ended after we asked for its release (to open Settings) is put back on return.
 * A pin that was seen active and then ended otherwise, with the screen still on, is the user's
 * exit: it is not put back during this visit, only after the activity was left, that is stopped
 * once it had come back to the front. A pin that ended with the screen off is not the user's
 * exit: a system that ends pinning when it locks the screen gets it back on return.
 *
 * <p>Free of the Android framework, so a host JVM test covers every transition.
 */
final class ScreenPinState {
    /** Asked for, or seen active: a pin may end before anything saw it active. */
    private boolean requested;
    private boolean active;
    private boolean releaseAsked;
    private boolean exited;
    private boolean returnedSince;

    /** Before startLockTask(). */
    void requested() {
        requested = true;
        active = false;
        releaseAsked = false;
        exited = false;
    }

    /** Before our own stopLockTask(). */
    void releaseAsked() {
        releaseAsked = true;
    }

    /** What Android answers now: pinned, and whether the screen is on. */
    void observed(boolean pinned, boolean screenOn) {
        if (pinned) {
            requested = true;
            active = true;
            return;
        }
        if (!requested) return;
        requested = false;
        if (releaseAsked) {
            releaseAsked = false;
        } else if (active && screenOn) {
            exited = true;
            returnedSince = false;
        }
    }

    /** The activity came back to the front. */
    void returned() {
        if (exited) returnedSince = true;
    }

    /** The activity was stopped. */
    void stopped() {
        if (exited && returnedSince) exited = false;
    }

    /** Whether an unpinned window may ask for the pin again. */
    boolean putsBack() {
        return !exited;
    }
}
