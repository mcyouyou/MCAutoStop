package teams.mcyouyou.autostop.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import teams.mcyouyou.autostop.AutoStop;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Manages the TOML configuration for MCAutoStop.
 */
public class ModConfig {
    private static final Path CONFIG_PATH = Paths.get("config", "autostop.toml");

    private long idleDelaySeconds = 300;
    private long checkIntervalMs = 1000;
    private boolean broadcastEnabled = true;
    private int broadcastIntervalSeconds = 60;
    private int finalWarningSeconds = 10;
    private long opMaxDelaySeconds = 21600;    // 6 hours
    private long nonOpMaxDelaySeconds = 3600;  // 1 hour

    private ModConfig() {
    }

    /**
     * Loads configuration from disk, creating defaults if the file does not exist.
     */
    public static ModConfig load() {
        ModConfig config = new ModConfig();

        try {
            CommentedFileConfig fileConfig = CommentedFileConfig.builder(CONFIG_PATH, TomlFormat.instance())
                    .sync()
                    .autoreload()
                    .writingMode(WritingMode.REPLACE)
                    .build();

            fileConfig.load();

            // If file is empty (newly created), populate with defaults
            if (!fileConfig.contains("idle.idle-delay-seconds")) {
                fileConfig.set("idle.idle-delay-seconds", config.idleDelaySeconds);
                fileConfig.setComment("idle.idle-delay-seconds", "Default idle delay before stopping the server (seconds)");

                fileConfig.set("idle.check-interval-ms", config.checkIntervalMs);
                fileConfig.setComment("idle.check-interval-ms", "How often the background loop checks player count (milliseconds)");

                fileConfig.set("notification.broadcast-enabled", config.broadcastEnabled);
                fileConfig.setComment("notification.broadcast-enabled", "Whether to broadcast shutdown countdown to players");

                fileConfig.set("notification.broadcast-interval-seconds", config.broadcastIntervalSeconds);
                fileConfig.setComment("notification.broadcast-interval-seconds", "How often to broadcast remaining time (seconds)");

                fileConfig.set("notification.final-warning-seconds", config.finalWarningSeconds);
                fileConfig.setComment("notification.final-warning-seconds", "Below this threshold, broadcast every second");

                fileConfig.set("limits.op-max-delay-seconds", config.opMaxDelaySeconds);
                fileConfig.setComment("limits.op-max-delay-seconds", "Max extra delay for OP players (seconds, default 6h)");

                fileConfig.set("limits.non-op-max-delay-seconds", config.nonOpMaxDelaySeconds);
                fileConfig.setComment("limits.non-op-max-delay-seconds", "Max extra delay for non-OP players (seconds, default 1h)");

                fileConfig.save();
            }

            // Read values from config (cast via Number to avoid Integer→Long ClassCastException)
            config.idleDelaySeconds = fileConfig.<Number>getOrElse("idle.idle-delay-seconds", config.idleDelaySeconds).longValue();
            config.checkIntervalMs = fileConfig.<Number>getOrElse("idle.check-interval-ms", config.checkIntervalMs).longValue();
            config.broadcastEnabled = fileConfig.getOrElse("notification.broadcast-enabled", config.broadcastEnabled);
            config.broadcastIntervalSeconds = fileConfig.<Number>getOrElse("notification.broadcast-interval-seconds", config.broadcastIntervalSeconds).intValue();
            config.finalWarningSeconds = fileConfig.<Number>getOrElse("notification.final-warning-seconds", config.finalWarningSeconds).intValue();
            config.opMaxDelaySeconds = fileConfig.<Number>getOrElse("limits.op-max-delay-seconds", config.opMaxDelaySeconds).longValue();
            config.nonOpMaxDelaySeconds = fileConfig.<Number>getOrElse("limits.non-op-max-delay-seconds", config.nonOpMaxDelaySeconds).longValue();

            fileConfig.close();

            // Validate values
            validate(config);

        } catch (Exception e) {
            AutoStop.LOGGER.error("Failed to load config, using defaults: {}", e.getMessage());
        }

        return config;
    }

    private static void validate(ModConfig config) {
        if (config.idleDelaySeconds <= 0) config.idleDelaySeconds = 300;
        if (config.checkIntervalMs <= 0) config.checkIntervalMs = 1000;
        if (config.broadcastIntervalSeconds <= 0) config.broadcastIntervalSeconds = 60;
        if (config.finalWarningSeconds <= 0) config.finalWarningSeconds = 10;
        if (config.opMaxDelaySeconds <= 0) config.opMaxDelaySeconds = 21600;
        if (config.nonOpMaxDelaySeconds <= 0) config.nonOpMaxDelaySeconds = 3600;
    }

    public long getIdleDelayMillis() {
        return idleDelaySeconds * 1000L;
    }

    public long getIdleDelaySeconds() {
        return idleDelaySeconds;
    }

    public long getCheckIntervalMs() {
        return checkIntervalMs;
    }

    public boolean isBroadcastEnabled() {
        return broadcastEnabled;
    }

    public int getBroadcastIntervalSeconds() {
        return broadcastIntervalSeconds;
    }

    public int getFinalWarningSeconds() {
        return finalWarningSeconds;
    }

    public long getOpMaxDelayMillis() {
        return opMaxDelaySeconds * 1000L;
    }

    public long getNonOpMaxDelayMillis() {
        return nonOpMaxDelaySeconds * 1000L;
    }

    public long getOpMaxDelaySeconds() {
        return opMaxDelaySeconds;
    }

    public long getNonOpMaxDelaySeconds() {
        return nonOpMaxDelaySeconds;
    }
}
