package org.hp.target_dummy_dependency_fix.compat.platform;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class ForgeHelper {
    private ForgeHelper() {
    }

    public static boolean canEquipItem(LivingEntity entity, ItemStack stack, EquipmentSlot slot) {
        return stack.getItem().canEquip(stack, slot, entity);
    }
}
