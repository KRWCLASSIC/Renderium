package krw.mods.renderium;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.net.URI;

/**
 * Version-independent text/component helpers spanning 1.16.5 through 26.3+.
 */
public final class RenderiumText {
    private RenderiumText() {}

    public static MutableComponent literal(String text) {
        //#if MC >= 11900
        //$$ return Component.literal(text);
        //#else
        return new net.minecraft.network.chat.TextComponent(text);
        //#endif
    }

    public static MutableComponent empty() {
        return literal("");
    }

    public static MutableComponent translatable(String key, Object... args) {
        //#if MC >= 11900
        //$$ return Component.translatable(key, args);
        //#else
        return new net.minecraft.network.chat.TranslatableComponent(key, args);
        //#endif
    }

    public static MutableComponent withOpenUrl(MutableComponent comp, String url) {
        //#if MC >= 12105
        //$$ return comp.withStyle(style -> style.withClickEvent(new ClickEvent.OpenUrl(URI.create(url))));
        //#else
        return comp.withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
        //#endif
    }

    public static MutableComponent withHoverText(MutableComponent comp, Component hoverText) {
        //#if MC >= 12105
        //$$ return comp.withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(hoverText)));
        //#else
        return comp.withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText)));
        //#endif
    }
}
