package brineflare;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

final class Logia {
    private static final RegistryKey<DamageType> ELEMENTAL =
            RegistryKey.of(RegistryKeys.DAMAGE_TYPE, new Identifier("brineflare", "elemental"));
    private static final TagKey<DamageType> PHYSICAL =
            TagKey.of(RegistryKeys.DAMAGE_TYPE, new Identifier("brineflare", "logia_phases_through"));

    static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity player) || player.isSubmergedInWater() || !source.isIn(PHYSICAL)) {
                return true;
            }

            ServerWorld world = player.getServerWorld();
            Power power = PlayerPowers.get(world).powerOf(player.getUuid());
            if (power == null || !power.logia) {
                return true;
            }

            world.spawnParticles(ParticleTypes.POOF, player.getX(), player.getBodyY(0.6), player.getZ(),
                    7, 0.26, 0.28, 0.26, 0.025);
            return false;
        });
    }

    static DamageSource elementalDamage(ServerWorld world, PlayerEntity attacker) {
        var types = world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE);
        return new DamageSource(types.entryOf(ELEMENTAL), attacker);
    }
}
