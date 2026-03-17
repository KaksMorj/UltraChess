package com.ultrachess.visualization;

import org.bukkit.SoundCategory;

public enum SoundEffect {
    HEAVY_PIECE_LANDING("ultrachess:heavy_land", SoundCategory.BLOCKS, 1.0f, 0.95f);

    private final String key;
    private final SoundCategory category;
    private final float volume;
    private final float pitch;

    SoundEffect(String key, SoundCategory category, float volume, float pitch) {
        this.key = key;
        this.category = category;
        this.volume = volume;
        this.pitch = pitch;
    }

    public String getKey() {
        return key;
    }

    public SoundCategory getCategory() {
        return category;
    }

    public float getVolume() {
        return volume;
    }

    public float getPitch() {
        return pitch;
    }
}
