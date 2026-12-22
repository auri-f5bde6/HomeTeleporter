package com.github.auri_f5bde6.home_teleporter;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Unique;

public interface ItemCooldownDuck {
    @Unique
    @org.jetbrains.annotations.Nullable Integer home_teleporter$getEndTime(final Identifier cooldownGroup);
    @Unique
    @Nullable
    Integer home_teleporter$getEndTime(final ItemStack item);
}
