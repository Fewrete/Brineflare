package brineflare;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.UUID;

final class PlayerPowers extends PersistentState {
    private final NbtCompound powers;

    private PlayerPowers(NbtCompound powers) {
        this.powers = powers;
    }

    static PlayerPowers get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(
                nbt -> new PlayerPowers(nbt.getCompound("powers")),
                () -> new PlayerPowers(new NbtCompound()),
                "brineflare_powers"
        );
    }

    Power powerOf(UUID player) {
        String key = player.toString();
        return powers.contains(key, NbtElement.STRING_TYPE) ? Power.byId(powers.getString(key)) : null;
    }

    void choose(UUID player, Power power) {
        powers.putString(player.toString(), power.id);
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.put("powers", powers.copy());
        return nbt;
    }
}
