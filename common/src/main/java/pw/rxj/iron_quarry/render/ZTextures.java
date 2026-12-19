package pw.rxj.iron_quarry.render;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.block.QuarryBlock;

public class ZTextures {
    private static Identifier of(String path) {
        return Identifier.fromNamespaceAndPath(Main.MOD_ID, path);
    }

    public static class Quarry {
        public static final Identifier BACKGROUND = of("textures/gui/quarry_block_interface.png");
        public static final Identifier IO_OVERLAY = of("textures/gui/quarry_block_io_overlay.png");
        public static final Identifier TAB_ICONS = of("textures/gui/options.png");
        public static final Identifier IO_TAB = of("textures/gui/options_configuration.png");
        public static final Identifier AUGMENT_TAB = of("textures/gui/augmentation_configuration.png");
        public static final Identifier EXPANSION_TAB = of("textures/gui/expansion_configuration.png");
        public static final Identifier IO_STATES = of("textures/block/options_io.png");

        public static Identifier blockOf(QuarryBlock quarryBlock) {
            return BuiltInRegistries.BLOCK.getKey(quarryBlock).withPath(path -> "textures/block/" + path + ".png");
        }
        public static Identifier particlesOf(QuarryBlock quarryBlock) {
            return BuiltInRegistries.BLOCK.getKey(quarryBlock).withPath(path -> "textures/block/" + path + "_particles.png");
        }
    }

    public static class VoidFilter {
        public static final Identifier BACKGROUND = of("textures/gui/void_filter_interface.png");
    }

    public static class Monitor {
        public static final Identifier OVERLAY = of("textures/gui/quarry_monitor_overlay.png");
    }

    public static class Blueprint {
        public static final Identifier MARKERS = of("textures/gui/blueprint_markers.png");
    }

    public static class Tooltip {
        public static final Identifier SLOTS = of("textures/gui/custom_slots.png");
    }
}
