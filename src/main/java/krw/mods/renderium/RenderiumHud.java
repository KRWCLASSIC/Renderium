package krw.mods.renderium;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * In-game HUD overlay hook. Callbacks fire every frame after the vanilla HUD has rendered.
 * Notice: ZERO preprocessor directives (#if).
 */
public final class RenderiumHud {
    @FunctionalInterface
    public interface HudCallback {
        void onRender(RenderiumGui gui, float partialTicks);
    }

    private static final List<HudCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    private RenderiumHud() {}

    public static void register(HudCallback callback) {
        if (callback != null) {
            CALLBACKS.add(callback);
        }
    }

    public static void unregister(HudCallback callback) {
        CALLBACKS.remove(callback);
    }

    public static void fireHudRender(RenderiumGui gui, float partialTicks) {
        for (HudCallback callback : CALLBACKS) {
            callback.onRender(gui, partialTicks);
        }
    }
}
