package krw.mods.renderium.widget;

import krw.mods.renderium.RenderiumGui;
import krw.mods.renderium.RenderiumKeys;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * Horizontal slider with drag + mouse-wheel stepping.
 */
public class RenderiumSlider extends RenderiumWidget {
    private static final int PAD = 3;

    public String label;
    public double min;
    public double max;
    public double step;
    public DoubleFunction<String> formatter;
    public DoubleConsumer onChange;

    public int colorTrack = 0xFF22252C;
    public int colorFill = 0xFF3B6FD0;
    public int colorBorder = 0xFF4A5568;
    public int colorAccent = 0xFF4C8DFF;
    public int colorThumb = 0xFFE6EAF2;

    private double value;
    private boolean dragging = false;

    public RenderiumSlider(int x, int y, int width, int height, String label,
                           double min, double max, double value, DoubleConsumer onChange) {
        super(x, y, width, height);
        this.label = label == null ? "" : label;
        this.min = min;
        this.max = max;
        this.step = (max - min) / 20.0;
        this.value = clamp(value);
        this.onChange = onChange;
    }

    private double clamp(double v) {
        return Math.max(Math.min(min, max), Math.min(Math.max(min, max), v));
    }

    public double getValue() { return value; }
    public double getMin() { return min; }
    public double getMax() { return max; }

    /** Sets the value without firing {@code onChange}. */
    public void setValue(double v) {
        this.value = clamp(v);
    }

    private void setValueNotify(double v) {
        double nv = clamp(v);
        if (nv != value) {
            value = nv;
            if (onChange != null) onChange.accept(value);
        }
    }

    private double ratio() {
        return max == min ? 0.0 : (value - min) / (max - min);
    }

    private void setFromMouse(double mx) {
        double r = (mx - (x + PAD)) / Math.max(1, width - 2 * PAD);
        r = Math.max(0.0, Math.min(1.0, r));
        setValueNotify(min + r * (max - min));
    }

    @Override
    protected void renderWidget(RenderiumGui gui, int mx, int my, float partialTicks) {
        gui.fillRoundedRect(x, y, width, height, 3, colorTrack);
        int fillW = (int) Math.round((width - 2 * PAD) * ratio());
        if (fillW > 0) {
            gui.fillRoundedRect(x + PAD, y + PAD, fillW, height - 2 * PAD, 2, colorFill);
        }
        gui.drawRoundedBorder(x, y, width, height, 3, (hovered || dragging) ? colorAccent : colorBorder);
        int thumbX = x + PAD + fillW - 1;
        gui.fillRoundedRect(thumbX, y + 1, 3, height - 2, 1, colorThumb);

        String text = formatter != null ? formatter.apply(value) : String.format("%.2f", value);
        if (!label.isEmpty()) text = label + ": " + text;
        gui.drawCenteredText(text, x + width / 2, y + (height - gui.fontHeight()) / 2 + 1, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!active || button != RenderiumKeys.MOUSE_LEFT || !isMouseOver(mx, my)) return false;
        dragging = true;
        setFromMouse(mx);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return false;
        setFromMouse(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean was = dragging;
        dragging = false;
        return was;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (!active || !isMouseOver(mx, my) || delta == 0.0) return false;
        setValueNotify(value + (delta > 0 ? step : -step));
        return true;
    }
}
