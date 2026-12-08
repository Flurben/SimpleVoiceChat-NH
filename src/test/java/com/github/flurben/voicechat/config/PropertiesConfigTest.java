package com.github.flurben.voicechat.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.File;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PropertiesConfigTest {

    @Test
    void saveReplacesTheFileAndLeavesNoTempFile(@TempDir Path dir) {
        File file = dir.resolve("voicechat-client.properties").toFile();
        PropertiesConfig a = new PropertiesConfig(file, "test");
        a.stringEntry("speaker", "", "Speaker").set("Speakers (Realtek)").save();

        PropertiesConfig b = new PropertiesConfig(file, "test");
        assertEquals("Speakers (Realtek)", b.stringEntry("speaker", "", "Speaker").get());
        assertFalse(new File(file.getPath() + ".tmp").exists());
    }
}
