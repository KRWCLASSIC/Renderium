package krw.mods.renderium;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
//#if MC >= 260400
//#else
import net.minecraft.client.renderer.texture.DynamicTexture;
//#endif

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Version-independent NativeImage, DynamicTexture, and framebuffer capture helpers (1.16.5 - 26.3+).
 */
public final class RenderiumTexture {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static RenderiumId whitePixelId = null;

    private RenderiumTexture() {}

    /** Sets a pixel using standard Java ARGB (0xAARRGGBB). */
    public static void setPixelArgb(NativeImage img, int x, int y, int argb) {
        //#if MC >= 12102
        //$$ img.setPixel(x, y, argb);
        //#else
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int abgr = (a << 24) | (b << 16) | (g << 8) | r;
        img.setPixelRGBA(x, y, abgr);
        //#endif
    }

    /** Reads a pixel as standard Java ARGB (0xAARRGGBB). */
    public static int getPixelArgb(NativeImage img, int x, int y) {
        //#if MC >= 12102
        //$$ return img.getPixel(x, y);
        //#else
        int abgr = img.getPixelRGBA(x, y);
        int a = (abgr >>> 24) & 0xFF;
        int b = (abgr >>> 16) & 0xFF;
        int g = (abgr >>> 8) & 0xFF;
        int r = abgr & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
        //#endif
    }

    public static void writeToFile(NativeImage img, File file) throws java.io.IOException {
        //#if MC >= 12100
        //$$ img.writeToFile(file.toPath());
        //#else
        img.writeToFile(file);
        //#endif
    }

