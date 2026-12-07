package krw.mods.renderium;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

//#if MC >= 12102
//$$ import net.minecraft.client.gui.Font;
//$$ import net.minecraft.client.gui.components.toasts.ToastManager;
//#else
import net.minecraft.client.gui.components.toasts.ToastComponent;
//#endif

//#if MC >= 260100
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#elseif MC >= 12000
//$$ import net.minecraft.client.gui.GuiGraphics;
//#else
import com.mojang.blaze3d.vertex.PoseStack;
//#endif

/**
 * Unified Toast implementation spanning 1.16.5 through 26.3+.
 */
public class RenderiumToast implements Toast {
    private static final RenderiumId LEGACY_TOAST_TEX = RenderiumId.of("minecraft", "textures/gui/toasts.png");
    private static final RenderiumId MODERN_TOAST_SPRITE = RenderiumId.of("minecraft", "toast/advancement");

    private final Component title;
    private final Component message;
    private final ItemStack icon;
    private final long durationMs;
    private Visibility wantedVisibility = Visibility.SHOW;

    public RenderiumToast(String title, String message, ItemStack icon, long durationMs) {
        this.title = RenderiumText.literal(title);
        this.message = RenderiumText.literal(message);
        this.icon = icon != null ? icon : Renderium.displayItem(Items.PAINTING);
        this.durationMs = durationMs;
    }

    public static void show(String title, String message) {
        show(title, message, Renderium.displayItem(Items.PAINTING), 5000L);
    }

    public static void show(String title, String message, ItemStack icon, long durationMs) {
        Minecraft.getInstance().execute(() -> {
            RenderiumToast toast = new RenderiumToast(title, message, icon, durationMs);
            //#if MC >= 260200
            //$$ Minecraft.getInstance().gui.toastManager().addToast(toast);
            //#elseif MC >= 12102
            //$$ Minecraft.getInstance().getToastManager().addToast(toast);
            //#else
            Minecraft.getInstance().getToasts().addToast(toast);
            //#endif
        });
    }

    @Override
    public int width() {
        Minecraft mc = Minecraft.getInstance();
        return Math.max(160, 30 + Math.max(mc.font.width(this.title), mc.font.width(this.message)) + 10);
    }

    private void drawContents(RenderiumGui gui) {
        int w = this.width();
        int h = this.height();
        //#if MC >= 12002
        //$$ gui.blitSprite(MODERN_TOAST_SPRITE, 0, 0, w, h, 0xFFFFFFFF);
        //#else
        gui.blit(LEGACY_TOAST_TEX, 0, 0, 8, h, 0, 0, 8, h, 256, 256, 0xFFFFFFFF);
        gui.blit(LEGACY_TOAST_TEX, 8, 0, w - 16, h, 8, 0, 144, h, 256, 256, 0xFFFFFFFF);
        gui.blit(LEGACY_TOAST_TEX, w - 8, 0, 8, h, 152, 0, 8, h, 256, 256, 0xFFFFFFFF);
        //#endif
        gui.drawText(this.title, 30, 7, 0xFFFFFF00, false);
        gui.drawText(this.message, 30, 18, 0xFFFFFFFF, false);
        gui.renderFakeItem(this.icon, 8, 8);
    }

    //#if MC >= 260100
    //$$ @Override
    //$$ public Visibility getWantedVisibility() {
    //$$     return this.wantedVisibility;
    //$$ }
    //$$
    //$$ @Override
    //$$ public void update(ToastManager manager, long visibleTime) {
    //$$     this.wantedVisibility = visibleTime >= this.durationMs ? Visibility.HIDE : Visibility.SHOW;
    //$$ }
    //$$
    //$$ @Override
    //$$ public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long visibleTime) {
    //$$     drawContents(RenderiumGui.of(graphics));
    //$$ }
    //#elseif MC >= 12102
    //$$ @Override
    //$$ public Visibility getWantedVisibility() {
    //$$     return this.wantedVisibility;
    //$$ }
    //$$
    //$$ @Override
    //$$ public void update(ToastManager manager, long visibleTime) {
    //$$     this.wantedVisibility = visibleTime >= this.durationMs ? Visibility.HIDE : Visibility.SHOW;
    //$$ }
    //$$
    //$$ @Override
    //$$ public void render(GuiGraphics graphics, Font font, long visibleTime) {
    //$$     drawContents(RenderiumGui.of(graphics));
    //$$ }
    //#elseif MC >= 12000
    //$$ @Override
    //$$ public Visibility render(GuiGraphics graphics, ToastComponent toastComponent, long visibleTime) {
    //$$     drawContents(RenderiumGui.of(graphics));
    //$$     return visibleTime >= this.durationMs ? Visibility.HIDE : Visibility.SHOW;
    //$$ }
    //#else
    @Override
    public Visibility render(PoseStack poseStack, ToastComponent toastComponent, long visibleTime) {
        drawContents(RenderiumGui.of(poseStack));
        return visibleTime >= this.durationMs ? Visibility.HIDE : Visibility.SHOW;
    }
    //#endif
}
