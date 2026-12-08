package krw.mods.renderium;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

//#if MC >= 260400
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.GuiPipeline;
//#elseif MC >= 260100
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//#elseif MC >= 12106
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//#elseif MC >= 12102
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.renderer.RenderType;
//#elseif MC >= 12000
//$$ import net.minecraft.client.gui.GuiGraphics;
//#else
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
//#endif

/**
 * Unified 2D GUI rendering context spanning Minecraft 1.16.5 through 26.3+.
 * Abstracts PoseStack (1.16-1.19), GuiGraphics (1.20-1.21.11), and GuiGraphicsExtractor (26.1+).
 */
public final class RenderiumGui {
    //#if MC >= 260100
    //$$ private final GuiGraphicsExtractor handle;
    //$$ private RenderiumGui(GuiGraphicsExtractor handle) { this.handle = handle; }
    //$$ public static RenderiumGui of(GuiGraphicsExtractor handle) { return new RenderiumGui(handle); }
    //$$ public GuiGraphicsExtractor raw() { return this.handle; }
    //#elseif MC >= 12000
    //$$ private final GuiGraphics handle;
    //$$ private RenderiumGui(GuiGraphics handle) { this.handle = handle; }
    //$$ public static RenderiumGui of(GuiGraphics handle) { return new RenderiumGui(handle); }
    //$$ public GuiGraphics raw() { return this.handle; }
    //#else
    private static final class LegacyGuiHelper extends GuiComponent {
        void drawGradient(PoseStack ps, int x1, int y1, int x2, int y2, int topArgb, int bottomArgb) {
            this.fillGradient(ps, x1, y1, x2, y2, topArgb, bottomArgb);
        }
    }
    private static final LegacyGuiHelper LEGACY_HELPER = new LegacyGuiHelper();

    private final PoseStack handle;
    private RenderiumGui(PoseStack handle) { this.handle = handle; }
    public static RenderiumGui of(PoseStack handle) { return new RenderiumGui(handle); }
    public PoseStack raw() { return this.handle; }
    //#endif

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    /** Ensures RGB-only colors (0x00RRGGBB) get full alpha 0xFF000000 so 1.21.6+ text never renders invisible. */
    public static int ensureOpaqueIfNoAlpha(int color) {
        return (color & 0xFF000000) == 0 ? (color | 0xFF000000) : color;
    }

    public int textWidth(String text) {
        return font().width(text);
    }

    public int textWidth(Component comp) {
        return font().width(comp);
    }

    public int fontHeight() {
        return font().lineHeight;
    }

    // =========================================================================
    // Transforms & Layering
    // =========================================================================
    public void push() {
        //#if MC >= 12106
        //$$ handle.pose().pushMatrix();
        //#elseif MC >= 12000
        //$$ handle.pose().pushPose();
        //#else
        handle.pushPose();
        //#endif
    }

    public void pop() {
        //#if MC >= 12106
        //$$ handle.pose().popMatrix();
        //#elseif MC >= 12000
        //$$ handle.pose().popPose();
        //#else
        handle.popPose();
        //#endif
    }

    public void translate(float x, float y) {
        //#if MC >= 12106
        //$$ handle.pose().translate(x, y);
        //#elseif MC >= 12000
        //$$ handle.pose().translate(x, y, 0.0F);
        //#else
        handle.translate(x, y, 0.0D);
        //#endif
    }

    public void scale(float sx, float sy) {
        //#if MC >= 12106
        //$$ handle.pose().scale(sx, sy);
        //#elseif MC >= 12000
        //$$ handle.pose().scale(sx, sy, 1.0F);
        //#else
        handle.scale(sx, sy, 1.0F);
        //#endif
    }

    public void rotate(float radians) {
        //#if MC >= 12106
        //$$ handle.pose().rotate(radians);
        //#elseif MC >= 12000
        //$$ handle.pose().mulPose(com.mojang.math.Axis.ZP.rotation(radians));
        //#elseif MC >= 11903
        //$$ handle.mulPose(com.mojang.math.Axis.ZP.rotation(radians));
        //#else
        handle.mulPose(com.mojang.math.Vector3f.ZP.rotation(radians));
        //#endif
    }

