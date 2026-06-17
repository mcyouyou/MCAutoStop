package teams.mcyouyou.autostop.manager;

import net.minecraft.server.MinecraftServer;
import teams.mcyouyou.autostop.AutoStop;
import teams.mcyouyou.autostop.util.MessageUtil;

/**
 * Handles the server shutdown process.
 */
public final class ServerStopManager {
    private ServerStopManager() {
    }

    /**
     * Initiates a graceful server shutdown with a reason message.
     *
     * @param server the Minecraft server instance
     * @param reason the reason for shutting down
     */
    public static void shutdown(MinecraftServer server, String reason) {
        // Broadcast shutdown message
        MessageUtil.broadcastAll(server, "§cServer is shutting down: " + reason);

        // Log to console
        AutoStop.LOGGER.info("Stopping server: {}", reason);

        // Execute graceful shutdown
        server.halt(false);
    }
}
