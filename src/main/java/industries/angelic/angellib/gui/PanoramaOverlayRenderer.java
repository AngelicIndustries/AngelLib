package industries.angelic.angellib.gui;

import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.angellib.Config;

@SideOnly(Side.CLIENT)
public final class PanoramaOverlayRenderer {

    private static final GradientRenderer GRADIENT_RENDERER = new GradientRenderer();
    private static BooleanSupplier gradientEnabled = () -> Config.milkyPanorama;

    private PanoramaOverlayRenderer() {}

    /** Use the active menu's live gradient preference without changing the saved AngelLib setting. */
    public static void setGradientEnabledProvider(BooleanSupplier provider) {
        gradientEnabled = provider == null ? () -> Config.milkyPanorama : provider;
    }

    /**
     * Draws the vanilla title screen's white-to-black panorama gradient when enabled.
     *
     * @return {@code true} when the configured overlay was drawn
     */
    public static boolean drawMilkyPanorama(Minecraft mc) {
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        return drawMilkyPanorama(resolution.getScaledWidth(), resolution.getScaledHeight());
    }

    /**
     * Draws the vanilla title screen's white-to-black panorama gradient when enabled.
     *
     * @return {@code true} when the configured overlay was drawn
     */
    public static boolean drawMilkyPanorama(int width, int height) {
        if (!gradientEnabled.getAsBoolean()) {
            return false;
        }
        GRADIENT_RENDERER.draw(width, height);
        return true;
    }

    private static final class GradientRenderer extends Gui {

        private void draw(int width, int height) {
            drawGradientRect(0, 0, width, height, 0x80FFFFFF, 0x00FFFFFF);
            drawGradientRect(0, 0, width, height, 0x00000000, 0x80000000);
        }
    }
}
