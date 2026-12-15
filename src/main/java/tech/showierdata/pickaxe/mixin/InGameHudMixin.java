package tech.showierdata.pickaxe.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.showierdata.pickaxe.Pickaxe;


@Mixin(Hud.class)
public abstract class InGameHudMixin {


    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void modifyHungerLoop(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
        if (Pickaxe.getInstance().isInPickaxe()) ci.cancel();
    }

    @Inject(method = "extractAirBubbles", at = @At(value = "HEAD"), cancellable = true)
    private void modifyAirBar(GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight, CallbackInfo ci) {
        if (Pickaxe.getInstance().isInPickaxe()) ci.cancel();
    }

    @Inject(method = "extractVehicleHealth", at = @At(value = "HEAD"), cancellable = true)
    private void modifyMountBar(GuiGraphicsExtractor c, CallbackInfo ci) {
        if (Pickaxe.getInstance().isInPickaxe()) ci.cancel();
    }

    @Inject(method = "extractSlot", at = @At("TAIL"))
    private void renderHotbarIcons(GuiGraphicsExtractor context, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack stack, int seed, CallbackInfo ci) {
        Pickaxe.getInstance().renderHotbarIcons(context, x, y, stack);
    }

    @Redirect(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "FIELD",
            target = "net/minecraft/client/player/LocalPlayer.experienceLevel:I",
            ordinal = 0
        )
    )
    int displayWithZero(LocalPlayer clientPlayerEntity) {
        if (!Pickaxe.getInstance().isInPickaxe()) return clientPlayerEntity.experienceLevel;
        return 1;
    }
}
