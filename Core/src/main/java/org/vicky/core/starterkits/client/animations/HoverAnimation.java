package org.vicky.core.starterkits.client.animations;

public final class HoverAnimation {
    private enum State {
        HIDDEN,
        ENTERING,
        VISIBLE,
        EXITING
    }

    private final TooltipAnimationSpec spec;

    private State state = State.HIDDEN;
    private long stateStartedAt = System.currentTimeMillis();

    private float progress;
    private float exitStartProgress = 1.0F;

    public HoverAnimation(TooltipAnimationSpec spec) {
        this.spec = spec;
    }

    public void setHovered(boolean hovered) {
        if (hovered) {
            if (state == State.HIDDEN || state == State.EXITING) {
                progress = currentProgress();
                state = State.ENTERING;
                stateStartedAt = System.currentTimeMillis();
            }
        } else if (state == State.VISIBLE || state == State.ENTERING) {
            exitStartProgress = currentProgress();
            progress = exitStartProgress;
            state = State.EXITING;
            stateStartedAt = System.currentTimeMillis();
        }
    }

    public void update() {
        long elapsed = System.currentTimeMillis() - stateStartedAt;

        switch (state) {
            case HIDDEN -> progress = 0.0F;

            case ENTERING -> {
                float durationProgress = divideDuration(
                        elapsed,
                        spec.enterDurationMillis()
                );

                progress = lerp(progress, 1.0F, durationProgress);

                if (durationProgress >= 1.0F) {
                    progress = 1.0F;
                    state = State.VISIBLE;
                }
            }

            case VISIBLE -> progress = 1.0F;

            case EXITING -> {
                float durationProgress = divideDuration(
                        elapsed,
                        spec.exitDurationMillis()
                );

                progress = lerp(exitStartProgress, 0.0F, durationProgress);

                if (durationProgress >= 1.0F) {
                    progress = 0.0F;
                    state = State.HIDDEN;
                }
            }
        }
    }

    public boolean shouldRender() {
        return state != State.HIDDEN && progress > 0.05F;
    }

    public float alpha() {
        return switch (state) {
            case ENTERING -> spec.enterEasing().apply(clamp(progress));

            case EXITING -> spec.exitEasing().apply(clamp(progress));

            case VISIBLE -> 1.0F;
            case HIDDEN -> 0.0F;
        };
    }

    public float offsetX() {
        float hiddenAmount = 1.0F - alpha();
        SlideDirection direction =
                state == State.EXITING
                        ? spec.exitDirection()
                        : spec.enterDirection();

        return direction.offsetX(
                spec.slideDistance() * hiddenAmount
        );
    }

    public float offsetY() {
        float hiddenAmount = 1.0F - alpha();
        SlideDirection direction =
                state == State.EXITING
                        ? spec.exitDirection()
                        : spec.enterDirection();

        return direction.offsetY(
                spec.slideDistance() * hiddenAmount
        );
    }

    private float currentProgress() {
        return clamp(progress);
    }

    private static float divideDuration(long elapsed, long duration) {
        if (duration <= 0L) {
            return 1.0F;
        }

        return clamp((float) elapsed / duration);
    }

    private static float lerp(float start, float end, float progress) {
        return start + (end - start) * clamp(progress);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}