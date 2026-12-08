package com.github.flurben.voicechat.voice.server;

import java.net.SocketAddress;
import java.util.UUID;

import com.github.flurben.voicechat.voice.common.ReplayWindow;

/** The voice connection of one player. Either a UDP address or the tunnel through the Minecraft connection. */
public class ClientConnection {

    /** Mic audio is 50 packets per second, the rest is a few keep-alives and logins. */
    public static final int MAX_PACKETS_PER_SECOND = 100;

    public final UUID player;
    public final byte[] key;
    public final ReplayWindow replay = new ReplayWindow();
    public volatile SocketAddress address;
    public volatile boolean tunnel;
    public volatile boolean authenticated;
    public volatile long lastKeepAlive;
    private long rateSecond;
    private int rateCount;

    public ClientConnection(UUID player, byte[] key) {
        this.player = player;
        this.key = key;
        this.lastKeepAlive = System.currentTimeMillis();
    }

    /** Counts a received packet, false if this player sent too many this second. Checked before decrypting. */
    public synchronized boolean allowPacket(long now) {
        long second = now / 1000L;
        if (second != rateSecond) {
            rateSecond = second;
            rateCount = 0;
        }
        return ++rateCount <= MAX_PACKETS_PER_SECOND;
    }
}
