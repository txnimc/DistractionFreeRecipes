package toni.distractionfreerecipes.mixin.rei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.distractionfreerecipes.compat.rei.ReiCompat;

/** Draws the hint and the toggle button over REI's overlay. On 26.x REI draws with its own subclass of the vanilla graphics. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl", remap = false)
public class ReiOverlayMixin {
    //? if >=26.1 {
    @Inject(method = "renderWidgets", at = @At("TAIL"), require = 0, remap = false)
    private void distraction_free_recipes$draw(me.shedaniel.rei.api.client.gui.compat.GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ReiCompat.draw(graphics);
    }
    //?} else {
    /*@Inject(method = "renderWidgets", at = @At("TAIL"), require = 0, remap = false)
    private void distraction_free_recipes$draw(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ReiCompat.draw(graphics);
    }
    *///?}
}
