package org.vicky.starterkits.init;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.platform.item.InteractionContext;
import org.vicky.core.starterkits.platform.item.PlatformItemData;
import org.vicky.starterkits.platform.NeoForgeHacks;
import org.vicky.starterkits.platform.NeoForgePlayer;

import java.util.List;

public class PlatformRegisterItem extends Item {
    private final PlatformItemData data;

    public PlatformRegisterItem(PlatformItemData data) {
        super(new Properties().stacksTo(1));
        this.data = data;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        data.action().execute(
                new NeoForgePlayer(player),
                new InteractionContext() {
                    @Override
                    public org.vicky.core.starterkits.platform.item.InteractionHand hand() {
                        return switch (hand) {
                            case MAIN_HAND -> org.vicky.core.starterkits.platform.item.InteractionHand.MAIN_HAND;
                            case OFF_HAND -> org.vicky.core.starterkits.platform.item.InteractionHand.OFF_HAND;
                        };
                    }

                    @Override
                    public boolean isClient() {
                        return level.isClientSide;
                    }
                }
        );
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    // Always render glint
    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return data.glowing();
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NonNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        data.tooltip().forEach((it) -> tooltip.add(NeoForgeHacks.component(it)));
    }
}
