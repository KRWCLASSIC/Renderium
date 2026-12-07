package krw.mods.renderium.debug;

import krw.mods.renderium.*;
import com.mojang.blaze3d.platform.NativeImage;
import krw.mods.renderium.widget.RenderiumButton;
import krw.mods.renderium.widget.RenderiumDropdown;
import krw.mods.renderium.widget.RenderiumSlider;
import krw.mods.renderium.widget.RenderiumTextBox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Pure Renderium visual showcase & debug screen.
 * Notice: ZERO preprocessor directives (#if) — runs identically from 1.16.5 through 26.3+!
 */
public class RenderiumTestScreen extends RenderiumScreen {
    private RenderiumId quadTex;
    private RenderiumId hsvTex;
    private RenderiumId hueTex;

    public int clickCount = 0;
    public int keyCount = 0;
    public int charCount = 0;
    public double scrollSum = 0.0;
    public String typedBuffer = "";
    public boolean forceTooltip = false;

    // Deterministic card coordinates (also readable by external test harnesses)
    public int scissorX, scissorY, scissorW = 60, scissorH = 36;
    public int layerX, layerY, layerSize = 36;
    public int textX, textY;
    public int dynX, dynY, dynW = 56, dynH = 36;

    // Phase 2 showcase coordinates (GUI-scaled; valid after the first render)
    public int circleX, circleY, circleR = 8;                 // circle center + radius
    public int roundedX, roundedY, roundedW = 40, roundedH = 16, roundedRadius = 6;
    public static final int CIRCLE_COLOR = 0xFF22C55E;
    public static final int ROUNDED_COLOR = 0xFF3060F0;

    public int buttonPresses = 0;
    public final RenderiumButton widgetButton;
    public final RenderiumSlider widgetSlider;
    public final RenderiumTextBox widgetTextBox;

    // Phase 3 showcase: RGBA DynamicHandle transparency test (3 vertical bands of 20x24 over a bright blue backing)
    public int alphaX, alphaY, alphaW = 60, alphaH = 24;
    public static final int ALPHA_BACKING = 0xFF0040E0;
    private RenderiumTexture.DynamicHandle alphaHandle;
    public final RenderiumDropdown<String> widgetDropdown;
    public String dropdownSelected = null;
    private static final String WRAP_TEXT = "Renderium wraps long text across several lines automatically.";

    public RenderiumTestScreen() {
        super("Renderium Visual Benchmark");
        widgetButton = new RenderiumButton(0, 0, 52, 16, "Press", () -> buttonPresses++);
        widgetSlider = new RenderiumSlider(0, 0, 80, 16, "Val", 0.0, 1.0, 0.5, null);
        widgetTextBox = new RenderiumTextBox(0, 0, 80, 16, "Type...", null);
        widgetDropdown = new RenderiumDropdown<String>(0, 0, 80, 14, Arrays.asList("Option A", "Option B", "Option C"),
            s -> s, s -> dropdownSelected = s);
        addRenderiumWidget(widgetDropdown);
    }

    /** Builds the 3-band RGBA test image: 100% transparent | 50% red | 8% white. */
    private BufferedImage buildAlphaBands() {
        BufferedImage img = new BufferedImage(alphaW, alphaH, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < alphaH; y++) {
            for (int x = 0; x < alphaW; x++) {
                img.setRGB(x, y, x < 20 ? 0x00000000 : x < 40 ? 0x80FF0000 : 0x14FFFFFF);
            }
        }
        return img;
    }

    /** Starts as opaque green, then {@code update(...)} swaps in the real bands in place (proves DynamicHandle.update). */
    public void triggerDynamicUpdate() {
        if (alphaHandle == null) {
            BufferedImage green = new BufferedImage(alphaW, alphaH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = green.createGraphics();
            g.setColor(new Color(0, 255, 0, 255));
            g.fillRect(0, 0, alphaW, alphaH);
            g.dispose();
            alphaHandle = RenderiumTexture.createDynamic("alpha_test", green);
        }
        alphaHandle.update(buildAlphaBands());
    }

    /** Re-applies the bands through both update overloads; true when the id/size stayed intact (no re-registration). */
    public boolean verifyDynamicInPlaceUpdate() {
        if (alphaHandle == null) return false;
        RenderiumId before = alphaHandle.id();
        alphaHandle.update(buildAlphaBands());
        NativeImage ni = RenderiumTexture.fromBufferedImage(buildAlphaBands());
        try {
            alphaHandle.update(ni);
        } finally {
            ni.close();
        }
        return alphaHandle.id() == before && !alphaHandle.isClosed()
            && alphaHandle.width() == alphaW && alphaHandle.height() == alphaH;
    }

    public static void open() {
        Renderium.setScreen(new RenderiumTestScreen());
    }

    private void ensureTextures() {
        if (quadTex == null) {
            BufferedImage img = new BufferedImage(64, 48, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setColor(new Color(40, 140, 240));
            g.fillRect(0, 0, 32, 24);
            g.setColor(new Color(50, 210, 90));
            g.fillRect(32, 0, 32, 24);
            g.setColor(new Color(240, 160, 40));
            g.fillRect(0, 24, 32, 24);
            g.setColor(new Color(190, 60, 220));
            g.fillRect(32, 24, 32, 24);
            g.setColor(Color.WHITE);
            g.drawRect(0, 0, 63, 47);
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.drawString("DYN", 18, 28);
            g.dispose();
            quadTex = RenderiumTexture.registerDynamic("test_quad", img);
        }
        if (hsvTex == null) {
            hsvTex = RenderiumTexture.createHsvSquareTexture(0.55f, 48);
        }
        if (hueTex == null) {
            hueTex = RenderiumTexture.createHueBarTexture(10, 48);
        }
    }

    @Override
    protected void onRender(RenderiumGui gui, int mouseX, int mouseY, float partialTicks) {
        ensureTextures();

        gui.drawCenteredText("Renderium 2D Benchmark (" + System.getProperty("renderium.selftest.version", "live") + ")", this.width / 2, 8, 0xFFFFFFFF, true);

        int margin = 12;
        int topY = 24;
        int cols = 3;
        int rows = 2;
        int cardW = Math.max(110, (this.width - margin * (cols + 1)) / cols);
        int cardH = Math.max(84, (this.height - topY - margin * (rows + 1) - 26) / rows);

        // Card 1: Fills, Alpha Blend, Gradient & Tooltip Box
        int c1x = margin;
        int c1y = topY;
        drawCard(gui, c1x, c1y, cardW, cardH, "1. Fill / Alpha / Gradient");
        gui.fillRect(c1x + 8, c1y + 18, 36, 36, 0xFF2060D0);
        gui.fillRect(c1x + 22, c1y + 28, 36, 36, 0x90FF2020);
        gui.fillGradient(c1x + 66, c1y + 18, c1x + cardW - 10, c1y + 54, 0xFF00E088, 0xFF2200AA);
        gui.drawTooltipBox(c1x + 8, c1y + 68, cardW - 16, Math.max(14, cardH - 74), 0.9f);

        // Card 2: DynamicTexture + Tinted Blit
        int c2x = margin * 2 + cardW;
        int c2y = topY;
        drawCard(gui, c2x, c2y, cardW, cardH, "2. DynamicTex & Tint");
        dynX = c2x + 8;
        dynY = c2y + 20;
        gui.blitFull(quadTex, dynX, dynY, dynW, dynH, 0xFFFFFFFF);
        gui.blitFull(quadTex, dynX + dynW + 8, dynY, dynW, dynH, 0x9080FF80);
        gui.drawBorder(dynX - 1, dynY - 1, dynW + 2, dynH + 2, 1, 0xFFFFFFFF);
        gui.blitTiled(quadTex, dynX, dynY + dynH + 5, 56, 20, 16, 12, 0xFFFFFFFF);
        gui.blitNineSlice(quadTex, dynX + dynW + 8, dynY + dynH + 5, 48, 20, 0, 0, 64, 48, 8, 64, 48, 0xFFFFFFFF);

        // Card 3: Scissor Clipping (oversized red rect clipped strictly to inner box)
        int c3x = margin * 3 + cardW * 2;
        int c3y = topY;
        drawCard(gui, c3x, c3y, cardW, cardH, "3. Scissor Clipping");
        scissorX = c3x + 24;
        scissorY = c3y + 26;
        gui.fillRect(scissorX - 14, scissorY - 10, scissorW + 28, scissorH + 20, 0xFF182028);
        gui.enableScissor(scissorX, scissorY, scissorW, scissorH);
        gui.fillRect(scissorX - 20, scissorY - 20, scissorW + 40, scissorH + 40, 0xFFFF2020);
        gui.disableScissor();
        gui.drawBorder(scissorX, scissorY, scissorW, scissorH, 1, 0xFFFFFFFF);

        // Card 3 (lower part): RGBA transparency bands, horizontal alpha gradient, wrapped text
        alphaX = c3x + 8;
        alphaY = c3y + 82;
        if (alphaHandle == null) triggerDynamicUpdate();
        gui.fillRect(alphaX, alphaY, alphaW, alphaH, ALPHA_BACKING);
        gui.blitFull(alphaHandle.id(), alphaX, alphaY, alphaW, alphaH);
        int gradX = c3x + 78;
        gui.fillRect(gradX, alphaY, cardW - 86, alphaH, ALPHA_BACKING);
        gui.fillHorizontalGradient(gradX, alphaY, c3x + cardW - 8, alphaY + alphaH, 0x00FF0000, 0xFFFF0000);
        gui.drawTextWrapped(WRAP_TEXT, c3x + 8, alphaY + alphaH + 6, cardW - 16, 0xFFCCCCCC, false);
        widgetDropdown.setBounds(c3x + 104, c3y + 24, Math.max(40, cardW - 112), 14);

        // Card 4: Transforms & Next Layer Z-order
        int c4x = margin;
        int c4y = topY + cardH + margin;
        drawCard(gui, c4x, c4y, cardW, cardH, "4. Transforms & Layer");
        layerX = c4x + 14;
        layerY = c4y + 22;
        gui.fillRect(layerX, layerY, layerSize, layerSize, 0xFFFF1010);
        gui.push();
        gui.nextLayer(50.0F);
        gui.fillRect(layerX + 10, layerY + 10, layerSize, layerSize, 0xFF10E040);
        gui.translate(c4x + 70, c4y + 28);
        gui.scale(1.25F, 1.25F);
        gui.drawText("1.25x", 0, 0, 0xFF66EEFF, true);
        gui.pop();
        gui.push();
        gui.translate(c4x + cardW - 22, c4y + cardH - 20);
        gui.rotate(0.6F);
        gui.fillRect(-6, -6, 12, 12, 0xFF14B8A6);
        gui.pop();

        // Card 5: Zero-Tesselator Vectors & HSV Picker Textures
        int c5x = margin * 2 + cardW;
        int c5y = topY + cardH + margin;
        drawCard(gui, c5x, c5y, cardW, cardH, "5. Vectors & HSV");
        gui.drawCircleOutline(c5x + 26, c5y + 44, 16, 0xFF00DDFF);
        int[] px = { c5x + 50, c5x + 68, c5x + 60, c5x + 48 };
        int[] py = { c5y + 24, c5y + 34, c5y + 60, c5y + 48 };
        gui.drawPolyline(px, py, 4, true, 0xFFFFCC00);
        gui.blitFull(hsvTex, c5x + cardW - 68, c5y + 20, 44, 44);
        gui.blitFull(hueTex, c5x + cardW - 20, c5y + 20, 10, 44);

        // Card 6: RGB/ARGB Text, Fake Item & Input Counters
        int c6x = margin * 3 + cardW * 2;
        int c6y = topY + cardH + margin;
        drawCard(gui, c6x, c6y, cardW, cardH, "6. Text / Item / Input");
        textX = c6x + 8;
        textY = c6y + 20;
        gui.drawText("RGB->ARGB OK", textX, textY, 0x00FFFFFF, false);
        gui.drawText("Shadow Text", textX, textY + 12, 0xFFFFEE44, true);
        gui.renderFakeItem(Renderium.displayItem(Items.DIAMOND), c6x + cardW - 26, c6y + 18);
        gui.drawText("C:" + clickCount + " K:" + keyCount + " Ch:" + charCount, c6x + 8, c6y + 46, 0xFFAADDFF, false);
        gui.drawText("Scr:" + String.format("%.1f", scrollSum) + " [" + typedBuffer + "]", c6x + 8, c6y + 58, 0xFFCCFFCC, false);

        if (forceTooltip || (mouseX >= c6x && mouseX <= c6x + cardW && mouseY >= c6y && mouseY <= c6y + cardH)) {
            gui.drawTooltip("Renderium Tooltip OK", c6x + 12, c6y + 92);
        }

        // Phase 2 strip: shapes + live widgets (below the cards)
        int sy = c4y + cardH + 5;
        int sx = margin;
        circleX = sx + circleR;
        circleY = sy + 8;
        gui.fillCircle(circleX, circleY, circleR, CIRCLE_COLOR);
        sx += circleR * 2 + 8;
        gui.drawEllipseOutline(sx + 10, circleY, 10, 6, 0xFFFFCC00);
        gui.fillEllipse(sx + 10, circleY, 4, 2, 0xFFFFCC00);
        sx += 26;
        roundedX = sx;
        roundedY = sy;
        gui.fillRoundedRect(roundedX, roundedY, roundedW, roundedH, roundedRadius, ROUNDED_COLOR);
        gui.drawRoundedBorder(roundedX, roundedY, roundedW, roundedH, roundedRadius, 0xFFBBD0FF);
        sx += roundedW + 8;
        gui.drawDashedRect(sx, sy, 34, 16, 3, 0xFFFFFFFF, 0xFF000000, (int) (System.currentTimeMillis() / 120L));
        sx += 34 + 8;
        gui.drawThickLine(sx, sy + 14, sx + 28, sy + 2, 3, 0xFF66EEFF);
        gui.drawContrastOutline(sx - 2, sy, 32, 16);
        sx += 38;
        widgetButton.setBounds(sx, sy, widgetButton.width, 16);
        sx += widgetButton.width + 6;
        widgetSlider.setBounds(sx, sy, widgetSlider.width, 16);
        sx += widgetSlider.width + 6;
        widgetTextBox.setBounds(sx, sy, widgetTextBox.width, 16);
        widgetButton.render(gui, mouseX, mouseY, partialTicks);
        widgetSlider.render(gui, mouseX, mouseY, partialTicks);
        widgetTextBox.render(gui, mouseX, mouseY, partialTicks);
    }

    private void drawCard(RenderiumGui gui, int x, int y, int w, int h, String title) {
        gui.fillRect(x, y, w, h, 0xCC181B22);
        gui.drawBorder(x, y, w, h, 1, 0xFF4A5568);
        gui.fillRect(x + 1, y + 1, w - 2, 13, 0xFF262C38);
        gui.drawText(title, x + 5, y + 3, 0xFFFFFFFF, false);
    }

    public boolean simulateClick(double x, double y, int btn) { return onMouseClicked(x, y, btn); }
    public boolean simulateKey(int key, int scan, int mods) { return onKeyPressed(key, scan, mods); }
    public boolean simulateChar(char c, int mods) { return onCharTyped(c, mods); }
    public boolean simulateScroll(double x, double y, double sx, double sy) { return onMouseScrolled(x, y, sx, sy); }

    @Override
    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        clickCount++;
        widgetButton.mouseClicked(mouseX, mouseY, button);
        widgetSlider.mouseClicked(mouseX, mouseY, button);
        widgetTextBox.mouseClicked(mouseX, mouseY, button);
        return true;
    }

    @Override
    protected boolean onMouseReleased(double mouseX, double mouseY, int button) {
        boolean a = widgetButton.mouseReleased(mouseX, mouseY, button);
        boolean b = widgetSlider.mouseReleased(mouseX, mouseY, button);
        return a || b;
    }

    @Override
    protected boolean onMouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        boolean a = widgetSlider.mouseDragged(mouseX, mouseY, button, dx, dy);
        boolean b = widgetTextBox.mouseDragged(mouseX, mouseY, button, dx, dy);
        return a || b;
    }

    @Override
    protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        keyCount++;
        if (widgetTextBox.keyPressed(keyCode, scanCode, modifiers)) return true;
        return super.onKeyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean onCharTyped(char codePoint, int modifiers) {
        if (widgetTextBox.charTyped(codePoint, modifiers)) return true;
        charCount++;
        if (typedBuffer.length() < 8 && codePoint >= 32) {
            typedBuffer += codePoint;
        }
        return true;
    }

    @Override
    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (widgetSlider.mouseScrolled(mouseX, mouseY, scrollY)) return true;
        scrollSum += scrollY;
        return true;
    }

    @Override
    public void removed() {
        RenderiumTexture.release(quadTex);
        RenderiumTexture.release(hsvTex);
        RenderiumTexture.release(hueTex);
        if (alphaHandle != null) {
            alphaHandle.close();
            alphaHandle = null;
        }
        quadTex = null;
        hsvTex = null;
        hueTex = null;
        super.removed();
    }
}
