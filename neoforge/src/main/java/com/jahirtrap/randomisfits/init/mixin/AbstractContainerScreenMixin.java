package com.jahirtrap.randomisfits.init.mixin;

import com.jahirtrap.randomisfits.init.ModConfig;
import com.jahirtrap.randomisfits.item.CraftingPlateItem;
import com.jahirtrap.randomisfits.item.EnderBagItem;
import com.jahirtrap.randomisfits.network.message.MessageOpenMenu;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    protected abstract SlotWidget getHoveredSlot();

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    public void mouseClicked(MouseButtonEvent buttonEvent, boolean bl, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget slotWidget = getHoveredSlot();
        if (ModConfig.rightClickSlotOpenMenu && buttonEvent.isRightMouse() && slotWidget != null && slotWidget.slot().container instanceof Inventory) {
            int menu = 0;
            Item item = slotWidget.slot().getItem().getItem();
            if (item instanceof EnderBagItem) menu = 1;
            else if (item instanceof CraftingPlateItem) menu = 2;

            if (menu != 0) {
                ClientPacketDistributor.sendToServer(new MessageOpenMenu(menu));
                cir.setReturnValue(true);
            }
        }
    }
}
