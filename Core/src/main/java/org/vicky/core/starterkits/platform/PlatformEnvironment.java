package org.vicky.core.starterkits.platform;

public interface PlatformEnvironment {

    boolean isClient();

    boolean isServer();

    void runOnClient(Runnable runnable);
}