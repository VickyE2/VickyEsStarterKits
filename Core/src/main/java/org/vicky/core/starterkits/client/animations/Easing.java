package org.vicky.core.starterkits.client.animations;

@FunctionalInterface
public interface Easing {
    float apply(float progress);

    Easing LINEAR = progress -> progress;

    Easing EASE_OUT_CUBIC = progress -> {
        float inverse = 1.0F - progress;
        return 1.0F - inverse * inverse * inverse;
    };

    Easing EASE_IN_CUBIC = progress ->
            progress * progress * progress;

    Easing EASE_IN_OUT_CUBIC = progress -> {
        if (progress < 0.5F) {
            return 4.0F * progress * progress * progress;
        }

        float value = -2.0F * progress + 2.0F;
        return 1.0F - value * value * value / 2.0F;
    };
}