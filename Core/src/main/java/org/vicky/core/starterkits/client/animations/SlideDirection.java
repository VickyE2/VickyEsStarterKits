package org.vicky.core.starterkits.client.animations;

public enum SlideDirection {
    UP(0, 1),
    DOWN(0, -1),
    LEFT(1, 0),
    RIGHT(-1, 0),
    NONE(0, 0);

    private final float xMultiplier;
    private final float yMultiplier;

    SlideDirection(float xMultiplier, float yMultiplier) {
        this.xMultiplier = xMultiplier;
        this.yMultiplier = yMultiplier;
    }

    public float offsetX(float distance) {
        return xMultiplier * distance;
    }

    public float offsetY(float distance) {
        return yMultiplier * distance;
    }
}