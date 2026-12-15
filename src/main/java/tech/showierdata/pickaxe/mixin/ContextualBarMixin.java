package tech.showierdata.pickaxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.minecraft.client.gui.contextualbar.ContextualBar;
import tech.showierdata.pickaxe.Pickaxe;
import tech.showierdata.pickaxe.config.Options;

@Mixin(ContextualBar.class)
public interface ContextualBarMixin {
    
    @ModifyArg(
        method = "extractExperienceLevel",
        at = @At(
            value = "INVOKE", 
            target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"
        ),
        index = 1
    )
    private static Object[] changeLevelString(Object[] prev) {
        if (!Pickaxe.getInstance().isInPickaxe()) return prev;
        if (prev[0].equals(0)) prev[0] = "";
        prev[0] = switch (Options.getInstance().XPBarType) {
            case Suit_Charge -> "⚡" + prev[0];
            case Radiation -> "☢" + prev[0];
            //return "◌" + prev[0]; // I dunno if I want it
            default -> prev[0];
        };
        return prev;
    }
    
    @ModifyConstant(method = "extractExperienceLevel", constant = @Constant(intValue = -8323296))
    private static int changeLevelColor(int prev) {
        if (!Pickaxe.getInstance().isInPickaxe()) return prev;
        return switch (Options.getInstance().XPBarType) {
            case O2 -> 0xFF33CCFF;
            case Depth -> {
                if (Pickaxe.getInstance().rel_spawn.y < -30) yield 0xFFCC33FF;
                yield 0xFFFF0000;
            }
            case Suit_Charge -> 0xFFFFCC00;
            default -> prev;
        };
    }
}
