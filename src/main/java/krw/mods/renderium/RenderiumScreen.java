package krw.mods.renderium;

import krw.mods.renderium.widget.RenderiumWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

//#if MC >= 260100
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.input.CharacterEvent;
//$$ import net.minecraft.client.input.KeyEvent;
//$$ import net.minecraft.client.input.MouseButtonEvent;
//#elseif MC >= 12109
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.input.CharacterEvent;
//$$ import net.minecraft.client.input.KeyEvent;
//$$ import net.minecraft.client.input.MouseButtonEvent;
//#elseif MC >= 12000
//$$ import net.minecraft.client.gui.GuiGraphics;
//#else
import com.mojang.blaze3d.vertex.PoseStack;
//#endif

/**
 * Version-independent base Screen normalizing rendering and all input events across 1.16.5 - 26.3+.
 */
public abstract class RenderiumScreen extends Screen {
    protected RenderiumScreen(Component title) {
        super(title);
    }

    protected RenderiumScreen(String title) {
        super(RenderiumText.literal(title));
    }

    // =========================================================================
    // Clean, version-independent hooks for subclasses
    // =========================================================================
    protected abstract void onRender(RenderiumGui gui, int mouseX, int mouseY, float partialTicks);

    protected void onRenderBackground(RenderiumGui gui, int mouseX, int mouseY, float partialTicks) {
        gui.fill(0, 0, this.width, this.height, 0xC0101010);
    }

