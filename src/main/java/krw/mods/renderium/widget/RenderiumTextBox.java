package krw.mods.renderium.widget;

import krw.mods.renderium.Renderium;
import krw.mods.renderium.RenderiumGui;
import krw.mods.renderium.RenderiumKeys;

import java.util.function.Consumer;

/**
 * Editable single-line text box: caret, selection, clipboard (Ctrl+A/C/X/V), placeholder, max length.
 */
public class RenderiumTextBox extends RenderiumWidget {
    private static final int PAD = 4;

    public String placeholder = "";
    public int maxLength = 64;
    public Consumer<String> onChange;

    public int colorBg = 0xFF16181D;
    public int colorBorder = 0xFF4A5568;
    public int colorAccent = 0xFF4C8DFF;
    public int colorText = 0xFFFFFFFF;
    public int colorPlaceholder = 0xFF777E8C;
    public int colorSelection = 0xA03B6FD0;

    private String text = "";
    private int cursor = 0;
    private int anchor = 0;
    private int scrollChars = 0;

    public RenderiumTextBox(int x, int y, int width, int height, String placeholder, Consumer<String> onChange) {
        super(x, y, width, height);
        this.placeholder = placeholder == null ? "" : placeholder;
        this.onChange = onChange;
    }

    public String getText() { return text; }

    /** Replaces the text without firing {@code onChange}. */
    public void setText(String value) {
        String v = value == null ? "" : value;
        if (v.length() > maxLength) v = v.substring(0, maxLength);
        text = v;
        cursor = text.length();
        anchor = cursor;
        scrollChars = 0;
    }

    private boolean hasSelection() { return cursor != anchor; }
    private int selStart() { return Math.min(cursor, anchor); }
    private int selEnd() { return Math.max(cursor, anchor); }

    private void fireChange() {
        if (onChange != null) onChange.accept(text);
    }

    private void insert(String s) {
        StringBuilder clean = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 32 && c != 127) clean.append(c);
        }
        int start = selStart();
        int end = selEnd();
        int room = maxLength - (text.length() - (end - start));
        if (room <= 0 && clean.length() > 0) return;
        if (clean.length() > room) clean.setLength(Math.max(0, room));
        text = text.substring(0, start) + clean + text.substring(end);
        cursor = start + clean.length();
        anchor = cursor;
        fireChange();
    }

    private boolean deleteSelection() {
        if (!hasSelection()) return false;
        int start = selStart();
        text = text.substring(0, start) + text.substring(selEnd());
        cursor = start;
        anchor = start;
        fireChange();
        return true;
    }

    private void moveCursor(int pos, boolean extend) {
        cursor = Math.max(0, Math.min(text.length(), pos));
        if (!extend) anchor = cursor;
    }

    private int charIndexAt(RenderiumGui gui, double mx) {
        double rel = mx - (x + PAD);
        int best = scrollChars;
        for (int i = scrollChars; i <= text.length(); i++) {
            int w = gui.textWidth(text.substring(scrollChars, i));
            if (w <= rel + 1) best = i; else break;
        }
        return best;
    }

    private RenderiumGui lastGui;

    @Override
    protected void renderWidget(RenderiumGui gui, int mx, int my, float partialTicks) {
        lastGui = gui;
        gui.fillRoundedRect(x, y, width, height, 3, colorBg);
        gui.drawRoundedBorder(x, y, width, height, 3, focused ? colorAccent : (hovered ? 0xFF6B7788 : colorBorder));

        int innerW = Math.max(1, width - 2 * PAD);
        if (cursor < scrollChars) scrollChars = cursor;
        while (scrollChars < cursor && gui.textWidth(text.substring(scrollChars, cursor)) > innerW - 1) scrollChars++;
        int end = text.length();
        while (end > scrollChars && gui.textWidth(text.substring(scrollChars, end)) > innerW) end--;

        int ty = y + (height - gui.fontHeight()) / 2 + 1;
        int tx = x + PAD;
        if (text.isEmpty() && !focused) {
            gui.drawText(placeholder, tx, ty, colorPlaceholder, false);
            return;
        }
        if (hasSelection()) {
            int s = Math.max(selStart(), scrollChars);
            int e = Math.min(selEnd(), end);
            if (e > s) {
                int sx = tx + gui.textWidth(text.substring(scrollChars, s));
                int ex = tx + gui.textWidth(text.substring(scrollChars, e));
                gui.fillRect(sx, y + 2, ex - sx, height - 4, colorSelection);
            }
        }
        gui.drawText(text.substring(scrollChars, end), tx, ty, colorText, false);
        if (focused && (System.currentTimeMillis() / 500L) % 2L == 0L && cursor >= scrollChars && cursor <= end) {
            int cx = tx + gui.textWidth(text.substring(scrollChars, cursor));
            gui.fillRect(cx, y + 2, 1, height - 4, colorText);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!active || button != RenderiumKeys.MOUSE_LEFT) return false;
        boolean over = isMouseOver(mx, my);
        focused = over;
        if (over) {
            if (lastGui != null) moveCursor(charIndexAt(lastGui, mx), false);
            else moveCursor(text.length(), false);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!focused || lastGui == null || button != RenderiumKeys.MOUSE_LEFT) return false;
        moveCursor(charIndexAt(lastGui, mx), true);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused || !active) return false;
        boolean ctrl = (modifiers & RenderiumKeys.MOD_CONTROL) != 0;
        boolean shift = (modifiers & RenderiumKeys.MOD_SHIFT) != 0;

        if (ctrl) {
            if (keyCode == RenderiumKeys.KEY_A) {
                anchor = 0;
                cursor = text.length();
                return true;
            }
            if (keyCode == RenderiumKeys.KEY_C) {
                if (hasSelection()) Renderium.setClipboard(text.substring(selStart(), selEnd()));
                return true;
            }
            if (keyCode == RenderiumKeys.KEY_X) {
                if (hasSelection()) {
                    Renderium.setClipboard(text.substring(selStart(), selEnd()));
                    deleteSelection();
                }
                return true;
            }
            if (keyCode == RenderiumKeys.KEY_V) {
                insert(Renderium.getClipboard());
                return true;
            }
        }

        switch (keyCode) {
            case RenderiumKeys.KEY_BACKSPACE:
                if (!deleteSelection() && cursor > 0) {
                    text = text.substring(0, cursor - 1) + text.substring(cursor);
                    cursor--;
                    anchor = cursor;
                    fireChange();
                }
                return true;
            case RenderiumKeys.KEY_DELETE:
                if (!deleteSelection() && cursor < text.length()) {
                    text = text.substring(0, cursor) + text.substring(cursor + 1);
                    anchor = cursor;
                    fireChange();
                }
                return true;
            case RenderiumKeys.KEY_LEFT:
                if (hasSelection() && !shift) moveCursor(selStart(), false);
                else moveCursor(cursor - 1, shift);
                return true;
            case RenderiumKeys.KEY_RIGHT:
                if (hasSelection() && !shift) moveCursor(selEnd(), false);
                else moveCursor(cursor + 1, shift);
                return true;
            case RenderiumKeys.KEY_HOME:
                moveCursor(0, shift);
                return true;
            case RenderiumKeys.KEY_END:
                moveCursor(text.length(), shift);
                return true;
            case RenderiumKeys.KEY_ENTER:
            case RenderiumKeys.KEY_KP_ENTER:
            case RenderiumKeys.KEY_ESCAPE:
                focused = false;
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (!focused || !active || codePoint < 32 || codePoint == 127) return false;
        insert(String.valueOf(codePoint));
        return true;
    }
}
