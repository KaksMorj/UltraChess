package com.ultrachess.visualization;

import org.bukkit.Particle;

public enum ParticleEffect {
    HEAVY_PIECE_LANDING(
        Particle.CAMPFIRE_COSY_SMOKE,
        2,
        0.08,
        0.02,
        0.08,
        0.0,
        0.02,
        8.0,
        6.0,
        1.0,
        0.0,
        0.35,
        0.12
    );

    private final Particle particle;
    private final int countPerPoint;
    private final double spreadX;
    private final double spreadY;
    private final double spreadZ;
    private final double extra;
    private final double verticalOffset;
    private final double squareSize;
    private final double footprintSize;
    private final double perimeterStep;
    private final double riseMin;
    private final double riseMax;
    private final double horizontalJitter;

    ParticleEffect(
        Particle particle,
        int countPerPoint,
        double spreadX,
        double spreadY,
        double spreadZ,
        double extra,
        double verticalOffset,
        double squareSize,
        double footprintSize,
        double perimeterStep,
        double riseMin,
        double riseMax,
        double horizontalJitter
    ) {
        this.particle = particle;
        this.countPerPoint = countPerPoint;
        this.spreadX = spreadX;
        this.spreadY = spreadY;
        this.spreadZ = spreadZ;
        this.extra = extra;
        this.verticalOffset = verticalOffset;
        this.squareSize = squareSize;
        this.footprintSize = footprintSize;
        this.perimeterStep = perimeterStep;
        this.riseMin = riseMin;
        this.riseMax = riseMax;
        this.horizontalJitter = horizontalJitter;
    }

    public Particle getParticle() {
        return particle;
    }

    public int getCountPerPoint() {
        return countPerPoint;
    }

    public double getSpreadX() {
        return spreadX;
    }

    public double getSpreadY() {
        return spreadY;
    }

    public double getSpreadZ() {
        return spreadZ;
    }

    public double getExtra() {
        return extra;
    }

    public double getVerticalOffset() {
        return verticalOffset;
    }

    public double getSquareSize() {
        return squareSize;
    }

    public double getFootprintSize() {
        return footprintSize;
    }

    public double getPerimeterStep() {
        return perimeterStep;
    }

    public double getRiseMin() {
        return riseMin;
    }

    public double getRiseMax() {
        return riseMax;
    }

    public double getHorizontalJitter() {
        return horizontalJitter;
    }
}
