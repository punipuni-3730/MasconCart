package prj.salmon.masconcart;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisabledPlayersStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void savePreservesOtherKeysEditedOnDisk() throws Exception {
        UUID kept = UUID.randomUUID();
        UUID added = UUID.randomUUID();
        File configFile = tempDir.resolve("config.yml").toFile();
        Files.writeString(configFile.toPath(), String.join("\n",
                "disabledPlayers:",
                "  - '" + kept + "'",
                "takeover:",
                "  requireTag: true",
                "  tag: mascon",
                ""));

        DisabledPlayersStore.save(configFile, Set.of(kept, added));

        YamlConfiguration reloaded = YamlConfiguration.loadConfiguration(configFile);
        assertTrue(reloaded.getBoolean("takeover.requireTag"),
                "an on-disk edit to another key must survive saving the disabled list");
        assertEquals("mascon", reloaded.getString("takeover.tag"));
        assertEquals(Set.of(kept, added), Set.copyOf(DisabledPlayersStore.load(configFile)));
    }

    @Test
    void loadSkipsMalformedEntriesAndMissingFile() throws Exception {
        File missing = tempDir.resolve("missing.yml").toFile();
        assertEquals(List.of(), DisabledPlayersStore.load(missing));

        UUID valid = UUID.randomUUID();
        File configFile = tempDir.resolve("config.yml").toFile();
        Files.writeString(configFile.toPath(), String.join("\n",
                "disabledPlayers:",
                "  - 'not-a-uuid'",
                "  - '" + valid + "'",
                ""));
        assertEquals(List.of(valid), DisabledPlayersStore.load(configFile));
    }
}
