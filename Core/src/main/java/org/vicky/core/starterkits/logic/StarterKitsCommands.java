package org.vicky.core.starterkits.logic;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.init.DefaultInits;
import org.vicky.core.starterkits.logic.command.PlatformArgumentBuilder;
import org.vicky.core.starterkits.logic.command.PlatformCommandDispatcher;
import org.vicky.core.starterkits.network.packets.KitListPacket;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.ArrayList;

import static org.vicky.core.starterkits.PlatformStarterKits.getInstance;

public class StarterKitsCommands {
    @SuppressWarnings("unchecked")
    public static void register(PlatformCommandDispatcher dispatcher) {
        dispatcher.register(
                literal("starterkits")
                        .then(literal("reload")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> {
                                    PlatformStarterKits.getInstance().getKitManager().reloadKitsFromConfigFolder();

                                    var kits = getInstance().getKitManager().getAllKits();
                                    PlatformStarterKits.getInstance().network().sendToAll(new KitListPacket(new ArrayList<>(kits)));

                                    ctx.sendSuccess(ComponentUtil.createTranslated("translations.commands.messages.reloaded"));
                                    return 1;
                                })
                        )
                        .then(literal("list")
                                .executes(ctx -> {
                                    var kits = PlatformStarterKits.getInstance().getKitManager().getAllKits();
                                    StringBuilder builder = new StringBuilder();
                                    for (var kit : kits) {
                                        builder.append("\nKit: ").append(kit.name)
                                                .append("\nDescription: ").append(kit.description)
                                                .append("\nChance in weight (1 is lowest): ").append(kit.weight)
                                                .append("\nItems: ");
                                        if (kit.items.isEmpty()) builder.append("\n  none");
                                        for (var item : kit.items) {
                                            builder.append("\n  ").append(PlainTextComponentSerializer.plainText().serialize(ComponentUtil.createTranslated(item.item())));
                                        }
                                        builder.append("\nSlotables: ");
                                        if (kit.slotables.isEmpty()) builder.append("\n  none");
                                        for (var slota : kit.slotables) {
                                            builder.append("\n  ").append(PlainTextComponentSerializer.plainText().serialize(ComponentUtil.createTranslated(slota.item.item())));
                                        }
                                        builder.append("\nPermissions: ");
                                        if (kit.requiredPermissions.isEmpty()) builder.append("\n  none");
                                        for (var perm : kit.requiredPermissions) {
                                            builder.append("\n  ").append(perm);
                                        }
                                    }
                                    ctx.sendSuccess(ComponentUtil.createTranslated("translations.commands.messages.available_kits", kits.size(), builder));
                                    return 1;
                                })
                        )
                        .then(literal("get_selector")
                                .requires(source ->
                                        source.hasPermission(2) && source.isPlayer()
                                )
                                .executes(ctx -> {
                                    PlatformItemStack item = null;
                                    try {
                                        item = DefaultInits.makeKitSelectorItem(
                                                new ResourceId(PlatformStarterKits.MOD_ID, "kit_selector"),
                                                PlatformStarterKits.getInstance().getConfig().common().kitSelectorItemName.get(),
                                                PlatformStarterKits.getInstance().getConfig().common().kitSelectorItemLore.get(),
                                                PlatformStarterKits.getInstance().getConfig().common().kitMaxUsages.get()
                                        );
                                    } catch (PlatformItemFactory.InvalidItemException e) {
                                        throw new RuntimeException(e);
                                    }
                                    ctx.player().giveItem(item);
                                    return 1;
                                })
                        )
        );

    }

    @SuppressWarnings("unchecked")
    public static <S, T extends PlatformArgumentBuilder<S, T>> PlatformArgumentBuilder<S, T> literal(String name) {
        return getInstance().command().literal(name);
    }
}