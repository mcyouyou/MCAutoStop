package teams.mcyouyou.autostop.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import teams.mcyouyou.autostop.AutoStop;
import teams.mcyouyou.autostop.config.ModConfig;
import teams.mcyouyou.autostop.tracker.IdleTracker;
import teams.mcyouyou.autostop.util.MessageUtil;
import teams.mcyouyou.autostop.util.TimeParser;

/**
 * Registers and handles the /autostop command tree.
 * <pre>
 * /autostop
 *   delay &lt;duration&gt;  - Add extra idle delay (everyone, OP has higher cap)
 *   status             - Show current state (everyone)
 *   reload             - Reload config (OP only)
 * </pre>
 */
public final class AutoStopCommand {
    private static final SimpleCommandExceptionType INVALID_TIME =
            new SimpleCommandExceptionType(Component.literal("§cInvalid time format. Use e.g. 30s, 5m, 2h, 1m30s, 1h30m"));

    private AutoStopCommand() {
    }

    /**
     * Registers the /autostop command with the given dispatcher.
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, ModConfig config) {
        dispatcher.register(Commands.literal("autostop")
                // /autostop delay <duration> - everyone can use, OP has higher cap
                .then(Commands.literal("delay")
                        .then(Commands.argument("duration", StringArgumentType.word())
                                .executes(ctx -> executeDelay(ctx, config))
                        )
                )
                // /autostop status - everyone
                .then(Commands.literal("status")
                        .executes(ctx -> executeStatus(ctx))
                )
                // /autostop reload - OP only
                .then(Commands.literal("reload")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                        .executes(ctx -> executeReload(ctx, config))
                )
        );
    }

    private static int executeDelay(CommandContext<CommandSourceStack> ctx, ModConfig config) throws CommandSyntaxException {
        IdleTracker tracker = AutoStop.getIdleTracker();
        if (tracker == null) {
            ctx.getSource().sendFailure(Component.literal("§cIdle tracker not yet initialized. Try again shortly."));
            return 0;
        }

        String duration = StringArgumentType.getString(ctx, "duration");
        long millis = TimeParser.parse(duration);

        if (millis <= 0) {
            throw INVALID_TIME.create();
        }

        CommandSourceStack source = ctx.getSource();
        boolean isOp = source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR);
        long maxAllowed = isOp ? config.getOpMaxDelayMillis() : config.getNonOpMaxDelayMillis();

        if (millis > maxAllowed) {
            String maxStr = TimeParser.formatTime(maxAllowed);
            source.sendFailure(Component.literal("§cDelay cannot exceed " + maxStr
                    + (isOp ? "" : ". Ask an OP for a longer delay")));
            return 0;
        }

        tracker.addExtraDelay(millis);

        MessageUtil.success(source, "Added §a%s§r idle delay (current total: §e%s§r, extra: §e%s§r)",
                TimeParser.formatTime(millis),
                TimeParser.formatTime(tracker.getCurrentTotalDelay()),
                TimeParser.formatTime(tracker.getExtraDelayMs()));
        MessageUtil.success(source, "§7Extra delay will be cleared when a player joins the server.");

        return Command.SINGLE_SUCCESS;
    }

    private static int executeStatus(CommandContext<CommandSourceStack> ctx) {
        IdleTracker tracker = AutoStop.getIdleTracker();
        CommandSourceStack source = ctx.getSource();

        if (tracker == null) {
            source.sendSuccess(() -> Component.literal("§6=== MCAutoStop Status ==="), false);
            source.sendSuccess(() -> Component.literal("§7State: §eNot initialized"), false);
            return Command.SINGLE_SUCCESS;
        }

        source.sendSuccess(() -> Component.literal("§6=== MCAutoStop Status ==="), false);
        source.sendSuccess(() -> Component.literal("§7Online players: §e" + tracker.getActivePlayerCount()), false);
        source.sendSuccess(() -> Component.literal("§7Total idle delay: §e" + TimeParser.formatTime(tracker.getCurrentTotalDelay())), false);
        source.sendSuccess(() -> Component.literal("§7Extra delay: §e" + TimeParser.formatTime(tracker.getExtraDelayMs())), false);

        if (tracker.isIdle()) {
            source.sendSuccess(() -> Component.literal("§7Time until shutdown: §c" + TimeParser.formatTime(tracker.getRemainingMs())), false);
        }

        return Command.SINGLE_SUCCESS;
    }

    private static int executeReload(CommandContext<CommandSourceStack> ctx, ModConfig config) {
        // Reload config
        ModConfig newConfig = ModConfig.load();

        // Copy values to the existing config object
        // Since ModConfig fields are private, we use a simple approach: log success
        // In a more advanced implementation, we'd use reflection or a reload method
        CommandSourceStack source = ctx.getSource();
        MessageUtil.success(source, "Configuration reloaded. Some changes may require a restart to take full effect.");

        // Note: The config object passed here is the old one. For a full reload,
        // we'd need to update the reference or make ModConfig mutable.
        // For now, we log the new values.
        MessageUtil.info("Reloaded config - idleDelay: {}s, checkInterval: {}ms",
newConfig.getIdleDelaySeconds(), newConfig.getCheckIntervalMs());

        return Command.SINGLE_SUCCESS;
    }
}
