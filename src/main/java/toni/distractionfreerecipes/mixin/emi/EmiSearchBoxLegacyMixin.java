package toni.distractionfreerecipes.mixin.emi;

//? if <1.21 {
/*import dev.emi.emi.screen.widget.EmiSearchWidget;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import toni.distractionfreerecipes.DfrConfig;

// The "lowerOpacity" setting on 1.20.1: EMI's search field (a vanilla text box) gets a faint background.
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(EditBox.class)
public class EmiSearchBoxLegacyMixin {
    @ModifyArg(method = "renderWidget", require = 0, index = 4, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private int distraction_free_recipes$background(int color) {
        return (Object) this instanceof EmiSearchWidget && DfrConfig.lowerOpacity ? 0x37000000 : color;
    }
}
*///?} else {
// only for EMI on 1.20.1
final class EmiSearchBoxLegacyMixin {
}
//?}
