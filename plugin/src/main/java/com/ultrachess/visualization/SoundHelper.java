package com.ultrachess.visualization;

import org.bukkit.Location;
import org.bukkit.World;

public final class SoundHelper {

    private SoundHelper() {
    }

    public static void playAt(Location location, SoundEffect effect) {
        if (location == null || effect == null) {
            return;
        }

        World world = location.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(location, effect.getKey(), effect.getCategory(), effect.getVolume(), effect.getPitch());
    }
}
