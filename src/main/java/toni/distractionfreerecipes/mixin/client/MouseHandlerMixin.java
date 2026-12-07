package toni.distractionfreerecipes.mixin.client;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.distractionfreerecipes.RecipePanel;

/** A left click on the "Show Recipes" / "Hide Recipes" button, before the screen (or the recipe viewer) sees it. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    //? if >=26.1 {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void distraction_free_recipes$click(long window, net.minecraft.client.input.MouseButtonInfo button, int action, CallbackInfo ci) {
        if (action == 1 && button.button() == 0 && RecipePanel.click()) ci.cancel();
    }
    //?} else {
    /*@Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void distraction_free_recipes$click(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1 && button == 0 && RecipePanel.click()) ci.cancel();
    }
    *///?}
}
