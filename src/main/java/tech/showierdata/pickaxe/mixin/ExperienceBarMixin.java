package tech.showierdata.pickaxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import tech.showierdata.pickaxe.IExperienceBarMixin;
import tech.showierdata.pickaxe.Pickaxe;
import tech.showierdata.pickaxe.config.Options;

@Mixin(ExperienceBar.class)
public class ExperienceBarMixin implements IExperienceBarMixin {

    @Redirect(method = "extractBackground",
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/player/LocalPlayer;getNextLevelExperience ()I")
        ),
        at = @At(
            value = "INVOKE",
            target = "net/minecraft/client/gui/GuiGraphicsExtractor.blitSprite:(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        ),
        allow = 1)
    void swapIcons(GuiGraphicsExtractor context, Identifier ICONS, int x, int y, int width, int height) {
        if (!Pickaxe.getInstance().isInPickaxe()) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, ICONS, x, y, width, height);
            return;
        }
        renderNewExperienceBar(context, x, y, width, true);
    }

    @Redirect(method = "extractHotbarAndDecorations",
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/player/LocalPlayer;getNextLevelExperience ()I")
        ),
        at = @At(
            value = "INVOKE",
            target = "net/minecraft/client/gui/GuiGraphicsExtractor.blitSprite:(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
        ),
        allow = 1)
    void swapIcons(GuiGraphicsExtractor context, Identifier ICONS, int i, int j, int k, int l, int x, int y, int width, int height) {
        if (!Pickaxe.getInstance().isInPickaxe()) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, ICONS, i, j, k, l, x, y, width, height);
            return;
        }
        renderNewExperienceBar(context, x, y, width, false);
    }

    @Unique
    void renderNewExperienceBar(GuiGraphicsExtractor context, int x, int y, int width, boolean isBG) {
        int v = (isBG)? 0 : 5;
        switch (Options.getInstance().XPBarType) {
            case Radiation:
                break; // This is the default
            case Depth:
                v += 20;
                if (Pickaxe.getInstance().rel_spawn.y > -30) v += 10;
                break;
            case Suit_Charge:
                v += 40;
                break;
            case O2:
                v += 10;
                break;
        }
        context.blit(Pickaxe.COLORS, x, y, 0, v, width, 5, 182, 50);
    }
    
    @SuppressWarnings("InvalidInjectorMethodSignature")
    @ModifyArg(
        method = "extractExperienceLevel",
        at = @At(
            value = "INVOKE", 
            target = "net/minecraft/network/chat/Component.translatable:(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"
        ),
        index = 1
    )
    private static Object changeLevelString(Object prev) {
        if (!Pickaxe.getInstance().isInPickaxe()) return prev;
        if (prev.equals(0)) prev = "";
        return switch (Options.getInstance().XPBarType) {
            case Suit_Charge -> "⚡" + prev;
            case Radiation -> "☢" + prev;
            //return "◌" + prev; // I dunno if I want it
            default -> prev;
        };
    }
    
    @ModifyConstant(method = "extractExperienceLevel", constant = @Constant(intValue = -8323296))
    private static int changeLevelColor(int prev) {
        if (!Pickaxe.getInstance().isInPickaxe()) return prev;
        return switch (Options.getInstance().XPBarType) {
            case O2 -> 0x33CCFF;
            case Depth -> {
                if (Pickaxe.getInstance().rel_spawn.y < -30) yield 0xCC33FF;
                yield 0xFF0000;
            }
            case Suit_Charge -> 0xFFCC00;
            default -> prev;
        };
    }
}
