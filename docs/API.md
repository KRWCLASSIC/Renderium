# Renderium API

Quick reference for modders using Renderium (`krw.mods.renderium`).

## Gradle setup

Using [Modrinth Maven](https://docs.modrinth.com/api/maven/):

```kotlin
repositories {
    maven("https://api.modrinth.com/maven")
}

dependencies {
    // Fabric / Forge (remapped)
    modImplementation("maven.modrinth:renderium2d:<version>+<mcRange>-<loader>")
    // or bundle it directly with Jar-in-Jar:
    include("maven.modrinth:renderium2d:<version>+<mcRange>-<loader>")
}
```

Example version strings:
- `0.1.0+1.16.2-1.16.5-fabric`
- `0.1.0+1.20-1.20.1-forge`
- `0.1.0+1.21-1.21.1-neoforge`
- `0.1.0+26.3-fabric`

For unobfuscated 26.x builds, use `implementation` instead of `modImplementation`.

---

## Screens & input (`RenderiumScreen`, `RenderiumKeys`)

Extend `RenderiumScreen` instead of vanilla `Screen`. All render handles (`PoseStack`, `GuiGraphics`, `GuiGraphicsExtractor`) and input events (including 1.21.9 event records and 26.3 SDL3 mouse/key/modifier codes) are normalized before reaching your hooks.

```java
public class MyScreen extends RenderiumScreen {
    public MyScreen() {
        super("My Screen");
    }

    @Override
    protected void onRender(RenderiumGui gui, int mouseX, int mouseY, float partialTicks) {
        gui.fillRoundedRect(20, 20, 180, 80, 6, 0xCC181818);
        gui.drawBorder(20, 20, 180, 80, 1, 0xFF404040);
        gui.drawText("Hello from Renderium", 30, 32, 0xFFFFFFFF, true);
    }

    @Override
    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        if (button == RenderiumKeys.MOUSE_LEFT) {
            Renderium.playClickSound();
            return true;
        }
        return false;
    }

    @Override
    protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == RenderiumKeys.KEY_ESCAPE) {
            Renderium.setScreen(null);
            return true;
        }
        return false;
    }
}
```

Hooks available on `RenderiumScreen`:
- `onRender(RenderiumGui gui, int mouseX, int mouseY, float partialTicks)` (abstract)
- `onRenderBackground(RenderiumGui gui, int mouseX, int mouseY, float partialTicks)`
- `onMouseClicked`, `onMouseReleased`, `onMouseDragged`, `onMouseScrolled`
- `onKeyPressed`, `onKeyReleased`, `onCharTyped`
- `wantsTextInput()` - returns `true` by default; controls SDL3 text input activation on 26.3+.
- `addRenderiumWidget(widget)` / `removeRenderiumWidget(widget)` / `clearRenderiumWidgets()` - widgets are drawn after `onRender` and receive input first; widgets with open overlays (like `RenderiumDropdown`) automatically render on top.

Modifier & key constants in `RenderiumKeys`:
- Mouse buttons: `MOUSE_LEFT` (0), `MOUSE_RIGHT` (1), `MOUSE_MIDDLE` (2)
- Modifiers: `MOD_SHIFT`, `MOD_CONTROL`, `MOD_ALT` (plus `RenderiumScreen.isControlDown()`, `isShiftDown()`, `isAltDown()`)
- Keys: `KEY_A`–`KEY_Z`, `KEY_0`–`KEY_9`, `KEY_ESCAPE`, `KEY_ENTER`, `KEY_BACKSPACE`, `KEY_TAB`, `KEY_LEFT/RIGHT/UP/DOWN`, `KEY_F1`–`KEY_F12`, etc.
- If you read raw Minecraft events in a mixin, use `RenderiumKeys.normalizeMouseButton(btn)`, `toNativeMouseButton(btn)`, and `normalizeModifiers(mods)`.

---

## 2D drawing (`RenderiumGui`)

Inside `RenderiumScreen` or `RenderiumHud`, you already receive a `RenderiumGui`. Inside a mixin, wrap the vanilla context with `RenderiumGui.of(handle)`.

**Transforms & clipping**
- `push()`, `pop()`, `translate(float x, float y)`, `scale(float sx, float sy)`, `rotate(float radians)`
- `nextLayer(float legacyZOffset)` - pushes a layer/Z offset so overlays draw above earlier content
- `enableScissor(int x, int y, int w, int h)` / `disableScissor()`
  - Note: on 1.21.6+ and 26.x, vanilla applies the active pose transform to scissor coordinates. Call `enableScissor` in screen coordinates *before* `push()`/`translate()` if you want screen-space clipping.

**Shapes**
- `fill(x1, y1, x2, y2, argb)` / `fillRect(x, y, w, h, argb)`
- `fillGradient(x1, y1, x2, y2, topArgb, bottomArgb)` / `fillHorizontalGradient(...)`
- `drawBorder(x, y, w, h, thickness, argb)` / `drawContrastOutline(x, y, w, h)` / `drawDashedRect(...)`
- `fillRoundedRect(x, y, w, h, radius, argb)` / `drawRoundedBorder(...)`
- `fillCircle`, `drawCircleOutline`, `fillEllipse`, `drawEllipseOutline`
- `drawLine`, `drawThickLine`, `drawPolyline`
- `drawTooltipBox(x, y, w, h, alpha)`

**Textures & items**
- `blit(RenderiumId tex, x, y, drawW, drawH, u, v, regionW, regionH, texW, texH, argbTint)`
- `blitFull(RenderiumId tex, x, y, drawW, drawH[, argbTint])`
- `blitSprite(RenderiumId sprite, x, y, w, h, argbTint)`
- `blitTiled(...)`, `blitNineSlice(...)`
- `renderFakeItem(ItemStack stack, int x, int y)`

**Text & tooltips**
- `drawText(String|Component, x, y, color, shadow)` / `drawCenteredText(...)` / `drawTextWithAlpha(...)`
- `drawTextWrapped(String|Component, x, y, maxWidth, color, shadow)` (returns drawn height)
- `textWidth(String|Component)`, `fontHeight()`, `wrappedTextHeight(String|Component, maxWidth)`
- `drawTooltip(String|List<Component>, mouseX, mouseY)`

---

## Textures & identifiers (`RenderiumTexture`, `RenderiumId`)

`RenderiumId` wraps `ResourceLocation` (1.16–1.21.10) and `Identifier` (1.21.11+):
- `RenderiumId.of("mymod", "textures/gui/panel.png")`
- `RenderiumId.parse("mymod:icon")`
- `RenderiumId.wrap(mcId)` / `id.unwrap()`

`RenderiumTexture` handles dynamic textures from `BufferedImage` or `NativeImage`:

```java
// Reusable dynamic texture (good for live-updated canvases/previews)
RenderiumTexture.DynamicHandle handle = RenderiumTexture.createDynamic("preview", bufferedImage);
// inside onRender:
gui.blitFull(handle.id(), x, y, w, h);
// when pixels change:
handle.update(updatedBufferedImage);
// when done (e.g. in removed()):
handle.close();
```

Other helpers:
- `registerDynamic(debugLabel, BufferedImage|NativeImage)` + `release(RenderiumId)` for static one-shot uploads
- `fromBufferedImage(BufferedImage)`, `setPixelArgb`, `getPixelArgb`, `writeToFile`
- `getWhitePixel()`, `createHsvSquareTexture(hue, size)`, `createHueBarTexture(w, h)`
- `captureFramebuffer(Consumer<NativeImage> callback)`

---

## HUD, ticks, text, toasts & widgets

- **HUD overlays (`RenderiumHud`)**
  ```java
  RenderiumHud.register((gui, partialTicks) -> {
      gui.drawText("HUD text", 8, 8, 0xFFFFFFFF, true);
  });
  ```
- **Client ticks & utilities (`Renderium`)**
  - `Renderium.registerClientTick(mc -> ...)`
  - `getScreen()`, `setScreen(screen)`, `hasOverlay()`, `playClickSound()`
  - `isKeyDown(keyCode)`, `isMouseButtonDown(button)`, `getMouseX()`, `getMouseY()`
  - `getClipboard()`, `setClipboard(text)`, `setCursorShape(Renderium.CursorShape)`
- **Text components (`RenderiumText`)**
  - `literal(str)`, `empty()`, `translatable(key, args...)`
  - `withOpenUrl(comp, url)`, `withHoverText(comp, hoverComp)`
- **Toasts (`RenderiumToast`)**
  - `RenderiumToast.show(title, message)`
  - `RenderiumToast.show(title, message, iconStack, durationMs)`
- **Widgets (`krw.mods.renderium.widget`)**
  - `RenderiumWidget` (base class), `RenderiumButton`, `RenderiumTextBox`, `RenderiumSlider`, `RenderiumDropdown<T>`, `RenderiumScrollPanel`
