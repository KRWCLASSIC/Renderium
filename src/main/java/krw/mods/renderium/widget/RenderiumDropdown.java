package krw.mods.renderium.widget;

import krw.mods.renderium.Renderium;
import krw.mods.renderium.RenderiumGui;
import krw.mods.renderium.RenderiumKeys;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Dropdown / combo box. The popup list floats above sibling widgets (own GUI layer) and is rendered last
 * by {@link krw.mods.renderium.RenderiumScreen} while open.
 * Notice: ZERO preprocessor directives (#if).
 */
public class RenderiumDropdown<T> extends RenderiumWidget {
    public int radius = 3;
    public int colorBackground = 0xFF2B303B;
    public int colorHover = 0xFF384051;
    public int colorPopup = 0xFF1E222A;
    public int colorBorder = 0xFF4A5568;
    public int colorAccent = 0xFF4C8DFF;
    public int colorText = 0xFFFFFFFF;

    private final List<T> options = new ArrayList<T>();
    private final Function<T, String> labeler;
    private final Consumer<T> onSelect;
    private int selectedIndex = -1;
    private boolean open = false;

    public RenderiumDropdown(int x, int y, int width, int height, List<T> options,
                             Function<T, String> labeler, Consumer<T> onSelect) {
        super(x, y, width, height);
        this.labeler = labeler;
        this.onSelect = onSelect;
        setOptions(options);
    }

    public T getSelected() {
        return selectedIndex >= 0 && selectedIndex < options.size() ? options.get(selectedIndex) : null;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    /** Selects an option without firing the callback. */
    public void setSelectedIndex(int index) {
        selectedIndex = index >= 0 && index < options.size() ? index : -1;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open && !options.isEmpty();
    }

    public void setOptions(List<T> newOptions) {
        options.clear();
        if (newOptions != null) options.addAll(newOptions);
        selectedIndex = options.isEmpty() ? -1 : Math.max(0, Math.min(selectedIndex, options.size() - 1));
        if (options.isEmpty()) open = false;
    }

    /** Y of the popup's top edge. */
    public int popupY() {
        return y + height;
    }

    public int popupHeight() {
        return options.size() * height;
    }

    /** Index of the popup row under the point, or -1. */
    public int optionAt(double mx, double my) {
        if (mx < x || mx >= x + width || my < popupY() || my >= popupY() + popupHeight()) return -1;
        return (int) ((my - popupY()) / height);
    }

    private String label(T item) {
        if (item == null) return "";
        String s = labeler != null ? labeler.apply(item) : String.valueOf(item);
        return s == null ? "" : s;
    }

    @Override
    public boolean hasOverlay() {
        return visible && open;
    }

    @Override
    protected void renderWidget(RenderiumGui gui, int mx, int my, float partialTicks) {
        int textY = y + (height - gui.fontHeight()) / 2 + 1;
        gui.fillRoundedRect(x, y, width, height, radius, hovered || open ? colorHover : colorBackground);
        gui.drawRoundedBorder(x, y, width, height, radius, open || hovered ? colorAccent : colorBorder);
        gui.drawText(label(getSelected()), x + 5, textY, colorText, false);
        gui.drawText(open ? "^" : "v", x + width - 5 - gui.textWidth("v"), textY, colorText, false);

        if (!open) return;
        int hover = optionAt(mx, my);
        gui.push();
        gui.nextLayer(100.0F);
        gui.fillRect(x, popupY(), width, popupHeight(), colorPopup);
        for (int i = 0; i < options.size(); i++) {
            int iy = popupY() + i * height;
            if (i == hover) gui.fillRect(x + 1, iy, width - 2, height, colorHover);
            int color = i == selectedIndex ? colorAccent : colorText;
            gui.drawText(label(options.get(i)), x + 5, iy + (height - gui.fontHeight()) / 2 + 1, color, false);
        }
        gui.drawBorder(x, popupY(), width, popupHeight(), 1, colorBorder);
        gui.pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!active || !visible || button != RenderiumKeys.MOUSE_LEFT) return false;
        if (open) {
            int index = optionAt(mx, my);
            if (index >= 0) {
                selectedIndex = index;
                open = false;
                Renderium.playClickSound();
                if (onSelect != null) onSelect.accept(options.get(index));
                return true;
            }
            open = false;
            // Clicking the header toggles it shut; any other outside click just closes and falls through.
            return isMouseOver(mx, my);
        }
        if (isMouseOver(mx, my)) {
            open = !options.isEmpty();
            if (open) Renderium.playClickSound();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        return open && (optionAt(mx, my) >= 0 || isMouseOver(mx, my));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (open && keyCode == RenderiumKeys.KEY_ESCAPE) {
            open = false;
            return true;
        }
        return false;
    }
}
