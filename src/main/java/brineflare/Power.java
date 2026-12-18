package brineflare;

import net.minecraft.entity.LivingEntity;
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
    GALE("gale", true),
    EMBER("ember", true),
    RIME("rime", true),
    REEF("reef", false),
    STORM("storm", true),
    SAND("sand", true),
    PRISM("prism", false),
    BLOOM("bloom", false);

    final String id;
    final boolean logia;

    Power(String id, boolean logia) {
        this.id = id;
        this.logia = logia;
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

    static final List<String> MOVES = List.of("primary", "alternate", "special");

    String moveKey(String move) {
        return "move.brineflare." + id + "." + move;
    }

    int cast(ServerWorld world, PlayerEntity player, int move) {
        if (move == 2) {
            return special(world, player);
        }
        boolean alternate = move == 1;
        return switch (this) {
            case GALE -> gale(world, player, alternate);
            case EMBER -> ember(world, player, alternate);
            case RIME -> rime(world, player, alternate);
            case REEF -> reef(world, player, alternate);
            case STORM -> storm(world, player, alternate);
            case SAND -> sand(world, player, alternate);
            case PRISM -> prism(world, player, alternate);
            case BLOOM -> bloom(world, player, alternate);
        };
    }

    private int special(ServerWorld world, PlayerEntity player) {
        List<LivingEntity> enemies = nearby(world, player, 7, logia);
        Vec3d origin = player.getPos();
        if (this != REEF && enemies.isEmpty()) {
            return unavailable(player, "no_target");
        }
        switch (this) {
            case GALE -> {
                for (LivingEntity enemy : enemies) {
                    Vec3d pull = origin.subtract(enemy.getPos()).multiply(0.22);
                    enemy.setVelocity(pull.x, 0.65, pull.z);
                    enemy.velocityModified = true;
                    effect(enemy, StatusEffects.LEVITATION, 28, 0);
                }
                Waves.spiral(world, origin, ParticleTypes.CLOUD, 6, true);
                signal(world, origin, ParticleTypes.CLOUD, SoundEvents.ENTITY_PHANTOM_FLAP);
            }
            case EMBER -> {
                for (LivingEntity enemy : enemies) {
                    boolean burning = enemy.isOnFire();
                    ignite(world, player, enemy, burning ? 9 : 5);
                }
                Waves.spiral(world, origin, ParticleTypes.FLAME, 7, false);
                signal(world, origin, ParticleTypes.LAVA, SoundEvents.ITEM_FIRECHARGE_USE);
            }
            case RIME -> {
                for (LivingEntity enemy : enemies) {
                    enemy.extinguish();
                    enemy.setFrozenTicks(enemy.getMinFreezeDamageTicks() + 80);
                    effect(enemy, StatusEffects.SLOWNESS, 65, 6);
                    Waves.spiral(world, enemy.getPos(), ParticleTypes.SNOWFLAKE, 1, true);
                }
                signal(world, origin, ParticleTypes.SNOWFLAKE, SoundEvents.BLOCK_GLASS_BREAK);
            }
            case REEF -> {
                if (!player.isTouchingWater()) {
                    return unavailable(player, "needs_water");
                }
                player.setAir(player.getMaxAir());
                player.setVelocity(player.getRotationVec(1).multiply(2.2));
                player.velocityModified = true;
                for (LivingEntity enemy : enemies) {
                    Vec3d push = enemy.getPos().subtract(origin).normalize();
                    enemy.addVelocity(push.x, 0.55, push.z);
                }
                Waves.spiral(world, origin, ParticleTypes.BUBBLE, 5, false);
                signal(world, origin, ParticleTypes.SPLASH, SoundEvents.ENTITY_PLAYER_SPLASH);
            }
            case STORM -> {
                for (LivingEntity enemy : enemies) {
                    Vec3d point = enemy.getEyePos();
                    Waves.beam(world, point.add(0, 5, 0), point, ParticleTypes.ELECTRIC_SPARK);
                    shock(world, player, enemy, enemy.isWet() ? 10 : 6);
                }
                signal(world, origin, ParticleTypes.ELECTRIC_SPARK, SoundEvents.ITEM_TRIDENT_THUNDER);
            }
            case SAND -> {
                int drained = 0;
                for (LivingEntity enemy : enemies) {
                    if (enemy.damage(Logia.elementalDamage(world, player), 4)) {
                        drained++;
                        Waves.beam(world, enemy.getEyePos(), player.getEyePos(), Waves.SAND);
                    }
                }
                player.heal(Math.min(6, drained * 2));
                signal(world, origin, Waves.SAND, SoundEvents.BLOCK_SAND_BREAK);
            }
            case PRISM -> {
                for (LivingEntity enemy : enemies) {
                    Waves.beam(world, player.getEyePos(), enemy.getEyePos(), ParticleTypes.END_ROD);
                    enemy.damage(world.getDamageSources().playerAttack(player), enemy.isGlowing() ? 10 : 4);
                    enemy.removeStatusEffect(StatusEffects.GLOWING);
                }
                signal(world, origin, ParticleTypes.END_ROD, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME);
            }
            case BLOOM -> {
                for (LivingEntity enemy : enemies) {
                    effect(enemy, StatusEffects.POISON, 100, 1);
                    effect(enemy, StatusEffects.WEAKNESS, 100, 1);
                }
                for (PlayerEntity ally : world.getPlayers()) {
                    if (ally == player || (ally.isTeammate(player) && ally.squaredDistanceTo(player) <= 49
                            && player.canSee(ally))) {
                        ally.removeStatusEffect(StatusEffects.POISON);
                        ally.heal(5);
                    }
                }
                Waves.spiral(world, origin, ParticleTypes.CHERRY_LEAVES, 7, false);
                signal(world, origin, ParticleTypes.HEART, SoundEvents.ITEM_BONE_MEAL_USE);
            }
        }
        return 240;
    }

    private static void ignite(ServerWorld world, PlayerEntity player, LivingEntity enemy, int damage) {
        enemy.damage(Logia.elementalDamage(world, player), damage);
        if (enemy.isAlive() && !enemy.isFireImmune() && !enemy.isWet()) {
            enemy.setOnFireFor(9);
        }
    }

    private static int gale(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            for (LivingEntity target : nearby(world, player, 4, true)) {
                if (target.damage(Logia.elementalDamage(world, player), 2)) {
                    Vec3d push = target.getPos().subtract(player.getPos()).multiply(1, 0, 1).normalize();
                    target.addVelocity(push.x * 1.1, 0.35, push.z * 1.1);
                }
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
        LivingEntity target = aimed(world, player, 10);
        if (target == null) {
            return unavailable(player, "no_target");
        }
        Waves.beam(world, player.getEyePos(), target.getEyePos(), ParticleTypes.FLAME);
        ignite(world, player, target, 5);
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
        for (LivingEntity target : nearby(world, player, 5, true)) {
            if (target.damage(Logia.elementalDamage(world, player), 2)) {
                effect(target, StatusEffects.SLOWNESS, 100, 2);
                effect(target, StatusEffects.WEAKNESS, 100, 0);
            }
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
        LivingEntity first = aimed(world, player, 12);
        if (first == null) {
            return unavailable(player, "no_target");
        }

        Waves.beam(world, player.getEyePos(), first.getEyePos(), ParticleTypes.ELECTRIC_SPARK);
        shock(world, player, first, 6);
        nearby(world, player, 16, true).stream()
                .filter(target -> target != first && target.squaredDistanceTo(first) <= 16 && first.canSee(target))
                .sorted(Comparator.comparingDouble(first::squaredDistanceTo))
                .limit(2)
                .forEach(target -> {
                    Waves.beam(world, first.getEyePos(), target.getEyePos(), ParticleTypes.ELECTRIC_SPARK);
                    shock(world, player, target, 3);
                });
        return 150;
    }

    private static int sand(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            for (LivingEntity target : nearby(world, player, 4, true)) {
                if (target.damage(Logia.elementalDamage(world, player), 3)) {
                    effect(target, StatusEffects.BLINDNESS, 45, 0);
                    effect(target, StatusEffects.SLOWNESS, 55, 1);
                }
            }
            signal(world, player.getPos(), Waves.SAND, SoundEvents.BLOCK_SAND_BREAK);
            return 190;
        }

        LivingEntity target = aimed(world, player, 9);
        if (target == null) {
            return unavailable(player, "no_target");
        }
        Waves.beam(world, player.getEyePos(), target.getEyePos(), Waves.SAND);
        if (target.damage(Logia.elementalDamage(world, player), 4)) {
            effect(target, StatusEffects.WEAKNESS, 90, 0);
        }
        signal(world, target.getPos(), Waves.SAND, SoundEvents.BLOCK_SAND_BREAK);
        return 105;
    }

    private static int prism(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            effect(player, StatusEffects.ABSORPTION, 180, 1);
            effect(player, StatusEffects.RESISTANCE, 60, 0);
        } else {
            for (LivingEntity target : nearby(world, player, 5, false)) {
                Vec3d push = target.getPos().subtract(player.getPos()).multiply(1, 0, 1).normalize();
                target.addVelocity(push.x * 1.45, 0.32, push.z * 1.45);
                effect(target, StatusEffects.GLOWING, 240, 0);
            }
        }
        signal(world, player.getPos(), ParticleTypes.END_ROD, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME);
        return alternate ? 320 : 65;
    }

    private static int bloom(ServerWorld world, PlayerEntity player, boolean alternate) {
        if (alternate) {
            player.removeStatusEffect(StatusEffects.POISON);
            effect(player, StatusEffects.REGENERATION, 100, 1);
            signal(world, player.getPos(), ParticleTypes.HEART, SoundEvents.ITEM_BONE_MEAL_USE);
            return 340;
        }

        for (LivingEntity target : nearby(world, player, 5, false)) {
            effect(target, StatusEffects.SLOWNESS, 80, 4);
            signal(world, target.getPos(), ParticleTypes.HAPPY_VILLAGER, SoundEvents.BLOCK_AZALEA_LEAVES_HIT);
        }
        signal(world, player.getPos(), ParticleTypes.HAPPY_VILLAGER, SoundEvents.ITEM_BONE_MEAL_USE);
        return 160;
    }

    private static void shock(ServerWorld world, PlayerEntity player, LivingEntity target, int damage) {
        target.damage(Logia.elementalDamage(world, player), damage);
        signal(world, target.getPos(), ParticleTypes.ELECTRIC_SPARK, SoundEvents.ITEM_TRIDENT_RETURN);
    }

    private static List<LivingEntity> nearby(ServerWorld world, PlayerEntity player, double radius, boolean elemental) {
        return world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(radius),
                target -> target.isAlive() && target.squaredDistanceTo(player) <= radius * radius
                        && canTarget(world, player, target, elemental) && player.canSee(target));
    }

    private static boolean canTarget(ServerWorld world, PlayerEntity player, LivingEntity target, boolean elemental) {
        if (target instanceof HostileEntity) {
            return true;
        }
        return elemental && target instanceof PlayerEntity other && other != player && !other.isSpectator()
                && !other.isCreative() && world.getServer().isPvpEnabled() && player.shouldDamagePlayer(other);
    }

    private static LivingEntity aimed(ServerWorld world, PlayerEntity player, double radius) {
        Vec3d eyes = player.getEyePos();
        Vec3d direction = player.getRotationVec(1);
        return nearby(world, player, radius, true).stream()
                .filter(mob -> mob.getBoundingBox().expand(0.35).raycast(
                        eyes, eyes.add(direction.multiply(radius))).isPresent())
                .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }

    private static void effect(LivingEntity entity, StatusEffect effect, int ticks, int amplifier) {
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
