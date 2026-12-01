package pw.rxj.iron_quarry.interfaces;

public interface IBlockWithContainerItem {
    default boolean canItemFitInsideContainerItems() {
        return false;
    }
}
