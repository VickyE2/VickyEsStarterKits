package org.vicky.starterkits.platform;

import net.minecraft.util.RandomSource;
import org.vicky.core.starterkits.platform.player.PlatformRandom;

public class NeoForgeRandom implements PlatformRandom {

    private final RandomSource delegate;

    public NeoForgeRandom(RandomSource delegate) {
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
