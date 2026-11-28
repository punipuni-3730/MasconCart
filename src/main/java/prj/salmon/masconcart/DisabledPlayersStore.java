package prj.salmon.masconcart;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Reads and writes the {@code disabledPlayers} list in config.yml.
 *
 * <p>Writes re-read the file that is currently on disk and replace only the
 * {@code disabledPlayers} key, so edits an operator made to other keys while
 * the server is running are never overwritten by a stale in-memory copy.
 */
final class DisabledPlayersStore {

    private DisabledPlayersStore() {
    }

    static List<UUID> load(File configFile) {
        List<UUID> result = new ArrayList<>();
        if (!configFile.isFile()) {
            return result;
        }
        for (String uuidStr : YamlConfiguration.loadConfiguration(configFile).getStringList("disabledPlayers")) {
            try {
                result.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return result;
    }

    static void save(File configFile, Collection<UUID> disabled) throws IOException {
        YamlConfiguration disk = YamlConfiguration.loadConfiguration(configFile);
        List<String> list = new ArrayList<>();
        for (UUID uuid : disabled) {
            list.add(uuid.toString());
        }
        disk.set("disabledPlayers", list);
        disk.save(configFile);
    }
}
