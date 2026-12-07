package krw.mods.renderium;

//#if MC >= 12111
//$$ import net.minecraft.resources.Identifier;
//#else
import net.minecraft.resources.ResourceLocation;
//#endif

import java.util.Objects;

/**
 * Version-independent resource identifier wrapping {@code ResourceLocation} (1.16.5 - 1.21.10)
 * and {@code Identifier} (1.21.11 - 26.3+).
 */
public final class RenderiumId {
    //#if MC >= 12111
    //$$ private final Identifier handle;
    //$$
    //$$ private RenderiumId(Identifier handle) {
    //$$     this.handle = Objects.requireNonNull(handle, "handle");
    //$$ }
    //$$
    //$$ public static RenderiumId of(String namespace, String path) {
    //$$     return new RenderiumId(Identifier.fromNamespaceAndPath(namespace, path));
    //$$ }
    //$$
    //$$ public static RenderiumId parse(String fullPath) {
    //$$     return new RenderiumId(Identifier.parse(fullPath));
    //$$ }
    //$$
    //$$ public static RenderiumId wrap(Identifier id) {
    //$$     return new RenderiumId(id);
    //$$ }
    //$$
    //$$ public Identifier unwrap() {
    //$$     return this.handle;
    //$$ }
    //#else
    private final ResourceLocation handle;

    private RenderiumId(ResourceLocation handle) {
        this.handle = Objects.requireNonNull(handle, "handle");
    }

    public static RenderiumId of(String namespace, String path) {
        //#if MC >= 12100
        //$$ return new RenderiumId(ResourceLocation.fromNamespaceAndPath(namespace, path));
        //#else
        return new RenderiumId(new ResourceLocation(namespace, path));
        //#endif
    }

    public static RenderiumId parse(String fullPath) {
        //#if MC >= 12100
        //$$ return new RenderiumId(ResourceLocation.parse(fullPath));
        //#else
        return new RenderiumId(new ResourceLocation(fullPath));
        //#endif
    }

    public static RenderiumId wrap(ResourceLocation id) {
        return new RenderiumId(id);
    }

    public ResourceLocation unwrap() {
        return this.handle;
    }
    //#endif

    public String getNamespace() {
        return this.handle.getNamespace();
    }

    public String getPath() {
        return this.handle.getPath();
    }

    @Override
    public String toString() {
        return this.handle.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RenderiumId)) return false;
        return this.handle.equals(((RenderiumId) o).handle);
    }

    @Override
    public int hashCode() {
        return this.handle.hashCode();
    }
}
