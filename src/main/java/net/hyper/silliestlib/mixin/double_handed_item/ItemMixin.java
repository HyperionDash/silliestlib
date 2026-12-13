package net.hyper.silliestlib.mixin.double_handed_item;

import net.hyper.silliestlib.content.item.DoubleHandedItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.class)
public class ItemMixin {
    @Inject(method = "onUseTick", at = @At(value = "HEAD"))
    private void silliestLib$letGoOfItem(Level level, LivingEntity livingEntity, ItemStack itemStack, int ticksRemaining, CallbackInfo ci) {
        if (livingEntity.getMainHandItem().getItem() instanceof DoubleHandedItem && livingEntity.isUsingItem()) {
            livingEntity.stopUsingItem();
        }
    }
}
