package toni.distractionfreerecipes.mixin.emi;

//? if <26.1 {
/*import dev.emi.emi.config.SidebarType;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.distractionfreerecipes.RecipePanel;

// EMI's index sidebar: not visible, and not drawn, while the search is empty; the hint is drawn in its place.
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "dev.emi.emi.screen.EmiScreenManager$SidebarPanel", remap = false)
public class EmiSidebarMixin {
    private static boolean distraction_free_recipes$searchEmpty() {
        return EmiScreenManager.search == null || EmiScreenManager.search.getValue().isEmpty();
    }

    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void distraction_free_recipes$visible(CallbackInfoReturnable<Boolean> cir) {
        EmiScreenManager.SidebarPanel panel = (EmiScreenManager.SidebarPanel) (Object) this;
        if (panel.getType() == SidebarType.INDEX && RecipePanel.hides(distraction_free_recipes$searchEmpty())) cir.setReturnValue(false);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void distraction_free_recipes$render(EmiDrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        EmiScreenManager.SidebarPanel panel = (EmiScreenManager.SidebarPanel) (Object) this;
        if (panel.getType() != SidebarType.INDEX || panel.space == null) return;
        boolean empty = distraction_free_recipes$searchEmpty();
        RecipePanel.draw("emi", context.raw(), panel.space.tx, panel.space.ty, panel.space.tw * 18, panel.space.th * 18, empty, null);
        if (RecipePanel.hides(empty)) ci.cancel();
    }
}
*///?} else {
// EMI has no release for this Minecraft version
final class EmiSidebarMixin {
}
//?}
