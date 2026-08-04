package org.vicky.starterkits.logic.advancement;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementDefinition;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.starterkits.platform.ForgeHacks;

import java.io.IOException;
import java.nio.file.Path;

public final class ForgeAdvancementProvider
        implements DataProvider {

    private final DataGenerator output;
    private final ForgeAdvancementRegistrar registrar;

    public ForgeAdvancementProvider(
            DataGenerator output,
            ForgeAdvancementRegistrar registrar
    ) {
        this.output = output;
        this.registrar = registrar;
    }

    @Override
    public void run(
            @NonNull HashCache cachedOutput
    ) throws IOException {
        Path outputFolder =
                output.getOutputFolder().resolve("data");


        for (PlatformAdvancementDefinition definition
                : registrar.definitions()) {

            LogUtils.getLogger().info("Registering Advancement {}", definition.id());

            JsonObject json = serialize(definition);

            net.minecraft.resources.ResourceLocation id =
                    toMinecraftId(definition.id());

            Path targetPath = outputFolder
                    .resolve(id.getNamespace())
                    .resolve("advancements")
                    .resolve(id.getPath() + ".json");

            DataProvider.save(
                    new GsonBuilder()
                            .setPrettyPrinting()
                            .create(),
                    cachedOutput,
                    json,
                    targetPath
            );
        }
    }

    @Override
    public @NonNull String getName() {
        return "StarterKits Advancements";
    }


    private JsonObject serialize(
            PlatformAdvancementDefinition definition
    ) {
        JsonObject root = new JsonObject();

        if (definition.parent() != null) {
            root.addProperty(
                    "parent",
                    definition.parent().toString()
            );
        }

        root.add(
                "display",
                serializeDisplay(definition)
        );

        JsonObject criteria = getCriteria(definition);

        root.add("criteria", criteria);

        JsonArray requirements = new JsonArray();

        for (String criterionName : definition.criteria()) {
            JsonArray group = new JsonArray();
            group.add(criterionName);
            requirements.add(group);
        }

        root.add("requirements", requirements);

        return root;
    }

    static @NonNull JsonObject getCriteria(PlatformAdvancementDefinition definition) {
        JsonObject criteria = new JsonObject();

        for (String criterionName : definition.criteria()) {
            JsonObject criterion = new JsonObject();

            /*
             * The impossible trigger means your code must explicitly award
             * this criterion when the kit is successfully claimed.
             */
            criterion.addProperty(
                    "trigger",
                    "minecraft:impossible"
            );

            criteria.add(
                    criterionName,
                    criterion
            );
        }
        return criteria;
    }

    private JsonObject serializeDisplay(
            PlatformAdvancementDefinition definition
    ) {
        JsonObject display = new JsonObject();

        JsonObject icon = new JsonObject();
        icon.addProperty(
                "item",
                definition.icon().toString()
        );

        display.add("icon", icon);
        display.add(
                "title",
                translatedComponent(ForgeHacks.component(definition.title()))
        );
        display.add(
                "description",
                translatedComponent(ForgeHacks.component(definition.description()))
        );

        display.addProperty(
                "frame",
                definition.frame().name().toLowerCase()
        );

        display.addProperty(
                "show_toast",
                definition.toast()
        );

        display.addProperty(
                "announce_to_chat",
                definition.announce()
        );

        display.addProperty(
                "hidden",
                definition.hidden()
        );

        if (definition.parent() == null
                && definition.background() != null) {
            display.addProperty(
                    "background",
                    definition.background().toString()
            );
        }

        return display;
    }

    private JsonElement translatedComponent(Component component) {
        return Component.Serializer.toJsonTree(component);
    }

    private static ResourceLocation toMinecraftId(
            ResourceId id
    ) {
        return ResourceLocation.fromNamespaceAndPath(
                id.namespace(),
                id.path()
        );
    }
}