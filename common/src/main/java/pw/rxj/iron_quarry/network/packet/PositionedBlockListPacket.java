package pw.rxj.iron_quarry.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import pw.rxj.iron_quarry.level.PositionedBlock;
import pw.rxj.iron_quarry.network.ComplexPayloadHandler;

import java.util.ArrayList;
import java.util.List;

public class PositionedBlockListPacket extends ComplexPayloadHandler<PositionedBlockListPacket> {
    public final List<PositionedBlock> positionedBlocks;

    protected PositionedBlockListPacket(List<PositionedBlock> positionedBlocks) {
        this.positionedBlocks = List.copyOf(positionedBlocks);
    }
    protected PositionedBlockListPacket(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<PositionedBlock> positionedBlocks = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            positionedBlocks.add(PositionedBlock.of(Block.stateById(buf.readVarInt()), buf.readBlockPos()));
        }

        this.positionedBlocks = List.copyOf(positionedBlocks);
    }
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(positionedBlocks.size());

        for (PositionedBlock positionedBlock : positionedBlocks) {
            buf.writeVarInt(Block.getId(positionedBlock.state));
            buf.writeBlockPos(positionedBlock.pos);
        }
    }
}
