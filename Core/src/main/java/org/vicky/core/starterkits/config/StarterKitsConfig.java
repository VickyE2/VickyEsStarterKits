package org.vicky.core.starterkits.config;

import org.vicky.core.starterkits.config.platform.ConfigBuilder;
import org.vicky.core.starterkits.config.platform.ConfigValue;
import org.vicky.core.starterkits.logic.GiveSelectorMode;

import java.util.List;

public class StarterKitsConfig {

    public static CommonConfig create(ConfigBuilder builder) {
        return new CommonConfig(builder);
    }

    public static class CommonConfig {

        public final ConfigValue<String> kitSelectorItemName;
        public final ConfigValue<List<String>> kitSelectorItemLore;
        public final ConfigValue<GiveSelectorMode> giveSelectorMode;
        public final ConfigValue<Integer> kitMaxUsages;
        public final ConfigValue<Boolean> kitIsSelectable;
        public final ConfigValue<Boolean> allowRollableKits;
        public final ConfigValue<Boolean> breakKitSelector;
        public final ConfigValue<Boolean> breakSelectorOnRandomConfirm;
        public final ConfigValue<Boolean> allowInfiniteKits;
        public final ConfigValue<Boolean> autoRollOnRightClick;

        private CommonConfig(ConfigBuilder builder) {
            builder.push("General");
            giveSelectorMode = builder
                    .comment("When to give the selector: ALWAYS, ON_DEATH, ONCE, NONE")
                    .defineEnum("giveSelectorMode", GiveSelectorMode.ONCE);
            kitMaxUsages = builder
                    .comment("The number of times a player can use the kit selector to claim kits...")
                    .define("kitMaxUsages", 2);
            kitIsSelectable = builder
                    .comment("This sets weather or not to use randomised weighted selection for kits")
                    .define("kitIsSelectable", true);
            allowRollableKits = builder
                    .comment("Allow players to roll random kit even when not enforced")
                    .define("allowRollableKits", true);
            breakKitSelector = builder
                    .comment("Enables the ability of the selector item to break when usages exhausted")
                    .define("breakKitSelector", true);
            breakSelectorOnRandomConfirm = builder
                    .comment("Enables the ability of the selector item to break when a random roll is confirmed denying any other roll chances.")
                    .define("breakSelectorOnRandomConfirm", false);
            allowInfiniteKits = builder
                    .comment("Removes the capability of players claiming a kit once.")
                    .define("allowInfiniteKits", false);
            autoRollOnRightClick = builder
                    .comment("This sets weather or not the user upon right click should be automatically equipped with a random kit.")
                    .define("autoRollOnRightClick", false);
            builder.pop();
            builder.push("SelectorItem");
            kitSelectorItemName = builder
                    .comment("The name of the Selector Item when giving it to a player")
                    .define("name", "§6Starter §eKit §7Selector");
            kitSelectorItemLore = builder
                    .comment("The lore list of the Selector Item when giving it to a player")
                    .define("lore", List.of("§7Choose your path", "§aRight-click to open kit menu... How else lol"));
            builder.pop();
        }
    }
}
