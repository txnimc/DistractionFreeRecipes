package toni.distractionfreerecipes.mixin.jei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.distractionfreerecipes.compat.jei.JeiCompat;

/** JEI can hide its list while the search is empty (a client setting, off by default): this mod answers "yes" for it. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "mezz.jei.gui.overlay.IngredientListOverlayController", remap = false)
public class JeiControllerMixin {
    @Inject(method = "isListHiddenWhenNotSearching", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void distraction_free_recipes$hide(CallbackInfoReturnable<Boolean> cir) {
        if (JeiCompat.hidden()) cir.setReturnValue(true);
    }
}
