package pw.rxj.iron_quarry.level;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import pw.rxj.iron_quarry.platform.Platform;

import java.util.concurrent.CompletableFuture;

public class ChunkTickets {
    private static final TicketType QUARRY_MINING = new TicketType(20L, TicketType.FLAG_LOADING);
    private static final TicketType QUARRY_SURVEY = new TicketType(20L, TicketType.FLAG_LOADING);
    private static final TicketType QUARRY_ANCHOR = new TicketType(100L, TicketType.FLAG_PERSIST | TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);

    static void keepLoaded(ServerLevel loadedWorld, ChunkPos chunkPos) {
        loadedWorld.getChunkSource().addTicketWithRadius(QUARRY_MINING, chunkPos, 0);
    }

    static CompletableFuture<ChunkResult<ChunkAccess>> survey(ServerLevel surveyedWorld, ChunkPos chunkPos) {
        keepSurveyed(surveyedWorld, chunkPos);

        return surveyedWorld.getChunkSource().getChunkFutureMainThread(chunkPos.x(), chunkPos.z(), ChunkStatus.EMPTY, true);
    }
    static void keepSurveyed(ServerLevel surveyedWorld, ChunkPos chunkPos) {
        surveyedWorld.getChunkSource().addTicket(new Ticket(QUARRY_SURVEY, ChunkLevel.byStatus(ChunkStatus.EMPTY)), chunkPos);
    }

    static void keepAnchored(ServerLevel anchoredWorld, ChunkPos chunkPos) {
        anchoredWorld.getChunkSource().addTicket(new Ticket(QUARRY_ANCHOR, ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING)), chunkPos);
    }

    public static void register() {
        Platform.REGISTRY.register(Registries.TICKET_TYPE, Identifier.fromNamespaceAndPath("iron_quarry", "quarry_mining"), () -> QUARRY_MINING);
        Platform.REGISTRY.register(Registries.TICKET_TYPE, Identifier.fromNamespaceAndPath("iron_quarry", "quarry_survey"), () -> QUARRY_SURVEY);
        Platform.REGISTRY.register(Registries.TICKET_TYPE, Identifier.fromNamespaceAndPath("iron_quarry", "quarry_anchor"), () -> QUARRY_ANCHOR);
    }
}