    protected boolean onMouseClicked(double mouseX, double mouseY, int button) { return false; }
    protected boolean onMouseReleased(double mouseX, double mouseY, int button) { return false; }
    protected boolean onMouseDragged(double mouseX, double mouseY, int button, double dx, double dy) { return false; }
    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) { return false; }
    protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers) { return false; }
    protected boolean onKeyReleased(int keyCode, int scanCode, int modifiers) { return false; }
    protected boolean onCharTyped(char codePoint, int modifiers) { return false; }

    /** Whether this screen wants SDL3 text input ({@code charTyped} events) active while open (26.3+). */
    protected boolean wantsTextInput() { return true; }

    @Override
    protected void init() {
        super.init();
        //#if MC >= 260300
        //$$ if (wantsTextInput()) {
        //$$     Minecraft.getInstance().textInputManager().startTextInput(this);
        //$$ }
        //#endif
    }

    @Override
    public void removed() {
        //#if MC >= 260300
        //$$ Minecraft.getInstance().textInputManager().stopTextInput(this);
        //#endif
        super.removed();
    }

    public static boolean isControlDown() {
        //#if MC >= 12109
        //$$ return Minecraft.getInstance().hasControlDown();
        //#else
        return Screen.hasControlDown();
        //#endif
    }

    public static boolean isShiftDown() {
        //#if MC >= 12109
        //$$ return Minecraft.getInstance().hasShiftDown();
        //#else
        return Screen.hasShiftDown();
        //#endif
    }

    public static boolean isAltDown() {
        //#if MC >= 12109
        //$$ return Minecraft.getInstance().hasAltDown();
        //#else
        return Screen.hasAltDown();
        //#endif
    }

    // =========================================================================
    // Auto-managed widgets (rendered after onRender, receive input before the on* hooks)
    // =========================================================================
    private final java.util.List<RenderiumWidget> renderiumWidgets = new java.util.ArrayList<RenderiumWidget>();

    protected <T extends RenderiumWidget> T addRenderiumWidget(T widget) {
        if (widget != null && !renderiumWidgets.contains(widget)) renderiumWidgets.add(widget);
        return widget;
    }

    protected void removeRenderiumWidget(RenderiumWidget widget) {
        renderiumWidgets.remove(widget);
    }

    protected void clearRenderiumWidgets() {
        renderiumWidgets.clear();
    }

    protected java.util.List<RenderiumWidget> getRenderiumWidgets() {
        return renderiumWidgets;
    }

    /** Plain widgets first, then widgets with an open overlay, so popups always float on top. */
    protected void renderManagedWidgets(RenderiumGui gui, int mx, int my, float pt) {
        for (int i = 0; i < renderiumWidgets.size(); i++) {
            RenderiumWidget w = renderiumWidgets.get(i);
            if (!w.hasOverlay()) w.render(gui, mx, my, pt);
        }
        for (int i = 0; i < renderiumWidgets.size(); i++) {
            RenderiumWidget w = renderiumWidgets.get(i);
            if (w.hasOverlay()) w.render(gui, mx, my, pt);
        }
    }

    private boolean managedMouseClicked(double mx, double my, int button) {
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            RenderiumWidget w = renderiumWidgets.get(i);
            if (w.hasOverlay() && w.mouseClicked(mx, my, button)) return true;
        }
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            RenderiumWidget w = renderiumWidgets.get(i);
            if (!w.hasOverlay() && w.mouseClicked(mx, my, button)) return true;
        }
        return false;
    }

    private boolean managedMouseReleased(double mx, double my, int button) {
        boolean any = false;
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            if (renderiumWidgets.get(i).mouseReleased(mx, my, button)) any = true;
        }
        return any;
    }

    private boolean managedMouseDragged(double mx, double my, int button, double dx, double dy) {
        boolean any = false;
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            if (renderiumWidgets.get(i).mouseDragged(mx, my, button, dx, dy)) any = true;
        }
        return any;
    }

    private boolean managedMouseScrolled(double mx, double my, double delta) {
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            RenderiumWidget w = renderiumWidgets.get(i);
            if (w.hasOverlay() && w.mouseScrolled(mx, my, delta)) return true;
        }
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            RenderiumWidget w = renderiumWidgets.get(i);
            if (!w.hasOverlay() && w.mouseScrolled(mx, my, delta)) return true;
        }
        return false;
    }

    private boolean managedKeyPressed(int keyCode, int scanCode, int modifiers) {
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            if (renderiumWidgets.get(i).keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return false;
    }

    private boolean managedCharTyped(char codePoint, int modifiers) {
        for (int i = renderiumWidgets.size() - 1; i >= 0; i--) {
            if (renderiumWidgets.get(i).charTyped(codePoint, modifiers)) return true;
        }
        return false;
    }

    // =========================================================================
    // Rendering Bridge (1.16.5 - 26.3+)
    // =========================================================================
    //#if MC >= 260400
    //$$ @Override
    //$$ public void extractBackground(GuiGraphicsExtractor graphics) {
    //$$     onRenderBackground(RenderiumGui.of(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    //$$ }
    //$$
    //$$ @Override
    //$$ public void extractRenderState(GuiGraphicsExtractor graphics) {
    //$$     super.extractRenderState(graphics);
    //$$     RenderiumGui gui = RenderiumGui.of(graphics);
    //$$     onRender(gui, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    //$$     renderManagedWidgets(gui, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    //$$ }
    //#elseif MC >= 260100
    //$$ @Override
    //$$ public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
    //$$     onRenderBackground(RenderiumGui.of(graphics), mouseX, mouseY, partialTicks);
    //$$ }
    //$$
    //$$ @Override
    //$$ public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
    //$$     super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
    //$$     RenderiumGui gui = RenderiumGui.of(graphics);
    //$$     onRender(gui, mouseX, mouseY, partialTicks);
    //$$     renderManagedWidgets(gui, mouseX, mouseY, partialTicks);
    //$$ }
    //#elseif MC >= 12002
    //$$ @Override
    //$$ public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    //$$     onRenderBackground(RenderiumGui.of(graphics), mouseX, mouseY, partialTicks);
    //$$ }
    //$$
    //$$ @Override
    //$$ public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    //$$     super.render(graphics, mouseX, mouseY, partialTicks);
    //$$     RenderiumGui gui = RenderiumGui.of(graphics);
    //$$     onRender(gui, mouseX, mouseY, partialTicks);
    //$$     renderManagedWidgets(gui, mouseX, mouseY, partialTicks);
    //$$ }
    //#elseif MC >= 12000
    //$$ @Override
    //$$ public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    //$$     RenderiumGui gui = RenderiumGui.of(graphics);
    //$$     onRenderBackground(gui, mouseX, mouseY, partialTicks);
    //$$     super.render(graphics, mouseX, mouseY, partialTicks);
    //$$     onRender(gui, mouseX, mouseY, partialTicks);
    //$$     renderManagedWidgets(gui, mouseX, mouseY, partialTicks);
    //$$ }
    //#else
    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        RenderiumGui gui = RenderiumGui.of(poseStack);
        onRenderBackground(gui, mouseX, mouseY, partialTicks);
        super.render(poseStack, mouseX, mouseY, partialTicks);
        onRender(gui, mouseX, mouseY, partialTicks);
        renderManagedWidgets(gui, mouseX, mouseY, partialTicks);
    }
    //#endif

    // =========================================================================
    // Input Event Bridge (1.16.5 - 26.3+)
    // =========================================================================
    //#if MC >= 12109
    //$$ @Override
    //$$ public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
    //$$     int btn = RenderiumKeys.normalizeMouseButton(event.button());
    //$$     if (managedMouseClicked(event.x(), event.y(), btn)) return true;
    //$$     if (onMouseClicked(event.x(), event.y(), btn)) return true;
    //$$     return super.mouseClicked(event, isDoubleClick);
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean mouseReleased(MouseButtonEvent event) {
    //$$     int btn = RenderiumKeys.normalizeMouseButton(event.button());
    //$$     boolean managed = managedMouseReleased(event.x(), event.y(), btn);
    //$$     if (onMouseReleased(event.x(), event.y(), btn) || managed) return true;
    //$$     return super.mouseReleased(event);
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
    //$$     int btn = RenderiumKeys.normalizeMouseButton(event.button());
    //$$     boolean managed = managedMouseDragged(event.x(), event.y(), btn, dx, dy);
    //$$     if (onMouseDragged(event.x(), event.y(), btn, dx, dy) || managed) return true;
    //$$     return super.mouseDragged(event, dx, dy);
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    //$$     if (managedMouseScrolled(mouseX, mouseY, scrollY)) return true;
    //$$     if (onMouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true;
    //$$     return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean keyPressed(KeyEvent event) {
    //#if MC >= 260300
    //$$     int scan = event.keycode();
    //#else
    //$$     int scan = event.scancode();
    //#endif
    //$$     int mods = RenderiumKeys.normalizeModifiers(event.modifiers());
    //$$     if (managedKeyPressed(event.key(), scan, mods)) return true;
    //$$     if (onKeyPressed(event.key(), scan, mods)) return true;
    //$$     return super.keyPressed(event);
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean keyReleased(KeyEvent event) {
    //#if MC >= 260300
    //$$     int scan = event.keycode();
    //#else
    //$$     int scan = event.scancode();
    //#endif
    //$$     int mods = RenderiumKeys.normalizeModifiers(event.modifiers());
    //$$     if (onKeyReleased(event.key(), scan, mods)) return true;
    //$$     return super.keyReleased(event);
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean charTyped(CharacterEvent event) {
    //$$     // Supplementary code points (emoji etc.) are delivered as surrogate pairs, like older versions do.
    //$$     boolean handled = false;
    //$$     for (char ch : Character.toChars(event.codepoint())) {
    //$$         if (managedCharTyped(ch, 0) || onCharTyped(ch, 0)) handled = true;
    //$$     }
    //$$     if (handled) return true;
    //$$     return super.charTyped(event);
    //$$ }
    //#else
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (managedMouseClicked(mouseX, mouseY, button)) return true;
        if (onMouseClicked(mouseX, mouseY, button)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean managed = managedMouseReleased(mouseX, mouseY, button);
        if (onMouseReleased(mouseX, mouseY, button) || managed) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        boolean managed = managedMouseDragged(mouseX, mouseY, button, dx, dy);
        if (onMouseDragged(mouseX, mouseY, button, dx, dy) || managed) return true;
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    //#if MC >= 12002
    //$$ @Override
    //$$ public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    //$$     if (managedMouseScrolled(mouseX, mouseY, scrollY)) return true;
    //$$     if (onMouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true;
    //$$     return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    //$$ }
    //#else
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (managedMouseScrolled(mouseX, mouseY, delta)) return true;
        if (onMouseScrolled(mouseX, mouseY, 0.0, delta)) return true;
        return super.mouseScrolled(mouseX, mouseY, delta);
    }
    //#endif

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (managedKeyPressed(keyCode, scanCode, modifiers)) return true;
        if (onKeyPressed(keyCode, scanCode, modifiers)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (onKeyReleased(keyCode, scanCode, modifiers)) return true;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (managedCharTyped(codePoint, modifiers)) return true;
        if (onCharTyped(codePoint, modifiers)) return true;
        return super.charTyped(codePoint, modifiers);
    }
    //#endif
}
