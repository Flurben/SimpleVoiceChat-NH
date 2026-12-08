package com.github.flurben.voicechat.voice.common;

/**
 * Rejects packets whose counter was already seen. Keeps the last 64 counters so UDP packets that arrive slightly out of
 * order still pass. Same idea as the DTLS/IPsec anti-replay window.
 */
public final class ReplayWindow {

    private long highest;
    private long seen; // bit i: counter (highest - i) was seen

    public synchronized boolean accept(long counter) {
        if (counter > highest) {
            long shift = counter - highest;
            seen = shift >= 64 ? 1L : (seen << shift) | 1L;
            highest = counter;
            return true;
        }
        long age = highest - counter;
        if (counter <= 0 || age >= 64 || (seen & (1L << age)) != 0) {
            return false;
        }
        seen |= 1L << age;
        return true;
    }
}
