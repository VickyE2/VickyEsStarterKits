package org.vicky.starterkits.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import org.vicky.core.starterkits.config.StarterKitsConfig;
import org.vicky.core.starterkits.config.StarterKitsConfig.CommonConfig;
import org.vicky.starterkits.client.gui.KitList;
import org.vicky.starterkits.platform.ForgeConfigBuilder;

public class PlatformStarterKitsConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;

    static {
        final Pair<CommonConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder()
                .configure((it) -> StarterKitsConfig.create(new ForgeConfigBuilder(it)));
        COMMON_SPEC = specPair.getRight();
        COMMON = specPair.getLeft();
    }

    public static final class ClientConfig {
        public static final ForgeConfigSpec SPEC;

        public static final ForgeConfigSpec.EnumValue<KitList.SortMode> SORT_MODE;
        public static final ForgeConfigSpec.EnumValue<KitList.ViewMode> VIEW_MODE;
        public static final ForgeConfigSpec.BooleanValue SHOW_COOLDOWNS;

        static {
            ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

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
