package org.vicky.core.starterkits.config.platform;

public interface ConfigValue<T> {

    T get();

    void set(T value);

}