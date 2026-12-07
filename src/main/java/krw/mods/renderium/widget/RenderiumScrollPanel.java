package krw.mods.renderium.widget;

import krw.mods.renderium.RenderiumGui;

import java.util.ArrayList;
import java.util.List;

/**
 * Scissor-clipped scrolling viewport. Child coordinates are relative to the panel's content origin
 * (0,0 = top-left of the scrollable content).
 */
public class RenderiumScrollPanel extends RenderiumWidget {
    private static final int OUTSIDE = -100000;

    public final List<RenderiumWidget> children = new ArrayList<>();
    public int contentPadding = 4;
    public int scrollStep = 12;
    public int colorBg = 0x66000000;
    public int colorTrack = 0x44FFFFFF;
    public int colorThumb = 0xCCB8C2D6;

    /** When {@code >= 0}, overrides the automatically measured content height. */
    public int contentHeightOverride = -1;

    private double scroll = 0.0;

    public RenderiumScrollPanel(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public void add(RenderiumWidget child) {
        if (child != null) children.add(child);
    }

    public int getContentHeight() {
        if (contentHeightOverride >= 0) return contentHeightOverride;
        int bottom = 0;
        for (RenderiumWidget c : children) {
            if (c.visible) bottom = Math.max(bottom, c.y + c.height);
        }
        return bottom + contentPadding;
    }

    public int getMaxScroll() {
        return Math.max(0, getContentHeight() - height);
    }

    public double getScroll() { return scroll; }

    public void setScroll(double value) {
        scroll = Math.max(0.0, Math.min(getMaxScroll(), value));
    }

    private int scrollPx() {
        return (int) Math.round(scroll);
    }

    @Override
    protected void renderWidget(RenderiumGui gui, int mx, int my, float partialTicks) {
        setScroll(scroll);
        int sp = scrollPx();
        int lx = hovered ? mx - x : OUTSIDE;
        int ly = hovered ? my - y + sp : OUTSIDE;

        gui.fillRect(x, y, width, height, colorBg);
        gui.enableScissor(x, y, width, height);
        gui.push();
        gui.translate(x, y - sp);
        for (RenderiumWidget c : children) {
            c.render(gui, lx, ly, partialTicks);
        }
        gui.pop();
        gui.disableScissor();

        int maxScroll = getMaxScroll();
        if (maxScroll > 0) {
            int trackX = x + width - 3;
            gui.fillRect(trackX, y, 3, height, colorTrack);
            int contentH = getContentHeight();
            int thumbH = Math.max(10, (int) ((long) height * height / contentH));
            int thumbY = y + (int) Math.round((height - thumbH) * (scroll / maxScroll));
            gui.fillRoundedRect(trackX, thumbY, 3, thumbH, 1, colorThumb);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!visible) return false;
        if (!isMouseOver(mx, my)) {
            for (RenderiumWidget c : children) c.setFocused(false);
            return false;
        }
        double lx = mx - x;
        double ly = my - y + scrollPx();
        boolean consumed = false;
        for (RenderiumWidget c : children) {
            if (c.visible && c.mouseClicked(lx, ly, button)) consumed = true;
        }
        return consumed;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        double lx = mx - x;
        double ly = my - y + scrollPx();
        boolean consumed = false;
        for (RenderiumWidget c : children) {
            if (c.mouseReleased(lx, ly, button)) consumed = true;
        }
        return consumed;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        double lx = mx - x;
        double ly = my - y + scrollPx();
        boolean consumed = false;
        for (RenderiumWidget c : children) {
            if (c.visible && c.mouseDragged(lx, ly, button, dx, dy)) consumed = true;
        }
        return consumed;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (!visible || !isMouseOver(mx, my)) return false;
        double lx = mx - x;
        double ly = my - y + scrollPx();
        for (RenderiumWidget c : children) {
            if (c.visible && c.mouseScrolled(lx, ly, delta)) return true;
        }
        if (getMaxScroll() <= 0) return false;
        setScroll(scroll - delta * scrollStep);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (RenderiumWidget c : children) {
            if (c.visible && c.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        for (RenderiumWidget c : children) {
            if (c.visible && c.charTyped(codePoint, modifiers)) return true;
        }
        return false;
    }
}
