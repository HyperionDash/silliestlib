package net.hyper.silliestlib.reference.tag;

import net.hyper.silliestlib.SilliestLib;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public interface SilliestLibItemTags {
    TagKey<Item> CAN_SWEEP_ATTACK = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SilliestLib.MOD_ID, "can_sweep_attack"));
}
