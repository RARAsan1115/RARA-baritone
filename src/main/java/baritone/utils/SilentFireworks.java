/*
 * This file is part of Baritone.
 *
 * Baritone is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Baritone is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Baritone.  If not, see <https://www.gnu.org/licenses/>.
 */

package baritone.utils;

import java.util.ArrayDeque;

/**
 * Keeps track of the rockets elytra flight has lit so that the launch sound packets the server sends back for
 * them can be dropped before they are played ({@code elytraSilentFireworks}). Each lit rocket leaves one entry
 * which the next matching launch sound consumes, so rockets the player lights by hand still make their sound.
 * Entries that are never matched (a rocket the server refused, a sound another mod already swallowed) expire
 * after a few seconds so they cannot mute a later manual launch for ever.
 */
public final class SilentFireworks {

    /**
     * How long after a rocket is lit its launch sound may still arrive, covering server round trip and lag.
     */
    private static final long LAUNCH_SOUND_WINDOW_NANOS = 5_000_000_000L;

    private static final ArrayDeque<Long> PENDING_LAUNCHES = new ArrayDeque<>();

    private SilentFireworks() {
    }

    /**
     * Records that Baritone's elytra flight lit a rocket.
     */
    public static synchronized void markLaunch() {
        final long now = System.nanoTime();
        prune(now);
        PENDING_LAUNCHES.addLast(now);
    }

    /**
     * @return {@code true} if a launch sound arriving now belongs to a rocket lit by elytra flight and should
     *         be silenced
     */
    public static synchronized boolean silenceNextLaunch() {
        final long now = System.nanoTime();
        prune(now);
        if (PENDING_LAUNCHES.isEmpty()) {
            return false;
        }
        PENDING_LAUNCHES.removeFirst();
        return true;
    }

    private static void prune(long now) {
        while (!PENDING_LAUNCHES.isEmpty() && now - PENDING_LAUNCHES.peekFirst() > LAUNCH_SOUND_WINDOW_NANOS) {
            PENDING_LAUNCHES.removeFirst();
        }
    }
}
