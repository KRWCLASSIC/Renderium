//#if NEOFORGE
//$$ package krw.mods.renderium.platform;
//$$
//$$ import krw.mods.renderium.Renderium;
//$$ import krw.mods.renderium.RenderiumGui;
//$$ import krw.mods.renderium.RenderiumHud;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.neoforged.api.distmarker.Dist;
//$$ import net.neoforged.fml.common.Mod;
//$$ import net.neoforged.neoforge.common.NeoForge;
//#if MC >= 12005
//$$ import net.neoforged.neoforge.client.event.ClientTickEvent;
//#else
//$$ import net.neoforged.fml.loading.FMLEnvironment;
//$$ import net.neoforged.neoforge.event.TickEvent;
//#endif
//$$
//#if MC >= 12005
//$$ @Mod(value = Renderium.MOD_ID, dist = Dist.CLIENT)
//#else
//$$ @Mod(Renderium.MOD_ID)
//#endif
//$$ public class RenderiumNeoForge {
//$$     public RenderiumNeoForge() {
//#if MC >= 12005
//$$         Renderium.initClient();
//$$         NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> {
//$$             Renderium.fireClientTick(Minecraft.getInstance());
//$$         });
//$$         registerHud();
//#else
//$$         if (FMLEnvironment.dist == Dist.CLIENT) {
//$$             Renderium.initClient();
//$$             NeoForge.EVENT_BUS.addListener(TickEvent.ClientTickEvent.class, e -> {
//$$                 if (e.phase == TickEvent.Phase.END) {
//$$                     Renderium.fireClientTick(Minecraft.getInstance());
//$$                 }
//$$             });
//$$             registerHud();
//$$         }
//#endif
//$$     }
//$$
//$$     private static void registerHud() {
//#if MC >= 260400
//$$         NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderGuiEvent.Post.class, e -> {
//$$             RenderiumHud.fireHudRender(RenderiumGui.of(e.getGuiGraphics()), e.getGuiGraphics().deltaTracker().getGameTimeDeltaPartialTick(false));
//$$         });
//#elseif MC >= 12100
//$$         NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderGuiEvent.Post.class, e -> {
//$$             RenderiumHud.fireHudRender(RenderiumGui.of(e.getGuiGraphics()), e.getPartialTick().getGameTimeDeltaPartialTick(false));
//$$         });
//#else
//$$         NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderGuiEvent.Post.class, e -> {
//$$             RenderiumHud.fireHudRender(RenderiumGui.of(e.getGuiGraphics()), e.getPartialTick());
//$$         });
//#endif
//$$     }
//$$ }
//#endif
