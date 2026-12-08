package com.github.flurben.voicechat.voice.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.github.flurben.voicechat.voice.common.ReplayWindow;
import com.github.flurben.voicechat.voice.common.VoiceCrypto;
import com.github.flurben.voicechat.voice.common.VoiceMessage;
import com.github.flurben.voicechat.voice.server.ClientConnection;

class NetworkSafetyTest {

    @Test
    void replayedPacketsAreRejected() throws Exception {
        byte[] key = VoiceCrypto.generateKey();
        UUID player = UUID.randomUUID();
        byte[] auth = VoiceMessage.encodeFromClient(player, key, new VoiceMessage.Authenticate());
        ReplayWindow w = new ReplayWindow();
        assertTrue(w.accept(VoiceMessage.decodeFromClient(key, auth, auth.length).counter));
        assertFalse(w.accept(VoiceMessage.decodeFromClient(key, auth, auth.length).counter), "same packet twice");
    }

    @Test
    void replayWindowAllowsReorderButNotRepeats() {
        ReplayWindow w = new ReplayWindow();
        assertFalse(w.accept(0));
        assertTrue(w.accept(10));
        assertTrue(w.accept(8));
        assertTrue(w.accept(9));
        assertFalse(w.accept(9));
        assertTrue(w.accept(100));
        assertTrue(w.accept(40));
        assertFalse(w.accept(36), "older than the 64 packet window");
        assertTrue(w.accept(100 + 64));
        assertFalse(w.accept(100));
    }

    @Test
    void floodIsCappedPerSecond() {
        ClientConnection c = new ClientConnection(UUID.randomUUID(), new byte[16]);
        int allowed = 0;
        for (int i = 0; i < 1000; i++) {
            if (c.allowPacket(5_000L)) {
                allowed++;
            }
        }
        assertEquals(ClientConnection.MAX_PACKETS_PER_SECOND, allowed);
        assertTrue(c.allowPacket(6_000L), "a new second starts fresh");
    }

    @Test
    void parsesVoiceHosts() throws Exception {
        assertEquals(new InetSocketAddress("127.0.0.1", 24454), ClientVoiceChat.parseHost("127.0.0.1", 24454));
        assertEquals(new InetSocketAddress("127.0.0.1", 1234), ClientVoiceChat.parseHost("127.0.0.1:1234", 24454));
        assertEquals(new InetSocketAddress("::1", 1234), ClientVoiceChat.parseHost("[::1]:1234", 24454));
        assertEquals(new InetSocketAddress("::1", 24454), ClientVoiceChat.parseHost("[::1]", 24454));
        assertEquals(new InetSocketAddress("::1", 24454), ClientVoiceChat.parseHost("::1", 24454));
        assertThrows(NumberFormatException.class, () -> ClientVoiceChat.parseHost("127.0.0.1:abc", 24454));
    }
}
