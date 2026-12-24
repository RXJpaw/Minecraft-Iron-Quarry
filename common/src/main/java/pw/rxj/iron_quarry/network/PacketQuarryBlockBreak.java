package pw.rxj.iron_quarry.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import pw.rxj.iron_quarry.effect.QuarryBreakEffects;
import pw.rxj.iron_quarry.level.PositionedBlock;
import pw.rxj.iron_quarry.network.packet.PositionedBlockListPacket;

import java.util.List;

public class PacketQuarryBlockBreak extends PositionedBlockListPacket {
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketQuarryBlockBreak> PACKET_CODEC = StreamCodec.ofMember(PacketQuarryBlockBreak::write, PacketQuarryBlockBreak::new);
    public static final CustomPacketPayload.Type<PacketQuarryBlockBreak> PACKET_ID = registerClientbound("quarry_block_break", PACKET_CODEC);

    private PacketQuarryBlockBreak(List<PositionedBlock> positionedBlocks) {
        super(positionedBlocks);
    }
    private PacketQuarryBlockBreak(RegistryFriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public Type<PacketQuarryBlockBreak> type() {
        return PACKET_ID;
    }

    @Override
    protected void receiveFromServer(PositionedBlockListPacket payload, Minecraft client, LocalPlayer player) {
        if(client.level == null) return;

        QuarryBreakEffects.collect(client.level, player, payload.positionedBlocks);
    }

    public static PacketQuarryBlockBreak bake(List<PositionedBlock> positionedBlocks) {
        return new PacketQuarryBlockBreak(positionedBlocks);
    }
}
