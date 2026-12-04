package pw.rxj.iron_quarry.types;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum QuarryStatus implements StringRepresentable {
    MINING(0, "mining"),
    WORLDGEN_COOLDOWN(1, "worldgen_cooldown"),
    LOADING_CHUNK(2, "loading_chunk"),
    FINISHED(3, "finished"),
    STOPPED(4, "stopped");

    public static final Codec<QuarryStatus> CODEC = StringRepresentable.fromValues(QuarryStatus::values);
    public static final IntFunction<QuarryStatus> ID_TO_VALUE = ByIdMap.<QuarryStatus>continuous((value) -> value.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, QuarryStatus> PACKET_CODEC = ByteBufCodecs.idMapper(ID_TO_VALUE, (value) -> value.id);

    private final int id;
    private final String name;

    private QuarryStatus(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return this.id;
    }
    public String getName() {
        return this.name;
    }
    public String getTranslationKey() {
        return "item.iron_quarry.quarry_status." + this.name;
    }

    @Override
    public String getSerializedName() {
        return this.getName();
    }
}
