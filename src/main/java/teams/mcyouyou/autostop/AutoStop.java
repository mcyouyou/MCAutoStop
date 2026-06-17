package teams.mcyouyou.autostop;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import teams.mcyouyou.autostop.command.AutoStopCommand;
import teams.mcyouyou.autostop.config.ModConfig;
import teams.mcyouyou.autostop.tracker.IdleTracker;

public class AutoStop implements ModInitializer {
	public static final String MOD_ID = "autostop";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Static so command lambdas can resolve it at execution time, not capture time
	private static IdleTracker idleTracker;
	private ModConfig config;

	public static IdleTracker getIdleTracker() {
		return idleTracker;
	}

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing MCAutoStop...");

		// Load configuration
		config = ModConfig.load();
		LOGGER.info("Config loaded - idleDelay: {}s, checkInterval: {}ticks, broadcast: {}",
				config.getIdleDelaySeconds(), config.getCheckIntervalMs(), config.isBroadcastEnabled());

		// Register commands directly — CommandRegistrationCallback fires during server startup,
		// BEFORE SERVER_STARTED. IdleTracker is resolved via static getter at execution time.
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			AutoStopCommand.register(dispatcher, config);
			LOGGER.info("Commands registered.");
		});

		// Register server lifecycle to create IdleTracker once the server is available
		ServerLifecycleEvents.SERVER_STARTED.register(this::onServerStarted);

		LOGGER.info("MCAutoStop initialized successfully.");
	}

	private void onServerStarted(MinecraftServer server) {
		LOGGER.info("Server started, initializing idle tracker...");

		// Create the idle tracker (starts background loop immediately)
		idleTracker = new IdleTracker(server, config);

		LOGGER.info("Idle tracker initialized. Idle delay: {}s", config.getIdleDelaySeconds());
	}
}