package pw.rxj.iron_quarry.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pw.rxj.iron_quarry.resource.ZLootTables;

@Mixin(BrushableBlockEntity.class)
public abstract class ArchaeologyFindMixin {
    @Shadow private ItemStack item;
    @Shadow private ResourceKey<LootTable> lootTable;

    @Inject(method = "unpackLootTable", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/entity/BrushableBlockEntity;lootTable:Lnet/minecraft/resources/ResourceKey;", opcode = Opcodes.PUTFIELD))
    private void unpackLootTable(ServerLevel level, LivingEntity user, ItemInstance brush, CallbackInfo ci) {
        this.item = ZLootTables.replaceArchaeologyFind(this.lootTable.identifier(), this.item, level.getRandom());
    }
}
