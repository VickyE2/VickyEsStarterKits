package org.vicky.starterkits.platform;

import org.vicky.core.starterkits.platform.player.PlatformRandom;

import java.util.Random;

public class ForgeRandom implements PlatformRandom {

    private final Random delegate;

    public ForgeRandom(Random delegate) {
        this.delegate = delegate;
    }

    @Override
    public int nextInt(int bound) {
        return delegate.nextInt(bound);
    }

    @Override
    public boolean nextBoolean() {
        return delegate.nextBoolean();
    }

    @Override
    public float nextFloat() {
        return delegate.nextFloat();
    }

    @Override
    public double nextDouble() {
        return delegate.nextDouble();
    }
}
