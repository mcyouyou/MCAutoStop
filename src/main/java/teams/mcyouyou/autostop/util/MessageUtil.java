package teams.mcyouyou.autostop.util;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import teams.mcyouyou.autostop.AutoStop;

/**
 * Utility for formatting and sending messages to players and the console.
 */
public final class MessageUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(AutoStop.MOD_ID);

    private MessageUtil() {
    }

    /**
     * Sends a success (green) message to the command source.
     */
    public static void success(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal("§a[MCAutoStop] " + message), true);
    }

    /**
     * Sends a success message with formatted arguments.
     */
    public static void success(CommandSourceStack source, String format, Object... args) {
        success(source, String.format(format, args));
    }

    /**
     * Sends an error (red) message to the command source.
     */
    public static void error(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal("§c[MCAutoStop] " + message));
    }

    /**
     * Sends an error message with formatted arguments.
     */
    public static void error(CommandSourceStack source, String format, Object... args) {
        error(source, String.format(format, args));
    }

    /**
     * Broadcasts a message to all online players.
     */
    public static void broadcastAll(MinecraftServer server, String message) {
        server.getPlayerList().broadcastSystemMessage(Component.literal("§e[MCAutoStop] " + message), false);
    }

    /**
     * Logs an info message to console.
     */
    public static void info(String message) {
        LOGGER.info(message);
    }

    /**
     * Logs an info message with SLF4J-style {} placeholders.
     */
    public static void info(String format, Object... args) {
        LOGGER.info(format, args);
    }

    /**
     * Logs a warning message to console.
     */
    public static void warn(String message) {
        LOGGER.warn(message);
    }

    /**
     * Logs an error message to console.
     */
    public static void error(String message) {
        LOGGER.error(message);
    }
}
