package org.vicky.starterkits.logic;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClaimedKitsProvider implements ICapabilitySerializable<CompoundTag> {
    public static final Capability<ForgeClaimedKitsStorage> CLAIMED_KITS_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
    });

    private final ForgeClaimedKitsStorage backend = new ForgeClaimedKitsStorage();
    private final LazyOptional<ForgeClaimedKitsStorage> optional = LazyOptional.of(() -> backend);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == CLAIMED_KITS_CAPABILITY ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return backend.saveNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        backend.loadNBT(nbt);
    }
}
