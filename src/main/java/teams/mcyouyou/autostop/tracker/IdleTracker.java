package teams.mcyouyou.autostop.tracker;

import net.minecraft.server.MinecraftServer;
import teams.mcyouyou.autostop.config.ModConfig;
import teams.mcyouyou.autostop.manager.ServerStopManager;
import teams.mcyouyou.autostop.util.MessageUtil;
import teams.mcyouyou.autostop.util.TimeParser;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Background loop polls the real player list every second.
 * <p>
 * When players are present → refreshes {@code lastActiveTime}.
 * When no players → checks if {@code now - lastActiveTime ≥ idleDelay + extraDelay}.
 * No state machine needed — the loop is the single source of truth.
 */
public class IdleTracker {
    private final MinecraftServer server;
    private final ModConfig config;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "MCAutoStop-IdleTracker");
        t.setDaemon(true);
        return t;
    });

    private long extraDelayMs = 0;
    private long lastActiveTime;        // last moment a player was seen online
    private long lastBroadcastMs = 0;
    private boolean finalWarningActive = false;
    private ScheduledFuture<?> checkTask;

    public IdleTracker(MinecraftServer server, ModConfig config) {
        this.server = server;
        this.config = config;
        this.lastActiveTime = System.currentTimeMillis();
        startChecker();
    }

    // ---- Background loop ----

    private void startChecker() {
        long interval = config.getCheckIntervalMs();
        checkTask = scheduler.scheduleAtFixedRate(this::check, 0, Math.max(interval, 100L), TimeUnit.MILLISECONDS);
    }

    private void stopChecker() {
        if (checkTask != null) {
            checkTask.cancel(false);
            checkTask = null;
        }
    }

    private void check() {
        int playerCount;
        try {
            playerCount = server.getPlayerList().getPlayers().size();
        } catch (Exception e) {
            return; // server not fully ready yet
        }

        long now = System.currentTimeMillis();

        if (playerCount > 0) {
            // Someone is online — refresh the "last active" timestamp
            lastActiveTime = now;
            finalWarningActive = false;

            // If we were previously counting down with extra delay, clear it now
            // so next idle starts fresh
            if (extraDelayMs > 0) {
                extraDelayMs = 0;
                MessageUtil.info("Extra delay cleared — player activity detected.");
            }
            return;
        }

        // --- No players online — check elapsed idle time ---
        long totalDelay = config.getIdleDelayMillis() + extraDelayMs;
        long idleElapsed = now - lastActiveTime;
        long remaining = totalDelay - idleElapsed;

        // Broadcast
        if (config.isBroadcastEnabled()) {
            if (remaining <= config.getFinalWarningSeconds() * 1000L) {
                if (!finalWarningActive || (now - lastBroadcastMs >= 1000)) {
                    finalWarningActive = true;
                    lastBroadcastMs = now;
                    long rem = remaining;
                    server.execute(() ->
                            MessageUtil.broadcastAll(server,
                                    "§cServer will shut down in " + TimeParser.formatTime(rem) + "..."));
                }
            } else if (now - lastBroadcastMs >= config.getBroadcastIntervalSeconds() * 1000L) {
                lastBroadcastMs = now;
                long rem = remaining;
                server.execute(() ->
                        MessageUtil.broadcastAll(server,
                                "Server will shut down in " + TimeParser.formatTime(rem) + " if no players join."));
            }
        }

        // Shutdown
        if (remaining <= 0) {
            stopChecker();
            server.execute(() -> ServerStopManager.shutdown(server, "Idle timeout reached"));
        }
    }

    // ---- Commands ----

    public void addExtraDelay(long extraMillis) {
        if (extraMillis <= 0) return;
        extraDelayMs += extraMillis;
        MessageUtil.info("Extra delay added: {}. Total idle delay: {}",
                TimeParser.formatTime(extraMillis), TimeParser.formatTime(config.getIdleDelayMillis() + extraDelayMs));
    }

    // ---- Getters ----

    public long getCurrentTotalDelay() {
        return config.getIdleDelayMillis() + extraDelayMs;
    }

    public long getExtraDelayMs() {
        return extraDelayMs;
    }

    public long getRemainingMs() {
        return Math.max(0, getCurrentTotalDelay() - (System.currentTimeMillis() - lastActiveTime));
    }

    public int getActivePlayerCount() {
        try {
            return server.getPlayerList().getPlayers().size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isIdle() {
        return getActivePlayerCount() == 0 && getRemainingMs() > 0;
    }
}
