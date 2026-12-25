package com.bowboost.detect;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

public final class BowDetector {
    private BowDetector() {}

    /** The held bow (main hand first), or an empty stack. */
    public static ItemStack heldBow(LocalPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof BowItem) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasArrows(LocalPlayer player, ItemStack bow) {
        return player.hasInfiniteMaterials() || !player.getProjectile(bow).isEmpty();
    }

    public static boolean isDrawing(LocalPlayer player) {
        return player.isUsingItem() && player.getUseItem().getItem() instanceof BowItem;
    }
}
