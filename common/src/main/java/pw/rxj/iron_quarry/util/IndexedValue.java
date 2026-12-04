package pw.rxj.iron_quarry.util;

public class IndexedValue<V> {
    public final int index;
    public final V value;

    private IndexedValue(int index, V value) {
        this.index = index;
        this.value = value;
    }

    public static <V> IndexedValue<V> of(int index, V value) {
        return new IndexedValue<>(index, value);
    }
}
