package com.github.auri_f5bde6.home_teleporter.mixin;

import com.github.auri_f5bde6.home_teleporter.ItemTags;
import com.github.auri_f5bde6.home_teleporter.items.TeleporterItem;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseCooldown;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class ItemStacksMixin {
    @WrapWithCondition(method = "applyAfterUseComponentSideEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/UseCooldown;apply(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private boolean dontOverrideMyCooldown(UseCooldown instance, ItemStack stack, LivingEntity user) {
        return !stack.is(ItemTags.TELEPORTER);
    }
}
