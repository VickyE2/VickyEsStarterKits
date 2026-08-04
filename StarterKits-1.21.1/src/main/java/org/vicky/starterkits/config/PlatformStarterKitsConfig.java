package org.vicky.starterkits.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import org.vicky.core.starterkits.config.StarterKitsConfig;
import org.vicky.core.starterkits.config.StarterKitsConfig.CommonConfig;
import org.vicky.starterkits.client.gui.KitList;
import org.vicky.starterkits.platform.NeoForgeConfigBuilder;

public class PlatformStarterKitsConfig {
    public static final ModConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;

    static {
        final Pair<CommonConfig, ModConfigSpec> specPair = new ModConfigSpec.Builder()
                .configure((it) -> StarterKitsConfig.create(new NeoForgeConfigBuilder(it)));
        COMMON_SPEC = specPair.getRight();
        COMMON = specPair.getLeft();
    }

    public static final class ClientConfig {
        public static final ModConfigSpec SPEC;

        public static final ModConfigSpec.EnumValue<KitList.SortMode> SORT_MODE;
        public static final ModConfigSpec.EnumValue<KitList.ViewMode> VIEW_MODE;
        public static final ModConfigSpec.BooleanValue SHOW_COOLDOWNS;

        static {
            ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

            builder.push("gui");

            SORT_MODE = builder
                    .comment("Default kit sort mode")
                    .defineEnum("sortMode", KitList.SortMode.NAME_ASC);

            VIEW_MODE = builder
                    .comment("Default kit view mode")
                    .defineEnum("viewMode", KitList.ViewMode.COMPACT);

            SHOW_COOLDOWNS = builder
                    .define("showCooldowns", true);

            builder.pop();

            SPEC = builder.build();
        }
    }
}
