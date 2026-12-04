package pw.rxj.iron_quarry.augment;

import net.minecraft.world.item.ItemStack;
import pw.rxj.iron_quarry.item.ZItemTags;
import pw.rxj.iron_quarry.types.AugmentType;

public class AugmentStack {
    public final AugmentType type;
    public final int amount;

    private AugmentStack(AugmentType type, int amount) {
        this.type = type;
        this.amount = amount;
    }

    public static AugmentStack from(ItemStack stack) {
        int amount = stack.getCount();

        if(!ZAugments.FORTUNE.isDisabled()) {
            if(stack.is(ZItemTags.AUGMENT_FORTUNE_T1_ENHANCERS)) {
                return new AugmentStack(AugmentType.FORTUNE, amount);
            } else if(stack.is(ZItemTags.AUGMENT_FORTUNE_T2_ENHANCERS)){
                return new AugmentStack(AugmentType.FORTUNE, amount * 9);
            } else if(stack.is(ZItemTags.AUGMENT_FORTUNE_T3_ENHANCERS)){
                return new AugmentStack(AugmentType.FORTUNE, amount * 81);
            }
        }

        if(!ZAugments.SPEED.isDisabled()) {
            if(stack.is(ZItemTags.AUGMENT_SPEED_T1_ENHANCERS)) {
                return new AugmentStack(AugmentType.SPEED, amount);
            } else if(stack.is(ZItemTags.AUGMENT_SPEED_T2_ENHANCERS)){
                return new AugmentStack(AugmentType.SPEED, amount * 9);
            } else if(stack.is(ZItemTags.AUGMENT_SPEED_T3_ENHANCERS)){
                return new AugmentStack(AugmentType.SPEED, amount * 81);
            }
        }

        return null;
    }
}
