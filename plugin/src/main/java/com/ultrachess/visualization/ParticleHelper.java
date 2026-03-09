package com.ultrachess.visualization;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.concurrent.ThreadLocalRandom;

public final class ParticleHelper {

    private ParticleHelper() {
    }

    public static void spawnAt(Location location, ParticleEffect effect) {
        if (location == null || effect == null) {
            return;
        }

        World world = location.getWorld();
        if (world == null) {
            return;
        }

        double inset = (effect.getSquareSize() - effect.getFootprintSize()) / 2.0;
        double minX = location.getX() + inset + 0.5;
        double minZ = location.getZ() + inset + 0.5;
        double maxX = minX + effect.getFootprintSize() - 1.0;
        double maxZ = minZ + effect.getFootprintSize() - 1.0;
        double baseY = location.getY() + effect.getVerticalOffset();
        double step = effect.getPerimeterStep();

        for (double x = minX; x <= maxX; x += step) {
            spawnAtPoint(world, effect, x, baseY, minZ);
            spawnAtPoint(world, effect, x, baseY, maxZ);
        }

        for (double z = minZ + step; z < maxZ; z += step) {
            spawnAtPoint(world, effect, minX, baseY, z);
            spawnAtPoint(world, effect, maxX, baseY, z);
        }
    }

    private static void spawnAtPoint(World world, ParticleEffect effect, double x, double y, double z) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double xJitter = random.nextDouble(-effect.getHorizontalJitter(), effect.getHorizontalJitter());
        double zJitter = random.nextDouble(-effect.getHorizontalJitter(), effect.getHorizontalJitter());
        double yRise = random.nextDouble(effect.getRiseMin(), effect.getRiseMax());

        world.spawnParticle(
            effect.getParticle(),
            x + xJitter,
            y + yRise,
            z + zJitter,
            effect.getCountPerPoint(),
            effect.getSpreadX(),
            effect.getSpreadY(),
            effect.getSpreadZ(),
            effect.getExtra()
        );
    }
}
