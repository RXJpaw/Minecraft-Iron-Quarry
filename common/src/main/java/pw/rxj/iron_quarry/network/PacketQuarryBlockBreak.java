package pw.rxj.iron_quarry.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import pw.rxj.iron_quarry.effect.QuarryBreakEffects;
import pw.rxj.iron_quarry.level.BlockPosState;
import pw.rxj.iron_quarry.network.packet.BlockPosStateListPacket;

import java.util.List;

public class PacketQuarryBlockBreak extends BlockPosStateListPacket {
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketQuarryBlockBreak> PACKET_CODEC = StreamCodec.ofMember(PacketQuarryBlockBreak::write, PacketQuarryBlockBreak::new);
    public static final CustomPacketPayload.Type<PacketQuarryBlockBreak> PACKET_ID = registerClientbound("quarry_block_break", PACKET_CODEC);

    private PacketQuarryBlockBreak(List<BlockPosState> blockPosStates) {
        super(blockPosStates);
    }
    private PacketQuarryBlockBreak(RegistryFriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public Type<PacketQuarryBlockBreak> type() {
        return PACKET_ID;
    }

    @Override
    protected void receiveFromServer(BlockPosStateListPacket payload, Minecraft client, LocalPlayer player) {
        if(client.level == null) return;

        QuarryBreakEffects.collect(client.level, player, payload.blockPosStates);
    }

    public static PacketQuarryBlockBreak bake(List<BlockPosState> blockPosStates) {
        return new PacketQuarryBlockBreak(blockPosStates);
    }
}
