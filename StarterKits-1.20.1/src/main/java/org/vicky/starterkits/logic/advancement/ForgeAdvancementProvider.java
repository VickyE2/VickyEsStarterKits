package org.vicky.starterkits.logic.advancement;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementDefinition;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.starterkits.platform.ForgeHacks;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class ForgeAdvancementProvider
        implements DataProvider {

    private final PackOutput output;
    private final ForgeAdvancementRegistrar registrar;

    public ForgeAdvancementProvider(
            PackOutput output,
            ForgeAdvancementRegistrar registrar
    ) {
        this.output = output;
        this.registrar = registrar;
    }

    @Override
    public @NonNull CompletableFuture<?> run(
            @NonNull CachedOutput cachedOutput
    ) {
        PackOutput.PathProvider pathProvider =
                output.createPathProvider(
                        PackOutput.Target.DATA_PACK,
                        "advancements"
                );

        List<CompletableFuture<?>> writes = new ArrayList<>();

        for (PlatformAdvancementDefinition definition
                : registrar.definitions()) {

            JsonObject json = serialize(definition);

            net.minecraft.resources.ResourceLocation id =
                    toMinecraftId(definition.id());

            writes.add(
                    DataProvider.saveStable(
                            cachedOutput,
                            json,
                            pathProvider.json(id)
                    )
            );
        }

        return CompletableFuture.allOf(
                writes.toArray(CompletableFuture[]::new)
        );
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