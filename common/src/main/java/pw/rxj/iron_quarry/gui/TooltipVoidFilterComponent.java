package pw.rxj.iron_quarry.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.render.RenderUtil;
import pw.rxj.iron_quarry.screen.VoidFilterScreen;

import java.util.List;

public class TooltipVoidFilterComponent implements CustomTooltipComponent {
    private static final Identifier CUSTOM_SLOTS_TEXTURE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "textures/gui/custom_slots.png");
    private static final int COLUMNS = TooltipVoidFilterData.COLUMNS;

    private final TooltipVoidFilterData voidFilterData;
    private final List<VoidFilterComponent.Entry> entries;

    private TooltipVoidFilterComponent(TooltipVoidFilterData tooltipData) {
        this.voidFilterData = tooltipData;
        this.entries = tooltipData.getEntries();
    }

    public static TooltipVoidFilterComponent of(TooltipVoidFilterData tooltipData) {
        return new TooltipVoidFilterComponent(tooltipData);
    }

    @Override
    public CustomTooltipData getCustomTooltipData() {
        return this.voidFilterData;
    }

    @Override
    public int getHeight(Font textRenderer) {
        return this.entries.isEmpty() ? 0 : TooltipVoidFilterData.getRows(this.entries.size()) * 18 + 4;
    }

    @Override
    public int getWidth(Font textRenderer) {
        return Math.max(Math.min(this.entries.size(), COLUMNS) * 18, this.voidFilterData.getMinWidth());
    }

    @Override
    public void extractText(GuiGraphicsExtractor context, Font textRenderer, int x, int y) {

    }

    @Override
    public void extractImage(Font textRenderer, int x, int y, int width, int height, GuiGraphicsExtractor context) {
        for(int index = 0; index < this.entries.size(); ++index) {
            int slotX = x + (index % COLUMNS) * 18;
            int slotY = y + 2 + (index / COLUMNS) * 18;

            RenderUtil.drawTexture(context, CUSTOM_SLOTS_TEXTURE, slotX, slotY, 0, 0, 18, 18, 36, 36);

            this.drawSlot(slotX, slotY, index, textRenderer, context);
        }
    }

    private void drawSlot(int x, int y, int index, Font textRenderer, GuiGraphicsExtractor context) {
        VoidFilterComponent.Entry entry = this.entries.get(index);
        ItemStack itemStack = entry.getDisplayStack();

        context.item(itemStack, x + 1, y + 1, index);
        context.itemDecorations(textRenderer, itemStack, x + 1, y + 1);
        VoidFilterScreen.drawTagMarker(context, entry, x + 1, y + 1);
    }
}
