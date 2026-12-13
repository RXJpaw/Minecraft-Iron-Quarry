package pw.rxj.iron_quarry.types;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum VoidFilterMode implements StringRepresentable {
    DESTROY_LISTED(0, "destroy_listed"),
    KEEP_LISTED(1, "keep_listed");

    public static final Codec<VoidFilterMode> CODEC = StringRepresentable.fromValues(VoidFilterMode::values);
    public static final IntFunction<VoidFilterMode> ID_TO_VALUE = ByIdMap.<VoidFilterMode>continuous((value) -> value.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, VoidFilterMode> PACKET_CODEC = ByteBufCodecs.idMapper(ID_TO_VALUE, (value) -> value.id);

    private final int id;
    private final String name;

    private VoidFilterMode(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return this.id;
    }
    public String getName() {
        return this.name;
    }
    public VoidFilterMode toggled() {
        return this == DESTROY_LISTED ? KEEP_LISTED : DESTROY_LISTED;
    }

    @Override
    public String getSerializedName() {
        return this.getName();
    }
}
