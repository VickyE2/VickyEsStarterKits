package org.vicky.starterkits.data;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.platform.JsonResourceLoader;
import org.vicky.core.starterkits.platform.ResourceId;

import java.util.Map;

public class NeoForgeJsonReloadListener<T extends JsonResourceLoader> extends SimpleJsonResourceReloadListener {
    @NotNull
    private final T resourceLoader;

    public NeoForgeJsonReloadListener(T resourceLoader) {
        super(resourceLoader.getGson(), resourceLoader.name());
        this.resourceLoader = resourceLoader;
    }

    @Override
    protected void apply(@NonNull Map<ResourceLocation, JsonElement> elements, @NonNull ResourceManager p_10794_, @NonNull ProfilerFiller p_10795_) {
        var map = Maps.<ResourceId, JsonElement>newHashMap();
        for (var entry : elements.entrySet()) {
            map.put(ResourceId.parse(entry.getKey().toString()), entry.getValue());
        }
        resourceLoader.reload(map);
    }

    public @NotNull T getResourceLoader() {
        return resourceLoader;
    }
}
