package mod.azure.iseelava.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import mod.azure.iseelava.LavaConfig;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FluidRenderer.class)
public class FluidRendererMixin {
    /**
     * Wraps the color scaling call in tesselate and rewrites the alpha for lava.
     */
    @ModifyVariable(method = "tesselate", at = @At("STORE"), name = "tintColor")
    private int iseelava$modifyLavaAlpha(int tintColor, @Local(argsOnly = true) FluidState fluidState) {
        float opacity = LavaConfig.OPACITY;

        // Skip all work for fully opaque lava and for every other fluid.
        if (opacity >= 1f || !fluidState.is(Fluids.LAVA)) {
            return tintColor;
        }
        // Keeps RGB untouched to preserve vanilla lighting/color behavior.
        int alpha = Math.clamp((int) (ARGB.alpha(tintColor) * opacity), 0, 255);
        return ARGB.color(alpha, tintColor & 0xFFFFFF);
    }
}
