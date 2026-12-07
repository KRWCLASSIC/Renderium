package krw.mods.renderium.widget;

import krw.mods.renderium.RenderiumGui;

/**
 * Base class for pure-Renderium widgets. Coordinates are GUI-scaled pixels.
 * Notice: ZERO preprocessor directives (#if).
 */
public abstract class RenderiumWidget {
    public int x;
    public int y;
    public int width;
    public int height;
    public boolean visible = true;
    public boolean active = true;
    public boolean hovered = false;
    protected boolean focused = false;

    protected RenderiumWidget(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean isFocused() {
        return focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public boolean isMouseOver(double mx, double my) {
        return visible && mx >= x && mx < x + width && my >= y && my < y + height;
    }

    public void render(RenderiumGui gui, int mx, int my, float partialTicks) {
        if (!visible) return;
        hovered = isMouseOver(mx, my);
        renderWidget(gui, mx, my, partialTicks);
    }

    /** True while the widget draws a popup that must float above siblings and receive input first (e.g. an open dropdown). */
    public boolean hasOverlay() { return false; }

    protected abstract void renderWidget(RenderiumGui gui, int mx, int my, float partialTicks);

    public boolean mouseClicked(double mx, double my, int button) { return false; }
    public boolean mouseReleased(double mx, double my, int button) { return false; }
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) { return false; }
    public boolean mouseScrolled(double mx, double my, double delta) { return false; }
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) { return false; }
    public boolean charTyped(char codePoint, int modifiers) { return false; }
}
