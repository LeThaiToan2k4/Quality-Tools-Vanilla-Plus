package vn.thaistoanf.qualitytools.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import vn.thaistoanf.qualitytools.QualityToolsMod;

public final class ClientUiPreferences {
    private static final String FILE_NAME = "quality_tools_vanilla_plus_ui.properties";
    private static final String KEY_DARK_MODE = "dark_mode";

    private static boolean loaded;
    private static boolean darkMode;

    private ClientUiPreferences() {
    }

    public static boolean isDarkMode() {
        if (!loaded) {
            load();
        }
        return darkMode;
    }

    public static void setDarkMode(boolean enabled) {
        darkMode = enabled;
        loaded = true;
        save();
    }

    private static Path resolveConfigPath() {
        return Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config")
                .resolve(FILE_NAME);
    }

    private static void load() {
        loaded = true;
        darkMode = false;
        try {
            Path path = resolveConfigPath();
            if (!Files.isRegularFile(path)) {
                return;
            }
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            }
            darkMode = Boolean.parseBoolean(props.getProperty(KEY_DARK_MODE, "false"));
        } catch (IOException | IllegalArgumentException e) {
            darkMode = false;
            QualityToolsMod.LOGGER.warn("Failed to load client UI preferences", e);
        }
    }

    private static void save() {
        try {
            Path path = resolveConfigPath();
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Properties props = new Properties();
            props.setProperty(KEY_DARK_MODE, Boolean.toString(darkMode));
            try (OutputStream out = Files.newOutputStream(path)) {
                props.store(out, "Quality Tools Vanilla+ client UI preferences");
            }
        } catch (IOException e) {
            QualityToolsMod.LOGGER.warn("Failed to save client UI preferences", e);
        }
    }
}
