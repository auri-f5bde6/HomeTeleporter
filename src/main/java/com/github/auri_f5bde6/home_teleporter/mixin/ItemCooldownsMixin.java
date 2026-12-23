package com.github.auri_f5bde6.home_teleporter.mixin;

import com.github.auri_f5bde6.home_teleporter.HomeTeleporterItems;
import com.github.auri_f5bde6.home_teleporter.ItemTags;
import com.github.auri_f5bde6.home_teleporter.items.TeleporterItem;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.github.auri_f5bde6.home_teleporter.ItemCooldownDuck;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Map;

@Mixin(ItemCooldowns.class)
public abstract class ItemCooldownsMixin implements ItemCooldownDuck {
    @Shadow
    @Final
    private Map<Identifier, ItemCooldowns.CooldownInstance> cooldowns;

    @Shadow
    public abstract Identifier getCooldownGroup(ItemStack item);

    @Shadow
    private int tickCount;

    @Unique
    @Nullable
    public Integer home_teleporter$getEndTime(final Identifier cooldownGroup) {
        final var c = cooldowns.get(cooldownGroup);
        if (c == null) {
            return null;
        }
        return c.endTime();
    }

    @Unique
    @Nullable
    public Integer home_teleporter$getEndTime(final ItemStack item) {
        return home_teleporter$getEndTime(this.getCooldownGroup(item));
    }
}
