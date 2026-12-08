package krw.mods.renderium;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class Renderium {
    public static final String MOD_ID = "renderium";

    //#if MC >= 11700
    //$$ public static final int KEY_A = InputConstants.KEY_A;
    //$$ public static final int KEY_F9 = InputConstants.KEY_F9;
    //$$ public static final int KEY_LCONTROL = InputConstants.KEY_LCONTROL;
    //$$ public static final int KEY_LSHIFT = InputConstants.KEY_LSHIFT;
    //#else
    public static final int KEY_A = 65;
    public static final int KEY_F9 = 298;
    public static final int KEY_LCONTROL = 341;
    public static final int KEY_LSHIFT = 340;
    //#endif

    private static final List<Consumer<Minecraft>> CLIENT_TICK_LISTENERS = new CopyOnWriteArrayList<>();

    private Renderium() {}

    public static void initClient() {
        System.out.println("[Renderium] Initialized client!");
    }

    public static void registerClientTick(Consumer<Minecraft> listener) {
        if (listener != null) {
            CLIENT_TICK_LISTENERS.add(listener);
        }
    }

    public static void fireClientTick(Minecraft mc) {
        for (Consumer<Minecraft> listener : CLIENT_TICK_LISTENERS) {
            listener.accept(mc);
        }
    }

    public static Screen getScreen() {
        Minecraft mc = Minecraft.getInstance();
        //#if MC >= 260200
        //$$ return mc.gui.screen();
        //#else
        return mc.screen;
        //#endif
    }

    public static void setScreen(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        //#if MC >= 260200
        //$$ mc.gui.setScreen(screen);
        //#else
        mc.setScreen(screen);
        //#endif
    }

    /** Plays the vanilla UI button click sound. */
    public static void playClickSound() {
        //#if MC >= 260400
        //$$ Minecraft.getInstance().getSoundManager().play(
        //$$     net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK));
        //#else
        Minecraft.getInstance().getSoundManager().play(
            net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        //#endif
    }

    public static boolean hasOverlay() {
        Minecraft mc = Minecraft.getInstance();
        //#if MC >= 260200
        //$$ return mc.gui.overlay() != null;
        //#else
        return mc.getOverlay() != null;
        //#endif
    }

    public static boolean isKeyDown(int keyCode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return false;
        //#if MC >= 260300
        //$$ return InputConstants.isKeyDown(keyCode);
        //#elseif MC >= 12109
        //$$ return InputConstants.isKeyDown(mc.getWindow(), keyCode);
        //#else
        return InputConstants.isKeyDown(mc.getWindow().getWindow(), keyCode);
        //#endif
    }

    // =========================================================================
    // Mouse, Clipboard & Cursor
    // =========================================================================
    public static boolean isMouseButtonDown(int button) {
        Minecraft mc = Minecraft.getInstance();
        //#if MC >= 260300
        //$$ if (mc.getWindow() == null) return false;
        //$$ int mask = org.lwjgl.sdl.SDLMouse.SDL_GetMouseState((java.nio.FloatBuffer) null, (java.nio.FloatBuffer) null);
        //$$ switch (button) {
        //$$     case 0: return (mask & org.lwjgl.sdl.SDLMouse.SDL_BUTTON_LMASK) != 0;
        //$$     case 1: return (mask & org.lwjgl.sdl.SDLMouse.SDL_BUTTON_RMASK) != 0;
        //$$     case 2: return (mask & org.lwjgl.sdl.SDLMouse.SDL_BUTTON_MMASK) != 0;
        //$$     default: return false;
        //$$ }
        //#else
        if (mc.getWindow() == null) return false;
        return org.lwjgl.glfw.GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), button) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        //#endif
    }

    /** Mouse X in GUI-scaled coordinates. */
    public static double getMouseX() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return 0.0;
        //#if MC >= 260400
        //$$ return mc.mouseHandler.getScaledXPos(mc.getWindow());
        //#else
        return mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / Math.max(1, mc.getWindow().getScreenWidth());
        //#endif
    }

    /** Mouse Y in GUI-scaled coordinates. */
    public static double getMouseY() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return 0.0;
        //#if MC >= 260400
        //$$ return mc.mouseHandler.getScaledYPos(mc.getWindow());
        //#else
        return mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / Math.max(1, mc.getWindow().getScreenHeight());
        //#endif
    }

    public static String getClipboard() {
        String s = Minecraft.getInstance().keyboardHandler.getClipboard();
        return s == null ? "" : s;
    }

    public static void setClipboard(String text) {
        Minecraft.getInstance().keyboardHandler.setClipboard(text == null ? "" : text);
    }

    public static enum CursorShape { ARROW, IBEAM, CROSSHAIR, HAND, HRESIZE, VRESIZE }

    private static final java.util.Map<CursorShape, Long> CURSORS = new java.util.EnumMap<>(CursorShape.class);

    public static void setCursorShape(CursorShape shape) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return;
        CursorShape s = shape == null ? CursorShape.ARROW : shape;
        Long cached = CURSORS.get(s);
        //#if MC >= 260300
        //$$ if (cached == null) {
        //$$     int id;
        //$$     switch (s) {
        //$$         case IBEAM: id = org.lwjgl.sdl.SDLMouse.SDL_SYSTEM_CURSOR_TEXT; break;
        //$$         case CROSSHAIR: id = org.lwjgl.sdl.SDLMouse.SDL_SYSTEM_CURSOR_CROSSHAIR; break;
        //$$         case HAND: id = org.lwjgl.sdl.SDLMouse.SDL_SYSTEM_CURSOR_POINTER; break;
        //$$         case HRESIZE: id = org.lwjgl.sdl.SDLMouse.SDL_SYSTEM_CURSOR_EW_RESIZE; break;
        //$$         case VRESIZE: id = org.lwjgl.sdl.SDLMouse.SDL_SYSTEM_CURSOR_NS_RESIZE; break;
        //$$         default: id = org.lwjgl.sdl.SDLMouse.SDL_SYSTEM_CURSOR_DEFAULT; break;
        //$$     }
        //$$     cached = org.lwjgl.sdl.SDLMouse.SDL_CreateSystemCursor(id);
        //$$     CURSORS.put(s, cached);
        //$$ }
        //$$ org.lwjgl.sdl.SDLMouse.SDL_SetCursor(cached);
        //#else
        if (cached == null) {
            int id;
            switch (s) {
                case IBEAM: id = org.lwjgl.glfw.GLFW.GLFW_IBEAM_CURSOR; break;
                case CROSSHAIR: id = org.lwjgl.glfw.GLFW.GLFW_CROSSHAIR_CURSOR; break;
                case HAND: id = org.lwjgl.glfw.GLFW.GLFW_HAND_CURSOR; break;
                case HRESIZE: id = org.lwjgl.glfw.GLFW.GLFW_HRESIZE_CURSOR; break;
                case VRESIZE: id = org.lwjgl.glfw.GLFW.GLFW_VRESIZE_CURSOR; break;
                default: id = org.lwjgl.glfw.GLFW.GLFW_ARROW_CURSOR; break;
            }
            cached = org.lwjgl.glfw.GLFW.glfwCreateStandardCursor(id);
            CURSORS.put(s, cached);
        }
        org.lwjgl.glfw.GLFW.glfwSetCursor(mc.getWindow().getWindow(), cached);
        //#endif
    }

    public static void showWindow() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return;
        //#if MC >= 260300
        //$$ org.lwjgl.sdl.SDLVideo.SDL_ShowWindow(mc.getWindow().handle());
        //#else
        org.lwjgl.glfw.GLFW.glfwShowWindow(mc.getWindow().getWindow());
        //#endif
    }

    /**
     * Creates a display-safe ItemStack for UI/toasts across all Minecraft versions.
     * On 26.3+, item registry holder components are unbound on the Title Screen before entering a world,
     * so calling new ItemStack(item) directly throws NPE. This binds ITEM_MODEL on a direct holder when needed.
     */
    public static ItemStack displayItem(Item item) {
        if (item == null) return ItemStack.EMPTY;
        //#if MC >= 260300
        //$$ net.minecraft.core.Holder.Reference<Item> holder = item.builtInRegistryHolder();
        //$$ if (holder.areComponentsBound()) {
        //$$     return new ItemStack(item);
        //$$ }
        //$$ net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        //$$ net.minecraft.core.component.DataComponentMap map = net.minecraft.core.component.DataComponentMap.builder()
        //$$         .set(net.minecraft.core.component.DataComponents.ITEM_MODEL, id)
        //$$         .build();
        //$$ return new ItemStack(net.minecraft.core.Holder.direct(item, map), 1);
        //#else
        return new ItemStack(item);
        //#endif
    }
}
