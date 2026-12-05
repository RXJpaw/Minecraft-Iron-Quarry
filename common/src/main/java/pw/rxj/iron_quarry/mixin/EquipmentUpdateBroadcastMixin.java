package pw.rxj.iron_quarry.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pw.rxj.iron_quarry.interfaces.ISilentComponentUpdate;

@Mixin(LivingEntity.class)
public abstract class EquipmentUpdateBroadcastMixin {
    @Inject(method = "equipmentHasChanged", at = @At("RETURN"), cancellable = true)
    private void skipSilentEquipmentUpdate(ItemStack previous, ItemStack current, CallbackInfoReturnable<Boolean> cir) {
        if(cir.getReturnValue() && ISilentComponentUpdate.isSilentForBystanders(previous, current)) cir.setReturnValue(false);
    }
}
