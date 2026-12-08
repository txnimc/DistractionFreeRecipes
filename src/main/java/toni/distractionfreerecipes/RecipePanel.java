package toni.distractionfreerecipes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.language.I18n;

/**
 * What every recipe viewer shares: the rule ("hide the list while the search is empty"), the hint and the toggle
 * button drawn where the list would be, and the click on that button. Each viewer's hook (compat/, mixin/) reports
 * where its list is every frame through {@link #draw}; the click comes from vanilla's mouse handler, so it works the
 * same for every viewer.
 */
public final class RecipePanel {
    /** What the last {@link #draw} showed. */
    public enum State { NONE, HINT, HIDE_BUTTON }

    private static final int TEXT = 0x80C8C8C8;
    private static final int BUTTON = 0x32000000;
    private static final long FRESH_NANOS = 250_000_000L;

    private static int x, y, width, height;
    private static State state = State.NONE;
    private static long drawnAt;
    private static Runnable afterToggle;
    private static String viewer = "none";

    private RecipePanel() {
    }

    /** The list is hidden now: the mod is on and nothing is typed in the viewer's search field. */
    public static boolean hides(boolean searchEmpty) {
        return DfrConfig.enabled && searchEmpty;
    }

    /** Called by the viewer's hook every frame its overlay is drawn, with the area of its item list. */
    public static void draw(String viewerName, GuiGraphicsExtractor graphics, int px, int py, int pw, int ph,
                            boolean searchEmpty, Runnable afterToggleAction) {
        x = px;
        y = py;
        width = pw;
        height = ph;
        viewer = viewerName;
        afterToggle = afterToggleAction;
        drawnAt = System.nanoTime();
        if (pw <= 0 || ph <= 0) {
            state = State.NONE;
            return;
        }
        Font font = Minecraft.getInstance().font;
        if (!DfrConfig.enabled) {
            state = State.HIDE_BUTTON;
            if (DfrConfig.showToggleButton) button(graphics, font, hideBounds(), I18n.get("distraction_free_recipes.hide"));
            return;
        }
        if (!searchEmpty) {
            state = State.NONE;
            return;
        }
        state = State.HINT;
        int[] show = showBounds();
        if (DfrConfig.showText) {
            String hint = I18n.get("distraction_free_recipes.hint");
            // centred in the list's area, but kept on screen when the area is narrower than the text
            int hintWidth = font.width(hint);
            int hintX = Math.max(2, Math.min(x + (width - hintWidth) / 2, graphics.guiWidth() - hintWidth - 2));
            graphics.text(font, hint, hintX, show[1] - 20, TEXT, false);
        }
        if (DfrConfig.showToggleButton) button(graphics, font, show, I18n.get("distraction_free_recipes.show"));
    }

    private static void button(GuiGraphicsExtractor graphics, Font font, int[] b, String label) {
        graphics.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], BUTTON);
        graphics.text(font, label, b[0] + (b[2] - font.width(label)) / 2, b[1] + 4, TEXT, false);
    }

    /** x, y, width, height of "Show Recipes": in the middle of the hidden list. */
    public static int[] showBounds() {
        int center = x + width / 2;
        int w = Math.min(100, (int) (width * 0.5f));
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        return new int[] {center - Math.min(50, (int) (width * 0.25f)), screenHeight / 2 + 20, w, 15};
    }

    /** x, y, width, height of "Hide Recipes": above the list, beside its top left corner. */
    public static int[] hideBounds() {
        int center = x + width / 2;
        int w = Math.min(100, (int) (width * 0.5f));
        int offset = Math.max(0, (int) (width * 0.5f) - 100);
        return new int[] {center - width - 5 + offset, 8, w, 15};
    }

    /** The viewer's overlay was drawn a moment ago, so the hint or button is on screen. */
    public static boolean fresh() {
        return System.nanoTime() - drawnAt < FRESH_NANOS;
    }

    public static State state() {
        return fresh() ? state : State.NONE;
    }

    public static String viewer() {
        return viewer;
    }

    /** The bounds of the button that is on screen now, or null. */
    public static int[] buttonBounds() {
        if (!DfrConfig.showToggleButton) return null;
        State now = state();
        return now == State.HINT ? showBounds() : now == State.HIDE_BUTTON ? hideBounds() : null;
    }

    /** A left click at the mouse position: true when it hit the toggle button (the click is then used up). */
    public static boolean click() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() == null || buttonBounds() == null) return false;
        var window = minecraft.getWindow();
        if (window.getScreenWidth() <= 0 || window.getScreenHeight() <= 0) return false;
        //? if >=26.4 {
        double mx = minecraft.mouseHandler.getScaledXPos(window);
        double my = minecraft.mouseHandler.getScaledYPos(window);
        //?} else {
        /*double mx = minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
        double my = minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
        *///?}
        return clickAt((int) mx, (int) my);
    }

    public static boolean clickAt(int mx, int my) {
        int[] b = buttonBounds();
        if (b == null || mx < b[0] || my < b[1] || mx >= b[0] + b[2] || my >= b[1] + b[3]) return false;
        toggle();
        return true;
    }

    public static void toggle() {
        DfrConfig.enabled = !DfrConfig.enabled;
        DfrConfig.save();
        Runnable after = afterToggle;
        if (after != null) {
            try {
                after.run();
            } catch (RuntimeException | LinkageError e) {
                DistractionFreeRecipes.LOG.warn("The recipe viewer could not be refreshed after the toggle", e);
            }
        }
    }
}
