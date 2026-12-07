package krw.mods.renderium.widget;

import krw.mods.renderium.Renderium;
import krw.mods.renderium.RenderiumGui;
import krw.mods.renderium.RenderiumId;
import krw.mods.renderium.RenderiumKeys;

/**
 * Rounded dark button with accent hover border, optional icon and centered label.
 */
public class RenderiumButton extends RenderiumWidget {
    public String label;
    public RenderiumId icon;
    public int iconSize = 10;
    public int radius = 3;
    public Runnable onPress;

    public int colorNormal = 0xFF2B303B;
    public int colorHover = 0xFF384051;
    public int colorPressed = 0xFF1E222A;
    public int colorDisabled = 0xFF22252C;
    public int colorBorder = 0xFF4A5568;
    public int colorAccent = 0xFF4C8DFF;
    public int colorText = 0xFFFFFFFF;
    public int colorTextDisabled = 0xFF777E8C;

    private boolean pressed = false;
    private boolean playSound = true;

    public RenderiumButton setPlaySound(boolean playSound) {
        this.playSound = playSound;
        return this;
    }

    public RenderiumButton(int x, int y, int width, int height, String label, Runnable onPress) {
        super(x, y, width, height);
        this.label = label == null ? "" : label;
        this.onPress = onPress;
    }

    @Override
    protected void renderWidget(RenderiumGui gui, int mx, int my, float partialTicks) {
        int bg = !active ? colorDisabled : pressed ? colorPressed : hovered ? colorHover : colorNormal;
        int border = !active ? colorBorder : (hovered || pressed) ? colorAccent : colorBorder;
        gui.fillRoundedRect(x, y, width, height, radius, bg);
        gui.drawRoundedBorder(x, y, width, height, radius, border);

        int textColor = active ? colorText : colorTextDisabled;
        int textW = label.isEmpty() ? 0 : gui.textWidth(label);
        int iconW = icon != null ? iconSize + (textW > 0 ? 3 : 0) : 0;
        int startX = x + (width - (iconW + textW)) / 2;
        if (icon != null) {
            gui.blitFull(icon, startX, y + (height - iconSize) / 2, iconSize, iconSize, active ? 0xFFFFFFFF : 0x80FFFFFF);
        }
        if (textW > 0) {
            gui.drawText(label, startX + iconW, y + (height - gui.fontHeight()) / 2 + 1, textColor, false);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!active || !visible || button != RenderiumKeys.MOUSE_LEFT || !isMouseOver(mx, my)) return false;
        pressed = true;
        if (playSound) Renderium.playClickSound();
        if (onPress != null) onPress.run();
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean was = pressed;
        pressed = false;
        return was;
    }
}
