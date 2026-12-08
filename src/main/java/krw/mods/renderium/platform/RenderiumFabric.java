//#if FABRIC
package krw.mods.renderium.platform;

import krw.mods.renderium.Renderium;
import krw.mods.renderium.RenderiumGui;
import krw.mods.renderium.RenderiumHud;
import krw.mods.renderium.RenderiumId;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class RenderiumFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Renderium.initClient();
        ClientTickEvents.END_CLIENT_TICK.register(Renderium::fireClientTick);
        //#if MC >= 260400
        //$$ net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(RenderiumId.of(Renderium.MOD_ID, "hud").unwrap(), (guiGraphics) -> RenderiumHud.fireHudRender(RenderiumGui.of(guiGraphics), guiGraphics.deltaTracker().getGameTimeDeltaPartialTick(false)));
        //#elseif MC >= 12106
        //$$ net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(RenderiumId.of(Renderium.MOD_ID, "hud").unwrap(), (guiGraphics, deltaTracker) -> RenderiumHud.fireHudRender(RenderiumGui.of(guiGraphics), deltaTracker.getGameTimeDeltaPartialTick(false)));
        //#elseif MC >= 12100
        //$$ net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> RenderiumHud.fireHudRender(RenderiumGui.of(guiGraphics), deltaTracker.getGameTimeDeltaPartialTick(false)));
        //#else
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((graphicsOrPose, tickDelta) -> RenderiumHud.fireHudRender(RenderiumGui.of(graphicsOrPose), tickDelta));
        //#endif
    }
}
//#endif
