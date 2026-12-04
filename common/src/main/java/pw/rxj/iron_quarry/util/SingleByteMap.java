package pw.rxj.iron_quarry.util;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SingleByteMap {
    private final List<ByteMapItem> byteList = new ArrayList<>();
    private int countingId = 0;

    public void put(int first, int second) {
        for (int f = 0; f < first; f++) {
            for (int s = 0; s < second; s++) {
                byteList.add(ByteMapItem.of(countingId, f, s));
            }
        }

        countingId++;
    }

    public SingleByteMap with(int first, int second) {
        this.put(first, second);

        return this;
    }

    public Optional<Byte> toByte(int id, int first, int second) {
        for (int i = 0; i < byteList.size(); i++) {
            ByteMapItem integerList = byteList.get(i);

            if(integerList.id == id && integerList.first == first && integerList.second == second) return Optional.of((byte) (i - 128));
        }

        return Optional.empty();
    }

    public @Nullable ByteMapItem get(int index) {
        int listIndex = index + 128;
        if(listIndex < 0 || listIndex >= byteList.size()) return null;

        return byteList.get(listIndex);
    }

    public static class ByteMapItem {
        public final int id;
        public final int first;
        public final int second;

        private ByteMapItem(int id, int first, int second) {
            this.id = id;
            this.first = first;
            this.second = second;
        }

        public static ByteMapItem of(int id, int first, int second) {
            return new ByteMapItem(id, first, second);
        }
    }
}
