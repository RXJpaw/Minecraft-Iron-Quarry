package pw.rxj.iron_quarry.level;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

public class ChunkLoader {
    private final IntSupplier generationCooldownTicks;
    private final List<ChunkPos> wantedChunks = new ArrayList<>();
    private final List<ChunkPos> loadedChunks = new ArrayList<>();
    private @Nullable ChunkSurvey survey;
    private long lastGenerationTime = -1;

    private ChunkLoader(IntSupplier generationCooldownTicks) {
        this.generationCooldownTicks = generationCooldownTicks;
    }
    public static ChunkLoader of(IntSupplier generationCooldownTicks) {
        return new ChunkLoader(generationCooldownTicks);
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
        if(this.lastGenerationTime != -1 && gameTime < this.lastGenerationTime + this.generationCooldownTicks.getAsInt()) return false;

        this.lastGenerationTime = gameTime;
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

    public void anchor(ServerLevel anchoredWorld, ChunkPos chunkPos) {
        ChunkTickets.keepAnchored(anchoredWorld, chunkPos);
    }
}
