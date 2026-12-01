package pw.rxj.iron_quarry.platform;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public interface IPlatformLoader {
    boolean isModLoaded(String modId);
    Path getConfigDir();
    boolean isDedicatedServer();
    ServerPlayer getFakePlayer(ServerLevel world, GameProfile profile);
}
