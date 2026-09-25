package toni.distractionfreerecipes.mixins;

#if AFTER_21_1
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.gui.input.GuiTextFieldFilter;
import mezz.jei.gui.overlay.IngredientListOverlay;
import mezz.jei.gui.overlay.ingredients.IIngredientListOverlayContents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.distractionfreerecipes.foundation.GuiHelpers;
import toni.distractionfreerecipes.foundation.JEIAccessor;
import toni.distractionfreerecipes.foundation.config.AllConfigs;

import java.util.stream.Stream;

// JEI 19.40+ moved the ingredient grid behind IIngredientListOverlayContents and split drawing into
// drawBackground / drawForeground / drawTooltips / drawOnForeground. Every call into the contents is
// gated, so the search bar, config button and lookup history keep working while the grid is hidden.
@Mixin(value = IngredientListOverlay.class #if FORGE , remap = false #endif)
public abstract class JEIIngredientListOverlayMixin implements JEIAccessor {
    @Shadow @Final private GuiTextFieldFilter searchField;
    @Shadow @Final private IIngredientListOverlayContents contents;

    @Override
    public boolean distractionFreeRecipes$isSearchEmpty() {
        return searchField.getValue().isEmpty();
    }

    @Override
    public boolean distractionFreeRecipes$isHidden() {
        return AllConfigs.client().enabled.get() && distractionFreeRecipes$isSearchEmpty();
    }

    @WrapWithCondition(method = "drawBackground", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/ingredients/IIngredientListOverlayContents;drawBackground(Lnet/minecraft/client/gui/GuiGraphics;)V"))
    private boolean distractionFreeRecipes$drawBackground(IIngredientListOverlayContents instance, GuiGraphics guiGraphics) {
        var area = contents.getBackgroundArea();
        GuiHelpers.searchBounds.setPosition(area.getX(), area.getY());
        GuiHelpers.searchBounds.setWidth(area.getWidth());
        GuiHelpers.searchBounds.setHeight(area.getHeight());
        return !distractionFreeRecipes$isHidden();
    }

    @WrapWithCondition(method = "drawForeground", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/ingredients/IIngredientListOverlayContents;drawForeground(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private boolean distractionFreeRecipes$drawForeground(IIngredientListOverlayContents instance, Minecraft minecraft, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (distractionFreeRecipes$isHidden()) {
            GuiHelpers.drawShowRecipesButton(guiGraphics);
            return false;
        }
        return true;
    }

    @Inject(method = "drawForeground", at = @At("TAIL"))
    private void distractionFreeRecipes$drawHideButton(Minecraft minecraft, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        var config = AllConfigs.client();
        if (!config.enabled.get() && config.showToggleButton.get() && ((IngredientListOverlay) (Object) this).isListDisplayed())
            GuiHelpers.drawHideRecipesButton(guiGraphics);
    }

    @WrapWithCondition(method = "drawTooltips", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/ingredients/IIngredientListOverlayContents;drawTooltips(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private boolean distractionFreeRecipes$drawTooltips(IIngredientListOverlayContents instance, Minecraft minecraft, GuiGraphics guiGraphics, int mouseX, int mouseY) {
        return !distractionFreeRecipes$isHidden();
    }

    @WrapWithCondition(method = "drawOnForeground", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/ingredients/IIngredientListOverlayContents;drawOnForeground(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private boolean distractionFreeRecipes$drawOnForeground(IIngredientListOverlayContents instance, GuiGraphics guiGraphics, int mouseX, int mouseY) {
        return !distractionFreeRecipes$isHidden();
    }

    // Hidden ingredients must not be hoverable, or R/U/bookmark keys act on invisible slots.
    @WrapOperation(
        method = {
            "getIngredientUnderMouse(DD)Ljava/util/stream/Stream;",
            "getIngredientUnderMouse()Ljava/util/Optional;",
            "getIngredientUnderMouse(Lmezz/jei/api/ingredients/IIngredientType;)Ljava/lang/Object;"
        },
        at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/ingredients/IIngredientListOverlayContents;getIngredientUnderMouse(DD)Ljava/util/stream/Stream;"),
        require = 3,
        remap = false
    )
    private Stream<?> distractionFreeRecipes$getIngredientUnderMouse(IIngredientListOverlayContents instance, double mouseX, double mouseY, Operation<Stream<?>> original) {
        return distractionFreeRecipes$isHidden() ? Stream.empty() : original.call(instance, mouseX, mouseY);
    }

    @WrapOperation(method = "getDraggableIngredientUnderMouse", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/ingredients/IIngredientListOverlayContents;getDraggableIngredientUnderMouse(DD)Ljava/util/stream/Stream;"), remap = false)
    private Stream<?> distractionFreeRecipes$getDraggableIngredientUnderMouse(IIngredientListOverlayContents instance, double mouseX, double mouseY, Operation<Stream<?>> original) {
        return distractionFreeRecipes$isHidden() ? Stream.empty() : original.call(instance, mouseX, mouseY);
    }
}
#else
import mezz.jei.gui.elements.GuiIconToggleButton;
import mezz.jei.gui.input.GuiTextFieldFilter;
import mezz.jei.gui.overlay.IngredientGridWithNavigation;
import mezz.jei.gui.overlay.IngredientListOverlay;
import mezz.jei.gui.overlay.ScreenPropertiesCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.distractionfreerecipes.foundation.JEIAccessor;
import toni.distractionfreerecipes.foundation.GuiHelpers;
import toni.distractionfreerecipes.foundation.config.AllConfigs;

@Mixin(value = IngredientListOverlay.class #if FORGE , remap = false #endif)
public class JEIIngredientListOverlayMixin implements JEIAccessor {
    @Shadow @Final private GuiTextFieldFilter searchField;
    @Shadow @Final private GuiIconToggleButton configButton;
    @Shadow @Final private ScreenPropertiesCache screenPropertiesCache;
    @Shadow @Final private IngredientGridWithNavigation contents;

    @Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/overlay/IngredientGridWithNavigation;draw(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiGraphics;IIF)V"), cancellable = true)
    public void inject$renderOverlay(Minecraft minecraft, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (GuiHelpers.searchBounds == null) {
            GuiHelpers.searchBounds = contents.getBackgroundArea().toMutable();
        } else {
            var bounds = contents.getBackgroundArea().toMutable();
            GuiHelpers.searchBounds.setPosition(bounds.getX(), bounds.getY());
            GuiHelpers.searchBounds.setHeight(bounds.getHeight());
            GuiHelpers.searchBounds.setWidth(bounds.getWidth());
        }

        if (screenPropertiesCache.hasValidScreen())
            configButton.draw(guiGraphics, mouseX, mouseY, partialTicks);

        var isEmpty = distractionFreeRecipes$isSearchEmpty();
        var enabled = AllConfigs.client().enabled.get();

        if (!enabled) {
            GuiHelpers.drawHideRecipesButton(guiGraphics);
        }
        else if (isEmpty) {
            GuiHelpers.drawShowRecipesButton(guiGraphics);
            ci.cancel();
        }
    }

    @Inject(method = "drawTooltips", at = @At(value = "HEAD"), cancellable = true)
    public void inject$renderOverlay(Minecraft minecraft, GuiGraphics guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (AllConfigs.client().enabled.get() && searchField.getValue().isEmpty())
            ci.cancel();
    }

    @Override
    public boolean distractionFreeRecipes$isSearchEmpty() {
        return searchField.getValue().isEmpty();
    }
}
#endif
