package tech.showierdata.pickaxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import tech.showierdata.pickaxe.Pickaxe;
import tech.showierdata.pickaxe.config.Options;

@Mixin(ExperienceBar.class)
public class ExperienceBarMixin{

    @WrapOperation(method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        ),
        allow = 1)
    void swapIcons(GuiGraphicsExtractor context, RenderPipeline pipeline, Identifier ICONS, int x, int y, int width, int height, Operation<Void> original) {
        if (!Pickaxe.getInstance().isInPickaxe()) {
            original.call(context, pipeline, ICONS, x, y, width, height);
            return;
        }
        renderNewExperienceBar(context, x, y, width, true);
    }

    @WrapOperation(method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
        ),
        allow = 1)
    void swapIcons(GuiGraphicsExtractor context, RenderPipeline pipeline, Identifier ICONS, int spriteWidth, int SpriteHeight, int u, int v, int x, int y, int width, int height, Operation<Void> original) {
        if (!Pickaxe.getInstance().isInPickaxe()) {
            original.call(context, pipeline, ICONS, spriteWidth, SpriteHeight, u, v, x, y, width, height);
            return;
        }
        renderNewExperienceBar(context, x, y, width, false);
    }

    @Unique
    void renderNewExperienceBar(GuiGraphicsExtractor context, int x, int y, int width, boolean isBG) {
        int v = (isBG)? 0 : 5;
        v += switch (Options.getInstance().XPBarType) {
            case Radiation -> 0;
            case Depth -> (Pickaxe.getInstance().rel_spawn.y > -30)? 20 : 30;
            case Suit_Charge -> 40;
            case O2 -> 10;
            default -> 0;
        };
        context.blit(RenderPipelines.GUI_TEXTURED, Pickaxe.COLORS, x, y, 0, v, width, 5, 182, 50);
    }
}
