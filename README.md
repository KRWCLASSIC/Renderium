# Renderium

Renderium is a small client-side library mod that wraps Minecraft's 2D rendering, screens, input, and dynamic textures behind one consistent API from 1.16 up to 26.4, across **Fabric**, **Forge**, and **NeoForge**.

This project aims to stop maintaining dozens of #if branches every time Mojang changes stuff like PoseStack or GuiGraphics, or switches input backends. If you have a mod with custom UIs or HUD overlays, this saves you from rewriting the same compatibility glue over and over.

## So what does it do?

 **2D drawing (`RenderiumGui`)** - fills, gradients, outlines, textured quads, scissor clipping, matrix push/pop/translate/scale/rotate, text rendering, and tooltips.

 **Screens & input (`RenderiumScreen`, `RenderiumKeys`)** - normalized mouse clicks, drags, scrolling, key presses, modifiers, and text input across version changes and GLFW/SDL3.

 **Textures (`RenderiumTexture`, `RenderiumId`)** - creating, uploading, updating, and cleaning up dynamic textures and identifiers without worrying about `NativeImage` / `RenderSystem` changes.
 
 **HUD, text, toasts & widgets (`RenderiumHud`, `RenderiumText`, `RenderiumToast`)** - HUD render callbacks, client ticks, text helpers, toasts, and basic UI widgets.
 
 **Nothing** - by itself Renderium does nothing.

## Supported versions

**Fabric:** 1.16 – latest

**Forge:** 1.16.1 – 1.20.4

**NeoForge:** 1.20.2 – latest

## License

MIT
