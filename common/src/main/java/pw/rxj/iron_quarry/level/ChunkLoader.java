package pw.rxj.iron_quarry.level;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ChunkLoader {
    private static final int GENERATION_COOLDOWN_TICKS = 100;

    private final List<ChunkPos> wantedChunks = new ArrayList<>();
    private final List<ChunkPos> loadedChunks = new ArrayList<>();
    private @Nullable ChunkSurvey survey;
    private long nextGenerationTime = 0;

    private ChunkLoader() { }
    public static ChunkLoader of() {
        return new ChunkLoader();
    }

    public void tick(ServerLevel loadedWorld) {
        for (ChunkPos chunkPos : this.loadedChunks) {
            ChunkTickets.keepLoaded(loadedWorld, chunkPos);
        }
        this.loadWantedChunks(loadedWorld);
    }
    public void want(ServerLevel loadedWorld, List<ChunkPos> chunkPosList) {
        this.wantedChunks.clear();
        this.wantedChunks.addAll(chunkPosList);
        this.loadedChunks.retainAll(this.wantedChunks);
        this.loadWantedChunks(loadedWorld);
    }
    public void clear() {
        this.wantedChunks.clear();
        this.loadedChunks.clear();
        this.survey = null;
    }
    public boolean isWaitingForGeneration(ChunkPos chunkPos) {
        if(this.loadedChunks.contains(chunkPos) || this.survey == null || !this.survey.isOf(chunkPos)) return false;

        ChunkStatus surveyedStatus = this.survey.getStatus();
        return surveyedStatus != null && surveyedStatus != ChunkStatus.FULL;
    }

    private void loadWantedChunks(ServerLevel loadedWorld) {
        for (ChunkPos chunkPos : this.wantedChunks) {
            if(this.loadedChunks.contains(chunkPos)) continue;
            if(!this.canLoad(loadedWorld, chunkPos)) return;

            this.loadedChunks.add(chunkPos);
            ChunkTickets.keepLoaded(loadedWorld, chunkPos);
            this.survey = null;
        }
    }
    private boolean canLoad(ServerLevel loadedWorld, ChunkPos chunkPos) {
        if(loadedWorld.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z()) != null) return true;

        ChunkStatus surveyedStatus = this.getSurveyedStatus(loadedWorld, chunkPos);
        if(surveyedStatus == null) return false;
        if(surveyedStatus == ChunkStatus.FULL) return true;

        long gameTime = loadedWorld.getGameTime();
        if(gameTime < this.nextGenerationTime) return false;

        this.nextGenerationTime = gameTime + GENERATION_COOLDOWN_TICKS;
        return true;
    }
    private @Nullable ChunkStatus getSurveyedStatus(ServerLevel loadedWorld, ChunkPos chunkPos) {
        if(this.survey == null || !this.survey.isOf(chunkPos)) {
            this.survey = ChunkSurvey.of(loadedWorld, chunkPos);
        } else {
            this.survey.keep(loadedWorld);
        }

        ChunkStatus surveyedStatus = this.survey.getStatus();
        if(this.survey.hasFailed()) this.survey = null;

        return surveyedStatus;
    }
}
