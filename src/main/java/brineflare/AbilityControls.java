package brineflare;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

final class AbilityControls {
    static final Identifier CAST = new Identifier("brineflare", "cast");

    static void register(Item seal) {
        ServerPlayNetworking.registerGlobalReceiver(CAST, (server, player, handler, buffer, sender) -> {
            if (buffer.readableBytes() != 1) {
                return;
            }
            int move = buffer.readUnsignedByte();
            if (move <= 1) {
                server.execute(() -> cast(player.getServerWorld(), player, seal, move == 1));
            }
        });
    }

    static boolean cast(ServerWorld world, PlayerEntity player, Item seal, boolean alternate) {
        if (!player.isAlive() || player.isSpectator() || player.getItemCooldownManager().isCoolingDown(seal)) {
            return false;
        }

        Power power = PlayerPowers.get(world).powerOf(player.getUuid());
        if (power == null) {
            player.sendMessage(Text.translatable("message.brineflare.no_power"), true);
            return false;
        }
        if (power.logia && player.isSubmergedInWater()) {
            player.sendMessage(Text.translatable("message.brineflare.logia_submerged"), true);
            return false;
        }

        int cooldown = power.cast(world, player, alternate);
        if (cooldown == 0) {
            return false;
        }

        player.getItemCooldownManager().set(seal, cooldown);
        player.sendMessage(Text.translatable(power.moveKey(alternate)), true);
        return true;
    }
}
