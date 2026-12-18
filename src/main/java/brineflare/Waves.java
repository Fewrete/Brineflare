package brineflare;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.block.Blocks;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class Waves {
    static final ParticleEffect SAND = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState());
    private static final Map<ServerWorld, List<Wave>> active = new HashMap<>();

    static void register() {
        ServerWorldEvents.UNLOAD.register((server, world) -> active.remove(world));
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            List<Wave> waves = active.get(world);
            if (waves != null) {
                waves.removeIf(wave -> wave.draw(world));
            }
        });
    }

    static void spiral(ServerWorld world, Vec3d origin, ParticleEffect particle, double radius, boolean inward) {
        List<Wave> waves = active.computeIfAbsent(world, ignored -> new ArrayList<>());
        if (waves.size() < 32) {
            waves.add(new Wave(origin, particle, radius, inward, world.getTime()));
        }
    }

    private record Wave(Vec3d origin, ParticleEffect particle, double radius, boolean inward, long start) {
        boolean draw(ServerWorld world) {
            double progress = Math.min(1, (world.getTime() - start + 1) / 12.0);
            double distance = radius * (inward ? 1 - progress : progress);
            for (int i = 0; i < 10; i++) {
                double angle = Math.PI * (i / 5.0 + progress);
                world.spawnParticles(particle, origin.x + Math.cos(angle) * distance,
                        origin.y + 0.2 + progress * (inward ? 2.2 : 0.6),
                        origin.z + Math.sin(angle) * distance, 1, 0, 0, 0, 0.01);
            }
            return progress >= 1;
        }
    }

    static void beam(ServerWorld world, Vec3d start, Vec3d end, ParticleEffect particle) {
        int steps = Math.min(24, (int) Math.ceil(start.distanceTo(end) * 2));
        for (int i = 1; i <= steps; i++) {
            Vec3d point = start.lerp(end, (double) i / steps);
            world.spawnParticles(particle, point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0.01);
        }
    }
}
