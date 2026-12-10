package dev.theguy.chadfastgap;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Small, version-independent settings store. All settings are client-local. */
public final class ChadFastGapConfig {
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("chadfastgap.properties");

    private boolean enabled;
    private int delayTicks = 10;
    private boolean holdGap;
    private boolean safeGap;

    public void load() {
        if (!Files.isRegularFile(file)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "false"));
            holdGap = Boolean.parseBoolean(properties.getProperty("holdGap", "false"));
            safeGap = Boolean.parseBoolean(properties.getProperty("safeGap", "false"));
            delayTicks = GapTickCounter.clampDelay(parseInt(properties.getProperty("delayTicks"), 10));
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("[ChadFastGap] Could not read config " + file + ": " + exception);
            enabled = false;
            delayTicks = 10;
            holdGap = false;
            safeGap = false;
        }
    }

    public void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("delayTicks", Integer.toString(delayTicks));
        properties.setProperty("holdGap", Boolean.toString(holdGap));
        properties.setProperty("safeGap", Boolean.toString(safeGap));

        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                properties.store(writer, "ChadFastGap standalone settings");
            }
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[ChadFastGap] Could not save config " + file + ": " + exception);
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupException) {
                System.err.println("[ChadFastGap] Could not remove temporary config: " + cleanupException);
            }
        }
    }

    private static int parseInt(String value, int fallback) {
        if (value == null) return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getDelayTicks() {
        return delayTicks;
    }

    public void setDelayTicks(int delayTicks) {
        this.delayTicks = GapTickCounter.clampDelay(delayTicks);
    }

    public boolean isHoldGap() {
        return holdGap;
    }

    public void setHoldGap(boolean holdGap) {
        this.holdGap = holdGap;
    }

    public boolean isSafeGap() {
        return safeGap;
    }

    public void setSafeGap(boolean safeGap) {
        this.safeGap = safeGap;
    }
}