    /** Moves subsequent draws onto a higher GUI layer (nextStratum on 1.21.6+, Z-translate on older versions). */
    public void nextLayer(float legacyZOffset) {
        //#if MC >= 12106
        //$$ handle.nextStratum();
        //#elseif MC >= 12000
        //$$ handle.pose().translate(0.0F, 0.0F, legacyZOffset);
        //#else
        handle.translate(0.0D, 0.0D, legacyZOffset);
        //#endif
    }

    // =========================================================================
    // Scissor Clipping (GUI-scaled coordinates across all MC versions)
    // =========================================================================
    public void enableScissor(int guiX, int guiY, int guiW, int guiH) {
        //#if MC >= 12000
        //$$ handle.enableScissor(guiX, guiY, guiX + guiW, guiY + guiH);
        //#else
        Minecraft mc = Minecraft.getInstance();
        double scale = mc.getWindow().getGuiScale();
        int fbHeight = mc.getWindow().getHeight();
        int sx = (int) Math.round(guiX * scale);
        int sw = Math.max(0, (int) Math.round(guiW * scale));
        int sh = Math.max(0, (int) Math.round(guiH * scale));
        int sy = Math.max(0, fbHeight - (int) Math.round((guiY + guiH) * scale));
        //#if MC >= 11700
        //$$ RenderSystem.enableScissor(sx, sy, sw, sh);
        //#else
        // RenderSystem.enableScissor/disableScissor only exist from 1.16.4; raw GL works on every 1.16.x.
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(sx, sy, sw, sh);
        //#endif
        //#endif
    }

    public void disableScissor() {
        //#if MC >= 12000
        //$$ handle.disableScissor();
        //#else
        //#if MC >= 11700
        //$$ RenderSystem.disableScissor();
        //#else
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        //#endif
        //#endif
    }

