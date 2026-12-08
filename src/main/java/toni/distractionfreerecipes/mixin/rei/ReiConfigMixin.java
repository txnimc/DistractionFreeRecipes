package toni.distractionfreerecipes.mixin.rei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.distractionfreerecipes.DfrConfig;

/** REI can hide its entry panel while the search is empty (a setting, off by default): this mod answers "yes" for it. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "me.shedaniel.rei.impl.client.config.ConfigObjectImpl", remap = false)
public class ReiConfigMixin {
    @Inject(method = "isHidingEntryPanelIfIdle", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void distraction_free_recipes$hide(CallbackInfoReturnable<Boolean> cir) {
        if (DfrConfig.enabled) cir.setReturnValue(true);
    }
}
