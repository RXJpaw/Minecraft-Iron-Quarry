package pw.rxj.iron_quarry.storage;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public abstract class ComplexEnergyContainer {
    protected long amount = 0;
    private @Nullable Object platformStorage = null;

    public abstract long getCapacity();

    public long getMaxInsert(@Nullable Direction side) {
        return 0;
    }

    public long getMaxExtract(@Nullable Direction side) {
        return 0;
    }

    public void onFinalCommit() {
    }

    public long getStored() {
        return Math.min(this.amount, this.getCapacity());
    }
    public void setStored(long amount) {
        this.amount = Math.clamp(amount, 0, this.getCapacity());
        this.onFinalCommit();
    }

    public void useEnergy(long amount){
        if (this.getStored() > amount) {
            this.setStored(this.getStored() - amount);
        } else {
            this.setStored(0);
        }
    }

    public long getFreeSpace() {
        return this.getCapacity() - this.getStored();
    }
    public float getFillPercent() {
        return (float) this.getStored() / this.getCapacity();
    }

    public void read(CompoundTag data){
        this.amount = data.getLongOr("Stored", 0L);
    }
    public void read(long amount){
        this.amount = amount;
    }
    public CompoundTag write(){
        CompoundTag data = new CompoundTag();

        data.putLong("Stored", this.getStored());

        return data;
    }

    @SuppressWarnings("unchecked")
    public synchronized <T> T getPlatformStorage(Function<ComplexEnergyContainer, T> factory) {
        if(this.platformStorage == null) this.platformStorage = factory.apply(this);

        return (T) this.platformStorage;
    }
}
