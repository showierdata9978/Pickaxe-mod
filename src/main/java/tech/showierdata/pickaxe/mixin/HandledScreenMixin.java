package tech.showierdata.pickaxe.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.showierdata.pickaxe.Pickaxe;


@Mixin(AbstractContainerScreen.class)
public class HandledScreenMixin {

    @Inject(method = "extractFloatingItem", at = @At("TAIL"))
    private void drawItem(GuiGraphicsExtractor graphics, ItemStack carried, int x, int y, String itemCount, CallbackInfo ci) {
       Pickaxe.getInstance().renderHotbarIcons(graphics, x, y, carried);
    }

    @Inject(method = "extractSlot", at = @At("TAIL"))
    private void drawSlot(GuiGraphicsExtractor context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        ItemStack stack = slot.getItem();
        int x = slot.x;
        int y = slot.y;
        Pickaxe.getInstance().renderHotbarIcons(context, x, y, stack);
    }
}