package tech.showierdata.pickaxe.mixin;

import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.showierdata.pickaxe.Constants;
import tech.showierdata.pickaxe.config.Options;
import tech.showierdata.pickaxe.config.POI;

@Mixin(AvatarRenderer.class)
public class OtherClientPlayerEntityMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private <AvatarlikeEntity extends Avatar & ClientAvatarEntity> void pickaxe$render(@NotNull AvatarlikeEntity entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        if (!Options.getInstance().enable_poi) return;

        if (entity.isLocalInstanceAuthoritative()) {
            return;
        }

        Vec3 pos = new Vec3(entity.getX(), entity.getY(), entity.getZ()).subtract(Constants.Spawn);


        for (POI j : Options.getInstance().pois) {
            if (pos.closerThan(j.getPosition(), 5)) {
                ci.cancel();
                return;
            }
        }

    }
}
