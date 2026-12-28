package name.claimvector;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** /claimvector, with the same sub-commands as EyeVector. */
final class ClaimVectorCommand {
    private ClaimVectorCommand() {}

    static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        LiteralArgumentBuilder<FabricClientCommandSource> precision = literal("precision");
        for (ClaimTracker.Precision p : ClaimTracker.Precision.values()) {
            precision.then(literal(p.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
                ClaimTracker.precision = p;
                reply(c.getSource(), "claimvector.precision.set", p.label());
                return 1;
            }));
        }

        dispatcher.register(literal("claimvector")
                .executes(c -> {
                    for (String line : new String[]{"header", "mode", "distance", "precision", "reset", "status"}) {
                        reply(c.getSource(), "claimvector.help." + line);
                    }
                    return 1;
                })
                .then(literal("mode").then(argument("count", IntegerArgumentType.integer(2, 3))
                        .suggests((c, b) -> b.suggest(2).suggest(3).buildFuture())
                        .executes(c -> {
                            ClaimTracker.mode = IntegerArgumentType.getInteger(c, "count");
                            ClaimTracker.clear();
                            reply(c.getSource(), "claimvector.mode.set", ClaimTracker.mode);
                            return 1;
                        })))
                .then(literal("distance").then(argument("blocks", IntegerArgumentType.integer(16, 500))
                        .suggests((c, b) -> b.suggest(16).suggest(30).suggest(50).suggest(100).suggest(200).buildFuture())
                        .executes(c -> {
                            ClaimTracker.minDistance = IntegerArgumentType.getInteger(c, "blocks");
                            reply(c.getSource(), "claimvector.distance.set", ClaimTracker.minDistance);
                            return 1;
                        })))
                .then(precision)
                .then(literal("reset").executes(c -> {
                    ClaimTracker.clear();
                    reply(c.getSource(), "claimvector.cleared");
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    reply(c.getSource(), "claimvector.status.header");
                    reply(c.getSource(), "claimvector.status.mode", ClaimTracker.mode, ClaimTracker.recordedCount());
                    reply(c.getSource(), "claimvector.status.config", ClaimTracker.minDistance, ClaimTracker.precision.label());
                    return 1;
                })));
    }

    private static void reply(FabricClientCommandSource source, String key, Object... args) {
        source.sendFeedback(Component.translatable(key, args));
    }
}
