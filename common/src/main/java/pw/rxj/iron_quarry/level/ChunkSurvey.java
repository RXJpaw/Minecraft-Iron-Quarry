package pw.rxj.iron_quarry.level;

import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

class ChunkSurvey {
    private final ChunkPos chunkPos;
    private @Nullable CompletableFuture<ChunkResult<ChunkAccess>> future;
    private @Nullable ChunkStatus status;

    private ChunkSurvey(ChunkPos chunkPos, CompletableFuture<ChunkResult<ChunkAccess>> future) {
        this.chunkPos = chunkPos;
        this.future = future;
    }
    static ChunkSurvey of(ServerLevel surveyedWorld, ChunkPos chunkPos) {
        return new ChunkSurvey(chunkPos, ChunkTickets.survey(surveyedWorld, chunkPos));
    }

    boolean isOf(ChunkPos chunkPos) {
        return this.chunkPos.equals(chunkPos);
    }
    void keep(ServerLevel surveyedWorld) {
        ChunkTickets.keepSurveyed(surveyedWorld, this.chunkPos);
    }
    boolean hasFailed() {
        return this.future == null && this.status == null;
    }

    @Nullable ChunkStatus getStatus() {
        if(this.future == null || !this.future.isDone()) return this.status;

        ChunkAccess surveyedChunk = this.future.isCompletedExceptionally() ? null : this.future.getNow(null).orElse(null);
        this.future = null;
        if(surveyedChunk != null) this.status = surveyedChunk.getPersistedStatus();

        return this.status;
    }
}
