package toni.distractionfreerecipes.mixin.jei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.distractionfreerecipes.compat.jei.JeiCompat;

/** Draws the hint and the toggle button over JEI's ingredient list overlay. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "mezz.jei.gui.overlay.IngredientListOverlay", remap = false)
public class JeiOverlayMixin {
    @Inject(method = "drawForeground", at = @At("TAIL"), require = 0, remap = false)
    private void distraction_free_recipes$draw(Minecraft minecraft, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        JeiCompat.draw(this, graphics);
    }
}
