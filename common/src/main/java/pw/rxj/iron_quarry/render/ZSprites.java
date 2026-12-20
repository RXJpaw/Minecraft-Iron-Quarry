package pw.rxj.iron_quarry.render;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.block.QuarryBlock;
import pw.rxj.iron_quarry.types.Face;
import pw.rxj.iron_quarry.types.IoState;

public class ZSprites {
    private static Identifier of(String path) {
        return Identifier.fromNamespaceAndPath(Main.MOD_ID, path);
    }
    private static Identifier vanillaOf(String path) {
        return Identifier.withDefaultNamespace(path);
    }

    public static class Quarry {
        public static SpriteId faceOf(QuarryBlock quarryBlock, Face face, boolean open) {
            return new SpriteId(TextureAtlas.LOCATION_BLOCKS, BuiltInRegistries.BLOCK.getKey(quarryBlock).withPath(path -> "block/" + path + "/" + face.getName() + (open ? "_open" : "")));
        }
        public static SpriteId particlesOf(QuarryBlock quarryBlock) {
            return faceOf(quarryBlock, Face.BACK, false);
        }
        public static SpriteId ioStateOf(IoState ioState) {
            return new SpriteId(TextureAtlas.LOCATION_BLOCKS, of("block/io_states/" + ioState.getName()));
        }
    }

    public static class Widget {
        public static final Identifier BUTTON = vanillaOf("widget/button");
        public static final Identifier BUTTON_HIGHLIGHTED = vanillaOf("widget/button_highlighted");
        public static final Identifier BUTTON_DISABLED = vanillaOf("widget/button_disabled");
    }

    public static class VoidFilter {
        public static final Identifier TAG = of("void_filter/tag");
        public static final Identifier MODE_DESTROY_LISTED = of("void_filter/switch_destroy_listed");
        public static final Identifier MODE_KEEP_LISTED = of("void_filter/switch_keep_listed");
        public static final Identifier CONFIRM_TAGS = of("void_filter/confirm_tags");
    }

    public static class AugmentingTemplate {
        public static final Identifier SLOT_AUGMENT = of("container/slot/augment");
        public static final Identifier SLOT_REDSTONE_DUST = vanillaOf("container/slot/redstone_dust");
        public static final Identifier SLOT_LAPIS_LAZULI = vanillaOf("container/slot/lapis_lazuli");
        public static final Identifier SLOT_INGOT = vanillaOf("container/slot/ingot");
    }
}
