package net.hyper.silliestlib.content.item;

import net.minecraft.client.model.HumanoidModel;

public interface ArmPoseOverrideItem {
    HumanoidModel.ArmPose armPose();

    boolean applyInOffhand();
}
