package org.vicky.core.starterkits.platform;

import com.google.gson.Gson;
import com.google.gson.JsonElement;

import java.util.Map;

public interface JsonResourceLoader {
    void reload(Map<ResourceId, JsonElement> json);

    Gson getGson();

    String name();
}