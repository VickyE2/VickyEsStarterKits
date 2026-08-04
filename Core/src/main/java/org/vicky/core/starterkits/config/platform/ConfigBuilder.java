package org.vicky.core.starterkits.config.platform;

import java.util.List;

public interface ConfigBuilder {

    ConfigBuilder push(String category);

    ConfigBuilder pop();

    ConfigBuilder comment(String... comments);

    ConfigValue<Boolean> define(String key, boolean defaultValue);

    ConfigValue<Integer> define(String key, int defaultValue);

    ConfigValue<Double> define(String key, double defaultValue);

    ConfigValue<String> define(String key, String defaultValue);

    ConfigValue<List<String>> define(String key, List<String> defaultValue);

    <E extends Enum<E>> ConfigValue<E> defineEnum(
            String key,
            E defaultValue
    );
}