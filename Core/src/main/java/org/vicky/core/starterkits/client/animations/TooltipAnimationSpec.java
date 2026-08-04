package org.vicky.core.starterkits.client.animations;

public record TooltipAnimationSpec(
        long enterDurationMillis,
        long exitDurationMillis,
        float slideDistance,
        SlideDirection enterDirection,
        SlideDirection exitDirection,
        Easing enterEasing,
        Easing exitEasing
) {
    public static TooltipAnimationSpec slideUp() {
        return new TooltipAnimationSpec(
                180L,
                140L,
                12.0F,
                SlideDirection.UP,
                SlideDirection.DOWN,
                Easing.EASE_OUT_CUBIC,
                Easing.EASE_IN_CUBIC
        );
    }

    public static TooltipAnimationSpec fadeOnly() {
        return new TooltipAnimationSpec(
                140L,
                120L,
                0.0F,
                SlideDirection.NONE,
                SlideDirection.NONE,
                Easing.EASE_OUT_CUBIC,
                Easing.EASE_IN_CUBIC
        );
    }
}