    // =========================================================================
    // Rectangles, Gradients & Borders
    // =========================================================================
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        //#if MC >= 12000
        //$$ handle.fill(x1, y1, x2, y2, argb);
        //#else
        GuiComponent.fill(handle, x1, y1, x2, y2, argb);
        //#endif
    }

    public void fillRect(int x, int y, int w, int h, int argb) {
        fill(x, y, x + w, y + h, argb);
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int topArgb, int bottomArgb) {
        //#if MC >= 12000
        //$$ handle.fillGradient(x1, y1, x2, y2, topArgb, bottomArgb);
        //#else
        LEGACY_HELPER.drawGradient(handle, x1, y1, x2, y2, topArgb, bottomArgb);
        //#endif
    }

    /** Left-to-right ARGB gradient (alpha included) over [x1, x2) built from 1px vertical strips. */
    public void fillHorizontalGradient(int x1, int y1, int x2, int y2, int leftArgb, int rightArgb) {
        int w = x2 - x1;
        if (w <= 0 || y2 <= y1) return;
        for (int i = 0; i < w; i++) {
            float t = w == 1 ? 0.0F : (float) i / (float) (w - 1);
            int a = lerpChannel(leftArgb, rightArgb, 24, t);
            int r = lerpChannel(leftArgb, rightArgb, 16, t);
            int g = lerpChannel(leftArgb, rightArgb, 8, t);
            int b = lerpChannel(leftArgb, rightArgb, 0, t);
            fill(x1 + i, y1, x1 + i + 1, y2, (a << 24) | (r << 16) | (g << 8) | b);
        }
    }

    private static int lerpChannel(int from, int to, int shift, float t) {
        int c0 = (from >>> shift) & 0xFF;
        int c1 = (to >>> shift) & 0xFF;
        return Math.max(0, Math.min(255, Math.round(c0 + (c1 - c0) * t)));
    }

    public void drawBorder(int x, int y, int w, int h, int thickness, int argb) {
        if (thickness <= 0 || w <= 0 || h <= 0) return;
        if (w <= thickness * 2 || h <= thickness * 2) {
            // Too small for a hollow frame: single fill avoids double-blending overlapping edges.
            fill(x, y, x + w, y + h, argb);
            return;
        }
        fill(x, y, x + w, y + thickness, argb);
        fill(x, y + h - thickness, x + w, y + h, argb);
        fill(x, y + thickness, x + thickness, y + h - thickness, argb);
        fill(x + w - thickness, y + thickness, x + w, y + h - thickness, argb);
    }

    public void drawTooltipBox(int x, int y, int w, int h, float alpha) {
        int bgA = (int) (0xF0 * alpha) << 24;
        int bdA = (int) (0x50 * alpha) << 24;
        int bg = bgA | 0x100010;
        int b1 = bdA | 0x5000FF;
        int b2 = bdA | 0x28007F;
        fill(x + 1, y, x + w - 1, y + h, bg);
        fill(x, y + 1, x + 1, y + h - 1, bg);
        fill(x + w - 1, y + 1, x + w, y + h - 1, bg);
        fill(x + 1, y, x + w - 1, y + 1, b1);
        fill(x + 1, y + h - 1, x + w - 1, y + h, b2);
        fillGradient(x, y + 1, x + 1, y + h - 1, b1, b2);
        fillGradient(x + w - 1, y + 1, x + w, y + h - 1, b1, b2);
    }

    // =========================================================================
    // Texture & Sprite Blitting (with ARGB tinting across all versions)
    // =========================================================================
    public void blit(RenderiumId tex, int x, int y, int drawW, int drawH,
                     float u, float v, int regionW, int regionH, int texW, int texH, int argbTint) {
        //#if MC >= 260400
        //$$ handle.blit(GuiPipeline.TEXTURED, tex.unwrap(), x, y, u, v, drawW, drawH, regionW, regionH, texW, texH, argbTint);
        //#elseif MC >= 12106
        //$$ handle.blit(RenderPipelines.GUI_TEXTURED, tex.unwrap(), x, y, u, v, drawW, drawH, regionW, regionH, texW, texH, argbTint);
        //#elseif MC >= 12102
        //$$ handle.blit(RenderType::guiTextured, tex.unwrap(), x, y, u, v, drawW, drawH, regionW, regionH, texW, texH, argbTint);
        //#elseif MC >= 12000
        //$$ float a = ((argbTint >>> 24) & 0xFF) / 255.0F;
        //$$ float r = ((argbTint >>> 16) & 0xFF) / 255.0F;
        //$$ float g = ((argbTint >>> 8) & 0xFF) / 255.0F;
        //$$ float b = (argbTint & 0xFF) / 255.0F;
        //$$ RenderSystem.enableBlend();
        //$$ RenderSystem.defaultBlendFunc();
        //$$ RenderSystem.setShaderColor(r, g, b, a);
        //$$ handle.blit(tex.unwrap(), x, y, drawW, drawH, u, v, regionW, regionH, texW, texH);
        //$$ RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        //#elseif MC >= 11700
        //$$ float a = ((argbTint >>> 24) & 0xFF) / 255.0F;
        //$$ float r = ((argbTint >>> 16) & 0xFF) / 255.0F;
        //$$ float g = ((argbTint >>> 8) & 0xFF) / 255.0F;
        //$$ float b = (argbTint & 0xFF) / 255.0F;
        //$$ RenderSystem.enableBlend();
        //$$ RenderSystem.defaultBlendFunc();
        //$$ RenderSystem.setShaderTexture(0, tex.unwrap());
        //$$ RenderSystem.setShaderColor(r, g, b, a);
        //$$ GuiComponent.blit(handle, x, y, drawW, drawH, u, v, regionW, regionH, texW, texH);
        //$$ RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        //#else
        float a = ((argbTint >>> 24) & 0xFF) / 255.0F;
        float r = ((argbTint >>> 16) & 0xFF) / 255.0F;
        float g = ((argbTint >>> 8) & 0xFF) / 255.0F;
        float b = (argbTint & 0xFF) / 255.0F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Minecraft.getInstance().getTextureManager().bind(tex.unwrap());
        RenderSystem.color4f(r, g, b, a);
        // 1.16.5 GuiComponent.innerBlit re-enables GL_ALPHA_TEST with default 0.1 cutoff,
        // which clips subtle (<10%) translucent pixels. Lowering alphaFunc to 0.003 keeps all alpha >= 1.
        RenderSystem.alphaFunc(516, 0.003F);
        GuiComponent.blit(handle, x, y, drawW, drawH, u, v, regionW, regionH, texW, texH);
        RenderSystem.defaultAlphaFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        //#endif
    }

    public void blitFull(RenderiumId tex, int x, int y, int drawW, int drawH, int argbTint) {
        blit(tex, x, y, drawW, drawH, 0.0F, 0.0F, drawW, drawH, drawW, drawH, argbTint);
    }

    public void blitFull(RenderiumId tex, int x, int y, int drawW, int drawH) {
        blitFull(tex, x, y, drawW, drawH, 0xFFFFFFFF);
    }

    public void blitSprite(RenderiumId sprite, int x, int y, int w, int h, int argbTint) {
        //#if MC >= 260400
        //$$ handle.blitSprite(GuiPipeline.TEXTURED, sprite.unwrap(), x, y, w, h, argbTint);
        //#elseif MC >= 12106
        //$$ handle.blitSprite(RenderPipelines.GUI_TEXTURED, sprite.unwrap(), x, y, w, h, argbTint);
        //#elseif MC >= 12102
        //$$ handle.blitSprite(RenderType::guiTextured, sprite.unwrap(), x, y, w, h, argbTint);
        //#elseif MC >= 12002
        //$$ float a = ((argbTint >>> 24) & 0xFF) / 255.0F;
        //$$ float r = ((argbTint >>> 16) & 0xFF) / 255.0F;
        //$$ float g = ((argbTint >>> 8) & 0xFF) / 255.0F;
        //$$ float b = (argbTint & 0xFF) / 255.0F;
        //$$ RenderSystem.enableBlend();
        //$$ RenderSystem.defaultBlendFunc();
        //$$ RenderSystem.setShaderColor(r, g, b, a);
        //$$ handle.blitSprite(sprite.unwrap(), x, y, w, h);
        //$$ RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        //#else
        blitFull(sprite, x, y, w, h, argbTint);
        //#endif
    }

    // =========================================================================
    // Text Rendering (ARGB-safe across 1.16.5 - 26.3+)
    // =========================================================================
    public void drawText(String text, int x, int y, int color, boolean shadow) {
        int argb = ensureOpaqueIfNoAlpha(color);
        //#if MC >= 260100
        //$$ handle.text(font(), text, x, y, argb, shadow);
        //#elseif MC >= 12000
        //$$ handle.drawString(font(), text, x, y, argb, shadow);
        //#else
        if (shadow) {
            font().drawShadow(handle, text, x, y, argb);
        } else {
            font().draw(handle, text, x, y, argb);
        }
        //#endif
    }

    public void drawText(Component text, int x, int y, int color, boolean shadow) {
        int argb = ensureOpaqueIfNoAlpha(color);
        //#if MC >= 260100
        //$$ handle.text(font(), text, x, y, argb, shadow);
        //#elseif MC >= 12000
        //$$ handle.drawString(font(), text, x, y, argb, shadow);
        //#else
        if (shadow) {
            font().drawShadow(handle, text, x, y, argb);
        } else {
            font().draw(handle, text, x, y, argb);
        }
        //#endif
    }

    // FormattedCharSequence does not exist before 1.16.2 (1.16 / 1.16.1 wrap text as FormattedText).
    //#if MC >= 11602
    public void drawText(net.minecraft.util.FormattedCharSequence line, int x, int y, int color, boolean shadow) {
        int argb = ensureOpaqueIfNoAlpha(color);
        //#if MC >= 260100
        //$$ handle.text(font(), line, x, y, argb, shadow);
        //#elseif MC >= 12000
        //$$ handle.drawString(font(), line, x, y, argb, shadow);
        //#else
        if (shadow) {
            font().drawShadow(handle, line, x, y, argb);
        } else {
            font().draw(handle, line, x, y, argb);
        }
        //#endif
    }
    //#endif

    /**
     * Draws text with a fractional alpha. Returns without drawing when alpha is ~0, because vanilla promotes
     * a zero alpha channel to opaque (a fading-out label would flash solid for one frame). The alpha byte is
     * kept >= 4 so {@code Font.adjustColor} (< 1.21.6) never treats it as "no alpha".
     */
    public void drawTextWithAlpha(String text, int x, int y, int rgb, float alpha, boolean shadow) {
        int argb = alphaColor(rgb, alpha);
        if (argb == 0) return;
        drawText(text, x, y, argb, shadow);
    }

    public void drawTextWithAlpha(Component text, int x, int y, int rgb, float alpha, boolean shadow) {
        int argb = alphaColor(rgb, alpha);
        if (argb == 0) return;
        drawText(text, x, y, argb, shadow);
    }

    /** Returns 0 when the text should not be drawn at all. */
    private static int alphaColor(int rgb, float alpha) {
        float al = Math.max(0.0F, Math.min(1.0F, alpha));
        if (al <= 0.02F) return 0;
        int a = Math.max(4, Math.min(255, Math.round(al * 255.0F)));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    /** Draws word-wrapped text; returns the total pixel height drawn. */
    public int drawTextWrapped(String text, int x, int y, int maxWidth, int color, boolean shadow) {
        return drawTextWrapped(RenderiumText.literal(text), x, y, maxWidth, color, shadow);
    }

    public int drawTextWrapped(Component text, int x, int y, int maxWidth, int color, boolean shadow) {
        //#if MC >= 11602
        List<net.minecraft.util.FormattedCharSequence> lines = font().split(text, Math.max(1, maxWidth));
        //#else
        //$$ List<net.minecraft.network.chat.FormattedText> lines = font().split(text, Math.max(1, maxWidth));
        //#endif
        int step = fontHeight();
        int cy = y;
        for (int i = 0; i < lines.size(); i++) {
            //#if MC >= 11602
            drawText(lines.get(i), x, cy, color, shadow);
            //#else
            //$$ int argb = ensureOpaqueIfNoAlpha(color);
            //$$ if (shadow) {
            //$$     font().drawShadow(handle, lines.get(i), x, cy, argb);
            //$$ } else {
            //$$     font().draw(handle, lines.get(i), x, cy, argb);
            //$$ }
            //#endif
            cy += step;
        }
        return lines.size() * step;
    }

    public int wrappedTextHeight(String text, int maxWidth) {
        return wrappedTextHeight(RenderiumText.literal(text), maxWidth);
    }

    public int wrappedTextHeight(Component text, int maxWidth) {
        return font().split(text, Math.max(1, maxWidth)).size() * fontHeight();
    }

    public void drawCenteredText(String text, int centerX, int y, int color, boolean shadow) {
        int x = centerX - textWidth(text) / 2;
        drawText(text, x, y, color, shadow);
    }

    public void drawCenteredText(Component text, int centerX, int y, int color, boolean shadow) {
        int x = centerX - textWidth(text) / 2;
        drawText(text, x, y, color, shadow);
    }

    // =========================================================================
    // Tooltips & Fake Items
    // =========================================================================
    public void drawTooltip(String line, int mouseX, int mouseY) {
        drawTooltip(Collections.singletonList(RenderiumText.literal(line)), mouseX, mouseY);
    }

    public void drawTooltip(List<Component> lines, int mouseX, int mouseY) {
        if (lines == null || lines.isEmpty()) return;
        //#if MC >= 12106
        //$$ handle.setComponentTooltipForNextFrame(font(), lines, mouseX, mouseY);
        //#elseif MC >= 12000
        //$$ handle.renderComponentTooltip(font(), lines, mouseX, mouseY);
        //#else
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            //#if MC >= 11602
            screen.renderComponentTooltip(handle, lines, mouseX, mouseY);
            //#else
            //$$ screen.renderTooltip(handle, lines, mouseX, mouseY);
            //#endif
        }
        //#endif
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        //#if MC >= 260100
        //$$ handle.fakeItem(stack, x, y);
        //#elseif MC >= 12000
        //$$ handle.renderFakeItem(stack, x, y);
        //#elseif MC >= 11904
        //$$ Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(handle, stack, x, y);
        //#else
        Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(stack, x, y);
        //#endif
    }

    // =========================================================================
    // Zero-Tesselator 2D Vector Primitives (works identically on 1.16.5 & 26.3!)
    // =========================================================================
    public void drawLine(int x0, int y0, int x1, int y1, int argb) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int x = x0;
        int y = y0;
        while (true) {
            fill(x, y, x + 1, y + 1, argb);
            if (x == x1 && y == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }

    public void drawPolyline(int[] xs, int[] ys, int count, boolean closed, int argb) {
        if (xs == null || ys == null || count < 2) return;
        for (int i = 0; i < count - 1; i++) {
            drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1], argb);
        }
        if (closed && count > 2) {
            drawLine(xs[count - 1], ys[count - 1], xs[0], ys[0], argb);
        }
    }

    public void drawCircleOutline(int cx, int cy, int radius, int argb) {
        if (radius <= 0) {
            fill(cx, cy, cx + 1, cy + 1, argb);
            return;
        }
        int x = radius;
        int y = 0;
        int err = 1 - x;
        while (x >= y) {
            // Guards keep every pixel stamped exactly once (no double-blend of translucent outlines).
            plot(cx + x, cy + y, argb);
            if (x != 0) plot(cx - x, cy + y, argb);
            if (y != 0) {
                plot(cx + x, cy - y, argb);
                if (x != 0) plot(cx - x, cy - y, argb);
            }
            if (x != y) {
                plot(cx + y, cy + x, argb);
                if (y != 0) plot(cx - y, cy + x, argb);
                if (x != 0) {
                    plot(cx + y, cy - x, argb);
                    if (y != 0) plot(cx - y, cy - x, argb);
                }
            }
            y++;
            if (err < 0) {
                err += 2 * y + 1;
            } else {
                x--;
                err += 2 * (y - x + 1);
            }
        }
    }

    private void plot(int x, int y, int argb) {
        fill(x, y, x + 1, y + 1, argb);
    }

    // =========================================================================
    // Filled Shapes, Dashed Rects, Thick Lines (scanline spans, zero Tesselator)
    // =========================================================================
    public void fillCircle(int cx, int cy, int radius, int argb) {
        if (radius <= 0) {
            plot(cx, cy, argb);
            return;
        }
        for (int dy = -radius; dy <= radius; dy++) {
            int dx = (int) Math.round(Math.sqrt((double) radius * radius - (double) dy * dy));
            fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, argb);
        }
    }

    public void fillEllipse(int cx, int cy, int rx, int ry, int argb) {
        if (rx <= 0 || ry <= 0) {
            fill(cx - Math.max(0, rx), cy - Math.max(0, ry), cx + Math.max(0, rx) + 1, cy + Math.max(0, ry) + 1, argb);
            return;
        }
        for (int dy = -ry; dy <= ry; dy++) {
            int dx = ellipseHalfWidth(rx, ry, dy);
            fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, argb);
        }
    }

    private static int ellipseHalfWidth(int rx, int ry, int dy) {
        double t = (double) dy / ry;
        double v = 1.0 - t * t;
        return v <= 0.0 ? 0 : (int) Math.round(rx * Math.sqrt(v));
    }

    public void drawEllipseOutline(int cx, int cy, int rx, int ry, int argb) {
        if (rx <= 0 || ry <= 0) {
            fill(cx - Math.max(0, rx), cy - Math.max(0, ry), cx + Math.max(0, rx) + 1, cy + Math.max(0, ry) + 1, argb);
            return;
        }
        for (int dy = 0; dy <= ry; dy++) {
            int a = ellipseHalfWidth(rx, ry, dy);
            int b = dy < ry ? ellipseHalfWidth(rx, ry, dy + 1) : 0;
            for (int sign = -1; sign <= 1; sign += 2) {
                if (dy == 0 && sign == 1) break;
                int yy = cy + sign * dy;
                if (b == 0) {
                    fill(cx - a, yy, cx + a + 1, yy + 1, argb);
                } else {
                    fill(cx + b, yy, cx + a + 1, yy + 1, argb);
                    fill(cx - a, yy, cx - b + 1, yy + 1, argb);
                }
            }
        }
    }

    /** Horizontal inset (in pixels) of row {@code row} (0 = outermost) of a rounded corner with radius r. */
    private static int cornerInset(int r, int row) {
        if (row >= r) return 0;
        double dy = r - row - 0.5;
        double dx = Math.sqrt((double) r * r - dy * dy);
        return (int) Math.round(r - dx);
    }

    public void fillRoundedRect(int x, int y, int w, int h, int radius, int argb) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            fill(x, y, x + w, y + h, argb);
            return;
        }
        for (int i = 0; i < r; i++) {
            int inset = cornerInset(r, i);
            fill(x + inset, y + i, x + w - inset, y + i + 1, argb);
            fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, argb);
        }
        if (h - 2 * r > 0) {
            fill(x, y + r, x + w, y + h - r, argb);
        }
    }

    public void drawRoundedBorder(int x, int y, int w, int h, int radius, int argb) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            drawBorder(x, y, w, h, 1, argb);
            return;
        }
        int a0 = cornerInset(r, 0);
        fill(x + a0, y, x + w - a0, y + 1, argb);
        fill(x + a0, y + h - 1, x + w - a0, y + h, argb);
        for (int i = 1; i < r; i++) {
            int a = cornerInset(r, i);
            int run = Math.max(1, cornerInset(r, i - 1) - a);
            fill(x + a, y + i, x + a + run, y + i + 1, argb);
            fill(x + w - a - run, y + i, x + w - a, y + i + 1, argb);
            fill(x + a, y + h - 1 - i, x + a + run, y + h - i, argb);
            fill(x + w - a - run, y + h - 1 - i, x + w - a, y + h - i, argb);
        }
        if (h - 2 * r > 0) {
            fill(x, y + r, x + 1, y + h - r, argb);
            fill(x + w - 1, y + r, x + w, y + h - r, argb);
        }
    }

    public void drawThickLine(int x0, int y0, int x1, int y1, int thickness, int argb) {
        if (thickness <= 1) {
            drawLine(x0, y0, x1, y1, argb);
            return;
        }
        int half = thickness / 2;
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int x = x0;
        int y = y0;
        // Consecutive square stamps overlap, so the union per pixel row is one contiguous span.
        // Collect it per row and fill each row once: translucent colors are never blended twice.
        int rowTop = Math.min(y0, y1) - half;
        int rows = dy + thickness;
        int[] minX = new int[rows];
        int[] maxX = new int[rows];
        for (int i = 0; i < rows; i++) {
            minX[i] = Integer.MAX_VALUE;
            maxX[i] = Integer.MIN_VALUE;
        }
        while (true) {
            for (int r = 0; r < thickness; r++) {
                int idx = y - half + r - rowTop;
                minX[idx] = Math.min(minX[idx], x - half);
                maxX[idx] = Math.max(maxX[idx], x - half + thickness);
            }
            if (x == x1 && y == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
        for (int i = 0; i < rows; i++) {
            if (minX[i] != Integer.MAX_VALUE) {
                fill(minX[i], rowTop + i, maxX[i], rowTop + i + 1, argb);
            }
        }
    }

    public void drawDashedRect(int x, int y, int w, int h, int dashLen, int argbA, int argbB) {
        drawDashedRect(x, y, w, h, dashLen, argbA, argbB, 0);
    }

    /** Dashed rect with a phase offset (increase over time for "marching ants"). */
    public void drawDashedRect(int x, int y, int w, int h, int dashLen, int argbA, int argbB, int phase) {
        if (w <= 0 || h <= 0) return;
        if (w < 2 || h < 2) {
            fill(x, y, x + w, y + h, argbA);
            return;
        }
        int dash = Math.max(1, dashLen);
        int pos = ((phase % (dash * 2)) + dash * 2) % (dash * 2);
        pos = dashRun(x, y, 1, 0, w, pos, dash, argbA, argbB);
        pos = dashRun(x + w - 1, y + 1, 0, 1, h - 1, pos, dash, argbA, argbB);
        pos = dashRun(x + w - 2, y + h - 1, -1, 0, w - 1, pos, dash, argbA, argbB);
        dashRun(x, y + h - 2, 0, -1, h - 2, pos, dash, argbA, argbB);
    }

    private int dashRun(int x, int y, int dx, int dy, int len, int pos, int dash, int a, int b) {
        int i = 0;
        while (i < len) {
            int p = pos + i;
            int run = Math.min(dash - (p % dash), len - i);
            int color = ((p / dash) & 1) == 0 ? a : b;
            int sx = x + dx * i;
            int sy = y + dy * i;
            int x0 = dx >= 0 ? sx : sx - run + 1;
            int y0 = dy >= 0 ? sy : sy - run + 1;
            int rw = dx != 0 ? run : 1;
            int rh = dy != 0 ? run : 1;
            fill(x0, y0, x0 + rw, y0 + rh, color);
            i += run;
        }
        return pos + len;
    }

    /** 1px black outer + 1px white inner border: readable on any background (replaces legacy XOR outlines). */
    public void drawContrastOutline(int x, int y, int w, int h) {
        drawBorder(x - 1, y - 1, w + 2, h + 2, 1, 0xFF000000);
        drawBorder(x, y, w, h, 1, 0xFFFFFFFF);
    }

    // =========================================================================
    // Tiled & 9-Slice Blitting
    // =========================================================================
    public void blitTiled(RenderiumId tex, int x, int y, int w, int h, int tileW, int tileH, int argbTint) {
        if (w <= 0 || h <= 0 || tileW <= 0 || tileH <= 0) return;
        for (int ty = 0; ty < h; ty += tileH) {
            int dh = Math.min(tileH, h - ty);
            for (int tx = 0; tx < w; tx += tileW) {
                int dw = Math.min(tileW, w - tx);
                blit(tex, x + tx, y + ty, dw, dh, 0.0F, 0.0F, dw, dh, tileW, tileH, argbTint);
            }
        }
    }

    /**
     * 9-slice blit. The source region is (u, v, srcW, srcH) inside a texW x texH texture;
     * {@code border} is the corner/edge size in source pixels.
     */
    public void blitNineSlice(RenderiumId tex, int x, int y, int w, int h, int u, int v, int srcW, int srcH,
                              int border, int texW, int texH, int argbTint) {
        if (w <= 0 || h <= 0 || srcW <= 0 || srcH <= 0) return;
        int b = Math.max(0, Math.min(border, Math.min(srcW, srcH) / 2));
        int bx = Math.min(b, w / 2);
        int by = Math.min(b, h / 2);
        int midDw = w - 2 * bx;
        int midDh = h - 2 * by;
        int midSw = srcW - 2 * b;
        int midSh = srcH - 2 * b;

        slice(tex, x, y, bx, by, u, v, b, b, texW, texH, argbTint);
        slice(tex, x + w - bx, y, bx, by, u + srcW - b, v, b, b, texW, texH, argbTint);
        slice(tex, x, y + h - by, bx, by, u, v + srcH - b, b, b, texW, texH, argbTint);
        slice(tex, x + w - bx, y + h - by, bx, by, u + srcW - b, v + srcH - b, b, b, texW, texH, argbTint);

        slice(tex, x + bx, y, midDw, by, u + b, v, midSw, b, texW, texH, argbTint);
        slice(tex, x + bx, y + h - by, midDw, by, u + b, v + srcH - b, midSw, b, texW, texH, argbTint);
        slice(tex, x, y + by, bx, midDh, u, v + b, b, midSh, texW, texH, argbTint);
        slice(tex, x + w - bx, y + by, bx, midDh, u + srcW - b, v + b, b, midSh, texW, texH, argbTint);

        slice(tex, x + bx, y + by, midDw, midDh, u + b, v + b, midSw, midSh, texW, texH, argbTint);
    }

    private void slice(RenderiumId tex, int dx, int dy, int dw, int dh, int u, int v, int sw, int sh,
                       int texW, int texH, int argbTint) {
        if (dw <= 0 || dh <= 0 || sw <= 0 || sh <= 0) return;
        blit(tex, dx, dy, dw, dh, (float) u, (float) v, sw, sh, texW, texH, argbTint);
    }
}
