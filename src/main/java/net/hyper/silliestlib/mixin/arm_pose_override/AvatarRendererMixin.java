package net.hyper.silliestlib.mixin.arm_pose_override;

import net.hyper.silliestlib.content.item.ArmPoseOverrideItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;", at = @At("TAIL"), cancellable = true)
    private static void silliestLib$overrideArmPose(Avatar avatar, ItemStack itemInHand, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
        if (avatar.getOffhandItem().getItem() instanceof ArmPoseOverrideItem armPoseOverrideItem && armPoseOverrideItem.applyInOffhand()) {
            cir.setReturnValue(armPoseOverrideItem.armPose());
        } else if (avatar.getMainHandItem().getItem() instanceof ArmPoseOverrideItem armPoseOverrideItem) {
            cir.setReturnValue(armPoseOverrideItem.armPose());
        }
    }
}
