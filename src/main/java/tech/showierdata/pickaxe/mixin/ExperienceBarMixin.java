package tech.showierdata.pickaxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.resources.Identifier;
import tech.showierdata.pickaxe.Pickaxe;
import tech.showierdata.pickaxe.config.Options;

@Mixin(ExperienceBar.class)
public class ExperienceBarMixin{

    @Redirect(method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        ),
        allow = 1)
    void swapIcons(GuiGraphicsExtractor context, RenderPipeline pipeline, Identifier ICONS, int x, int y, int width, int height) {
        if (!Pickaxe.getInstance().isInPickaxe()) {
            context.blitSprite(pipeline, ICONS, x, y, width, height);
            return;
        }
        renderNewExperienceBar(context, x, y, width, true);
    }

    @Redirect(method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
        ),
        allow = 1)
    void swapIcons(GuiGraphicsExtractor context, RenderPipeline pipeline, Identifier ICONS, int i, int j, int k, int l, int x, int y, int width, int height) {
        if (!Pickaxe.getInstance().isInPickaxe()) {
            context.blitSprite(pipeline, ICONS, i, j, k, l, x, y, width, height);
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
}
