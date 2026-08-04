package org.vicky.starterkits.logic;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    public static final Supplier<AttachmentType<NeoForgeClaimedKitsStorage>> CLAIMED_KITS_PROVIDER = ATTACHMENT_TYPES.register(
            "claimed_kits", () -> AttachmentType.serializable(NeoForgeClaimedKitsStorage::new)
                    .copyOnDeath() // Keeps data when the player dies/respawns
                    .build()
    );
}