    public static NativeImage fromBufferedImage(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                setPixelArgb(img, x, y, src.getRGB(x, y));
            }
        }
        return img;
    }

    //#if MC >= 260400
    //$$ /**
    //$$  * 26.4 removed DynamicTexture: textures are TextureProviders that hand out GPU handles. This adapter keeps the
    //$$  * CPU-side NativeImage next to its TextureResources so pixels can be edited and re-uploaded in place.
    //$$  */
    //$$ private static final class DynamicTexture {
    //$$     private final net.minecraft.client.renderer.texture.TextureResources resources;
    //$$     private NativeImage pixels;
    //$$
    //$$     DynamicTexture(String debugLabel, NativeImage image) {
    //$$         this.pixels = image;
    //$$         this.resources = net.minecraft.client.renderer.texture.TextureResources.from2dImage(() -> "renderium_" + debugLabel, image);
    //$$     }
    //$$
    //$$     NativeImage getPixels() { return pixels; }
    //$$
    //$$     void upload() {
    //$$         if (pixels != null) {
    //$$             pixels.writeToGpuTexture(com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder(), resources.texture());
    //$$         }
    //$$     }
    //$$
    //$$     /** Frees the CPU pixels only; the GPU handle is owned (and closed) by the TextureManager. */
    //$$     void close() {
    //$$         if (pixels != null) {
    //$$             pixels.close();
    //$$             pixels = null;
    //$$         }
    //$$     }
    //$$ }
    //$$
    //$$ private static final java.util.Map<net.minecraft.resources.Identifier, DynamicTexture> LIVE =
    //$$         new java.util.concurrent.ConcurrentHashMap<>();
    //$$
    //$$ private static void registerTexture(RenderiumId id, DynamicTexture tex) {
    //$$     DynamicTexture old = LIVE.put(id.unwrap(), tex);
    //$$     Minecraft.getInstance().getTextureManager().registerProvider(id.unwrap(),
    //$$             new net.minecraft.client.renderer.texture.ExternalTextureProvider(tex.resources));
    //$$     if (old != null && old != tex) old.close();
    //$$ }
    //#else
    private static void registerTexture(RenderiumId id, DynamicTexture tex) {
        Minecraft.getInstance().getTextureManager().register(id.unwrap(), tex);
    }
    //#endif

    private static DynamicTexture newTexture(String debugLabel, NativeImage image) {
        //#if MC >= 260400
        //$$ return new DynamicTexture(debugLabel, image);
        //#elseif MC >= 12105
        //$$ return new DynamicTexture(() -> "renderium_" + debugLabel, image);
        //#else
        return new DynamicTexture(image);
        //#endif
    }

    private static RenderiumId newDynamicId(String debugLabel) {
        return RenderiumId.of(Renderium.MOD_ID, "dyn/" + sanitize(debugLabel) + "_" + COUNTER.incrementAndGet());
    }

    public static RenderiumId registerDynamic(String debugLabel, NativeImage image) {
        RenderiumId loc = newDynamicId(debugLabel);
        registerTexture(loc, newTexture(debugLabel, image));
        return loc;
    }

    /** Copies every pixel of {@code src} into {@code dst} (same size required). */
    private static void copyPixels(NativeImage src, NativeImage dst) {
        int w = src.getWidth();
        int h = src.getHeight();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                setPixelArgb(dst, x, y, getPixelArgb(src, x, y));
            }
        }
    }

    /**
     * A DynamicTexture that can be updated in place. Same-size updates rewrite the existing pixels and re-upload
     * (no GPU reallocation); the {@link RenderiumId} stays valid even when the size changes.
     */
    public static final class DynamicHandle implements AutoCloseable {
        private final String label;
        private final RenderiumId id;
        private DynamicTexture texture;
        private int width;
        private int height;
        private boolean closed;

        private DynamicHandle(String label, RenderiumId id, DynamicTexture texture, int width, int height) {
            this.label = label;
            this.id = id;
            this.texture = texture;
            this.width = width;
            this.height = height;
        }

        public RenderiumId id() { return id; }
        public int width() { return width; }
        public int height() { return height; }
        public boolean isClosed() { return closed; }

        /** Updates from a BufferedImage (caller keeps ownership). */
        public void update(BufferedImage src) {
            if (closed || src == null) return;
            int w = src.getWidth();
            int h = src.getHeight();
            NativeImage pixels = texture.getPixels();
            if (w == width && h == height && pixels != null) {
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        setPixelArgb(pixels, x, y, src.getRGB(x, y));
                    }
                }
                texture.upload();
            } else {
                replace(fromBufferedImage(src));
            }
        }

        /** Updates from a NativeImage. The caller still owns {@code src} and must close it; it is only read here. */
        public void update(NativeImage src) {
            if (closed || src == null) return;
            int w = src.getWidth();
            int h = src.getHeight();
            NativeImage pixels = texture.getPixels();
            if (w == width && h == height && pixels != null) {
                copyPixels(src, pixels);
                texture.upload();
            } else {
                NativeImage copy = new NativeImage(NativeImage.Format.RGBA, w, h, true);
                copyPixels(src, copy);
                replace(copy);
            }
        }

        /** Registers a fresh texture under the same id; {@code owned} is handed to the new texture. */
        private void replace(NativeImage owned) {
            DynamicTexture old = texture;
            int w = owned.getWidth();
            int h = owned.getHeight();
            DynamicTexture fresh = newTexture(label, owned);
            registerTexture(id, fresh);
            // TextureManager.register already closes the replaced texture; only close it if still open.
            if (old != fresh && old.getPixels() != null) old.close();
            texture = fresh;
            width = w;
            height = h;
        }

        @Override
        public void close() {
            if (closed) return;
            closed = true;
            release(id);
        }
    }

    public static DynamicHandle createDynamic(String debugLabel, int width, int height) {
        return createDynamic(debugLabel, new NativeImage(NativeImage.Format.RGBA, width, height, true));
    }

    public static DynamicHandle createDynamic(String debugLabel, BufferedImage initial) {
        return createDynamic(debugLabel, fromBufferedImage(initial));
    }

    /** Takes ownership of {@code initial}. */
    public static DynamicHandle createDynamic(String debugLabel, NativeImage initial) {
        int w = initial.getWidth();
        int h = initial.getHeight();
        RenderiumId loc = newDynamicId(debugLabel);
        DynamicTexture tex = newTexture(debugLabel, initial);
        registerTexture(loc, tex);
        return new DynamicHandle(debugLabel, loc, tex, w, h);
    }

    public static RenderiumId registerDynamic(String debugLabel, BufferedImage image) {
        return registerDynamic(debugLabel, fromBufferedImage(image));
    }

    public static void release(RenderiumId id) {
        if (id == null) return;
        Minecraft.getInstance().getTextureManager().release(id.unwrap());
        //#if MC >= 260400
        //$$ DynamicTexture owned = LIVE.remove(id.unwrap());
        //$$ if (owned != null) owned.close();
        //#endif
    }

    public static RenderiumId getWhitePixel() {
        if (whitePixelId == null) {
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, 1, 1, false);
            setPixelArgb(img, 0, 0, 0xFFFFFFFF);
            whitePixelId = registerDynamic("white_pixel", img);
        }
        return whitePixelId;
    }

    /** Generates an HSV saturation/value square as a DynamicTexture (zero custom shaders needed). */
    public static RenderiumId createHsvSquareTexture(float hue, int size) {
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, size, size, false);
        for (int y = 0; y < size; y++) {
            float v = 1.0f - (float) y / Math.max(1, size - 1);
            for (int x = 0; x < size; x++) {
                float s = (float) x / Math.max(1, size - 1);
                int rgb = Color.HSBtoRGB(hue, s, v);
                setPixelArgb(img, x, y, 0xFF000000 | (rgb & 0x00FFFFFF));
            }
        }
        return registerDynamic("hsv_sq", img);
    }

    /** Generates a vertical rainbow hue bar as a DynamicTexture. */
    public static RenderiumId createHueBarTexture(int width, int height) {
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, width, height, false);
        for (int y = 0; y < height; y++) {
            float h = (float) y / Math.max(1, height - 1);
            int argb = 0xFF000000 | (Color.HSBtoRGB(h, 1.0f, 1.0f) & 0x00FFFFFF);
            for (int x = 0; x < width; x++) {
                setPixelArgb(img, x, y, argb);
            }
        }
        return registerDynamic("hue_bar", img);
    }

    /**
     * Captures the current main framebuffer across all MC versions (sync on < 1.21.5, async callback on >= 1.21.5).
     * Caller is responsible for closing the delivered {@link NativeImage}.
     */
    public static void captureFramebuffer(Consumer<NativeImage> callback) {
        Minecraft mc = Minecraft.getInstance();
        //#if MC >= 260200
        //$$ Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), callback);
        //#elseif MC >= 12105
        //$$ Screenshot.takeScreenshot(mc.getMainRenderTarget(), callback);
        //#elseif MC >= 11700
        //$$ // Screenshot.takeScreenshot differs between 1.17 (int, int, RenderTarget) and 1.17.1 (RenderTarget); download the framebuffer directly so one jar runs on both.
        //$$ com.mojang.blaze3d.pipeline.RenderTarget rt = mc.getMainRenderTarget();
        //$$ NativeImage img = new NativeImage(rt.width, rt.height, false);
        //$$ com.mojang.blaze3d.systems.RenderSystem.bindTexture(rt.getColorTextureId());
        //$$ img.downloadTexture(0, true);
        //$$ img.flipY();
        //$$ callback.accept(img);
        //#else
        NativeImage img = Screenshot.takeScreenshot(
            mc.getWindow().getWidth(),
            mc.getWindow().getHeight(),
            mc.getMainRenderTarget()
        );
        callback.accept(img);
        //#endif
    }

    private static String sanitize(String s) {
        if (s == null || s.isEmpty()) return "tex";
        return s.toLowerCase().replaceAll("[^a-z0-9_\\-]", "_");
    }
}
