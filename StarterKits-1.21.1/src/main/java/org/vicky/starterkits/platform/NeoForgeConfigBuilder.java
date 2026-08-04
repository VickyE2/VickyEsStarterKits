package org.vicky.starterkits.platform;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.vicky.core.starterkits.config.platform.ConfigBuilder;
import org.vicky.core.starterkits.config.platform.ConfigValue;

import java.util.List;

public record NeoForgeConfigBuilder(ModConfigSpec.Builder builder) implements ConfigBuilder {

    @Override
    public ConfigBuilder push(String category) {
        builder.push(category);
        return this;
    }

    @Override
    public ConfigBuilder pop() {
        builder.pop();
        return this;
    }

    @Override
    public ConfigBuilder comment(String... comments) {
        builder.comment(comments);
        return this;
    }

    @Override
    public ConfigValue<Boolean> define(String key, boolean defaultValue) {
        return new NeoForgeConfigValue<>(builder.define(key, defaultValue));
    }

    @Override
    public ConfigValue<Integer> define(String key, int defaultValue) {
        return new NeoForgeConfigValue<>(builder.define(key, defaultValue));
    }

    @Override
    public ConfigValue<Double> define(String key, double defaultValue) {
        return new NeoForgeConfigValue<>(builder.define(key, defaultValue));
    }

    @Override
    public ConfigValue<String> define(String key, String defaultValue) {
        return new NeoForgeConfigValue<>(builder.define(key, defaultValue));
    }

    @Override
    public ConfigValue<List<String>> define(String key, List<String> defaultValue) {
        return new NeoForgeConfigValue<>(builder.define(key, defaultValue));
    }

    @Override
    public <E extends Enum<E>> ConfigValue<E> defineEnum(String key, E defaultValue) {
        return new NeoForgeConfigValue<>(builder.defineEnum(key, defaultValue));
    }
}
