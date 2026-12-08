package toni.distractionfreerecipes.mixin.emi;

//? if >=1.21 <26.1 {
/*import dev.emi.emi.screen.widget.EmiSearchWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import toni.distractionfreerecipes.DfrConfig;

// The "lowerOpacity" setting on 1.21.1: EMI's search field (a vanilla text box) gets a faint background.
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(EditBox.class)
public class EmiSearchBoxMixin {
    @Redirect(method = "renderWidget", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"))
    private void distraction_free_recipes$background(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int w, int h) {
        if ((Object) this instanceof EmiSearchWidget && DfrConfig.lowerOpacity) {
            graphics.fill(x, y, x + w, y + h, 0x46000000);
            graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x46000000);
            return;
        }
        graphics.blitSprite(sprite, x, y, w, h);
    }
}
*///?} else {
// only for EMI on 1.21.1
final class EmiSearchBoxMixin {
}
//?}
