package brineflare;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

final class AbilityControls {
    static final Identifier CAST = new Identifier("brineflare", "cast");

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> {
            var root = CommandManager.literal("brineflare").requires(source -> source.hasPermissionLevel(2));
            for (String action : new String[]{"cooldown", "reset"}) {
                root.then(CommandManager.literal(action)
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(context -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
                                    PlayerPowers state = PlayerPowers.get(target.getServerWorld());
                                    if (action.equals("reset")) {
                                        state.reset(target.getUuid());
                                    } else {
                                        state.clearCooldown(target.getUuid());
                                    }
                                    context.getSource().sendFeedback(() -> Text.translatable(
                                            "command.brineflare." + action, target.getDisplayName()), true);
                                    return 1;
                                })));
            }
            dispatcher.register(root);
        });
        ServerPlayNetworking.registerGlobalReceiver(CAST, (server, player, handler, buffer, sender) -> {
            if (buffer.readableBytes() != 1) {
                return;
            }
            int move = buffer.readUnsignedByte();
            if (move < Power.MOVES.size()) {
                server.execute(() -> cast(player.getServerWorld(), player, move));
            }
        });
    }

    private static void cast(ServerWorld world, PlayerEntity player, int move) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        PlayerPowers state = PlayerPowers.get(world);
        long now = world.getServer().getOverworld().getTime();
        long remaining = state.remaining(player.getUuid(), now);
        if (remaining > 0) {
            player.sendMessage(Text.translatable("message.brineflare.wait", (remaining + 19) / 20), true);
            return;
        }
        Power power = state.powerOf(player.getUuid());
        if (power == null) {
            player.sendMessage(Text.translatable("message.brineflare.no_power"), true);
            return;
        }
        if (power.logia && player.isSubmergedInWater()) {
            player.sendMessage(Text.translatable("message.brineflare.logia_submerged"), true);
            return;
        }

        int cooldown = power.cast(world, player, move);
        if (cooldown == 0) {
            return;
        }

        state.startCooldown(player.getUuid(), now + cooldown);
        player.sendMessage(Text.translatable(power.moveKey(Power.MOVES.get(move))), true);
    }
}
