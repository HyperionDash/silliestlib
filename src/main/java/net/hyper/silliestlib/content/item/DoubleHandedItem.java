package net.hyper.silliestlib.content.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public interface DoubleHandedItem {
    InteractionResult overrideUse(Level level, Player player, InteractionHand hand);

    InteractionResult overrideUseOn(UseOnContext context);

    InteractionResult overrideInteractLivingEntity(ItemStack itemStack, Player player, LivingEntity target, InteractionHand type);

    InteractionResult overrideInteract(Player player, InteractionHand hand, Vec3 location);
}
