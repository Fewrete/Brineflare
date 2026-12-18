package brineflare;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;

enum Power {
    GALE("gale"),
    EMBER("ember"),
    RIME("rime"),
    REEF("reef"),
    STORM("storm");

    final String id;

    Power(String id) {
        this.id = id;
    }

    static Power byId(String id) {
        for (Power power : values()) {
            if (power.id.equals(id)) {
                return power;
            }
        }
        return null;
    }

    Text nameText() {
        return Text.translatable("item.brineflare." + id + "_fruit");
    }

    String moveKey(boolean alternate) {
        return "move.brineflare." + id + (alternate ? ".alternate" : ".primary");
    }

    int cast(ServerWorld world, PlayerEntity player, boolean alternate) {
        return switch (this) {
            case GALE -> gale(world, player, alternate);
            case EMBER -> ember(world, player, alternate);
            case RIME -> rime(world, player, alternate);
            case REEF -> reef(world, player, alternate);
            case STORM -> storm(world, player, alternate);
        };
    }

    private static int gale(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            for (HostileEntity target : nearby(world, player, 4)) {
                Vec3d push = target.getPos().subtract(player.getPos()).multiply(1, 0, 1).normalize();
                target.addVelocity(push.x * 1.1, 0.35, push.z * 1.1);
            }
        } else {
            if (player.hasVehicle() || player.isFallFlying()) {
                return unavailable(player, "gale_blocked");
            }
            Vec3d dash = player.getRotationVec(1).multiply(1.3);
            player.setVelocity(dash.x, Math.max(-0.15, dash.y), dash.z);
            player.velocityModified = true;
            effect(player, StatusEffects.SLOW_FALLING, 45, 0);
        }
        signal(world, player.getPos(), ParticleTypes.CLOUD, SoundEvents.ENTITY_PHANTOM_FLAP);
        return alternate ? 160 : 90;
    }

    private static int ember(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            effect(player, StatusEffects.FIRE_RESISTANCE, 320, 0);
            signal(world, player.getPos(), ParticleTypes.SMALL_FLAME, SoundEvents.ITEM_FIRECHARGE_USE);
            return 500;
        }
        HostileEntity target = aimed(world, player, 10);
        if (target == null) {
            return unavailable(player, "no_target");
        }
        target.damage(world.getDamageSources().playerAttack(player), 5);
        target.setOnFireFor(4);
        signal(world, target.getPos(), ParticleTypes.FLAME, SoundEvents.ITEM_FIRECHARGE_USE);
        return 110;
    }

    private static int rime(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            effect(player, StatusEffects.RESISTANCE, 120, 1);
            effect(player, StatusEffects.SLOWNESS, 60, 0);
            signal(world, player.getPos(), ParticleTypes.SNOWFLAKE, SoundEvents.BLOCK_GLASS_PLACE);
            return 260;
        }
        for (HostileEntity target : nearby(world, player, 5)) {
            effect(target, StatusEffects.SLOWNESS, 100, 2);
            effect(target, StatusEffects.WEAKNESS, 100, 0);
            signal(world, target.getPos(), ParticleTypes.SNOWFLAKE, SoundEvents.BLOCK_GLASS_PLACE);
        }
        signal(world, player.getPos(), ParticleTypes.SNOWFLAKE, SoundEvents.BLOCK_GLASS_PLACE);
        return 180;
    }

    private static int reef(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            if (!player.isTouchingWater()) {
                return unavailable(player, "needs_water");
            }
            effect(player, StatusEffects.REGENERATION, 140, 0);
            effect(player, StatusEffects.ABSORPTION, 240, 0);
            signal(world, player.getPos(), ParticleTypes.HEART, SoundEvents.BLOCK_CONDUIT_AMBIENT_SHORT);
            return 360;
        }
        effect(player, StatusEffects.WATER_BREATHING, 600, 0);
        effect(player, StatusEffects.DOLPHINS_GRACE, 220, 0);
        signal(world, player.getPos(), ParticleTypes.BUBBLE_POP, SoundEvents.BLOCK_CONDUIT_ACTIVATE);
        return 280;
    }

    private static int storm(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            effect(player, StatusEffects.SPEED, 180, 1);
            effect(player, StatusEffects.HASTE, 180, 0);
            signal(world, player.getPos(), ParticleTypes.ELECTRIC_SPARK, SoundEvents.ITEM_TRIDENT_RETURN);
            return 240;
        }
        HostileEntity first = aimed(world, player, 12);
        if (first == null) {
            return unavailable(player, "no_target");
        }

        shock(world, player, first, 6);
        nearby(world, player, 16).stream()
                .filter(target -> target != first && target.squaredDistanceTo(first) <= 16 && first.canSee(target))
                .sorted(Comparator.comparingDouble(first::squaredDistanceTo))
                .limit(2)
                .forEach(target -> shock(world, player, target, 3));
        return 150;
    }

    private static void shock(ServerWorld world, PlayerEntity player, HostileEntity target, int damage) {
        target.damage(world.getDamageSources().playerAttack(player), damage);
        signal(world, target.getPos(), ParticleTypes.ELECTRIC_SPARK, SoundEvents.ITEM_TRIDENT_RETURN);
    }

    private static List<HostileEntity> nearby(ServerWorld world, PlayerEntity player, double radius) {
        return world.getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(radius),
                mob -> mob.isAlive() && mob.squaredDistanceTo(player) <= radius * radius && player.canSee(mob));
    }

    private static HostileEntity aimed(ServerWorld world, PlayerEntity player, double radius) {
        Vec3d eyes = player.getEyePos();
        Vec3d direction = player.getRotationVec(1);
        return nearby(world, player, radius).stream()
                .filter(mob -> mob.getBoundingBox().expand(0.35).raycast(
                        eyes, eyes.add(direction.multiply(radius))).isPresent())
                .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }

    private static void effect(net.minecraft.entity.LivingEntity entity, StatusEffect effect, int ticks, int amplifier) {
        entity.addStatusEffect(new StatusEffectInstance(effect, ticks, amplifier));
    }

    private static void signal(ServerWorld world, Vec3d position, ParticleEffect particles, SoundEvent sound) {
        world.spawnParticles(particles, position.x, position.y + 0.8, position.z, 16, 0.45, 0.35, 0.45, 0.035);
        world.playSound(null, position.x, position.y, position.z, sound, SoundCategory.PLAYERS, 0.65f, 1);
    }

    private static int unavailable(PlayerEntity player, String reason) {
        player.sendMessage(Text.translatable("message.brineflare." + reason), true);
        return 0;
    }
}
