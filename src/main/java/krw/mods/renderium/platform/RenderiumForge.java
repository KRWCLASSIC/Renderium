//#if FORGE
//$$ package krw.mods.renderium.platform;
//$$
//$$ import krw.mods.renderium.Renderium;
//$$ import krw.mods.renderium.RenderiumGui;
//$$ import krw.mods.renderium.RenderiumHud;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraftforge.api.distmarker.Dist;
//$$ import net.minecraftforge.common.MinecraftForge;
//$$ import net.minecraftforge.event.TickEvent;
//$$ import net.minecraftforge.eventbus.api.EventPriority;
//$$ import net.minecraftforge.fml.common.Mod;
//$$ import net.minecraftforge.fml.loading.FMLEnvironment;
//$$
//$$ @Mod(Renderium.MOD_ID)
//$$ public class RenderiumForge {
//$$     public RenderiumForge() {
//$$         if (FMLEnvironment.dist == Dist.CLIENT) {
//$$             Renderium.initClient();
//$$             MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.ClientTickEvent.class, e -> {
//$$                 if (e.phase == TickEvent.Phase.END) {
//$$                     Renderium.fireClientTick(Minecraft.getInstance());
//$$                 }
//$$             });
//$$             registerHud();
//$$         }
//$$     }
//$$
//$$     private static void registerHud() {
//#if MC >= 12000
//$$         MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.client.event.RenderGuiEvent.Post.class, e -> {
//$$             RenderiumHud.fireHudRender(RenderiumGui.of(e.getGuiGraphics()), e.getPartialTick());
//$$         });
//#elseif MC >= 11900
//$$         MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.client.event.RenderGuiEvent.Post.class, e -> {
//$$             RenderiumHud.fireHudRender(RenderiumGui.of(e.getPoseStack()), e.getPartialTick());
//$$         });
//#else
//$$         MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.client.event.RenderGameOverlayEvent.Post.class, e -> {
//$$             if (e.getType() == net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.ALL) {
//$$                 RenderiumHud.fireHudRender(RenderiumGui.of(e.getMatrixStack()), e.getPartialTicks());
//$$             }
//$$         });
//#endif
//$$     }
//$$ }
//#endif
