package pw.rxj.iron_quarry.resource;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.platform.Platform;

import java.util.ArrayList;
import java.util.List;

public class ResourceReloadListener implements ResourceManagerReloadListener {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "resource_reloader");
    private static final List<Identifier> resourceIdList = new ArrayList<>();

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();

        resourceIdList.forEach(textureManager::getTexture);
    }

    public static void include(Identifier resourceId){
        resourceIdList.add(resourceId);
    }
    public static void register() {
        Platform.CLIENT.registerReloadListener(ID, new ResourceReloadListener());
    }
}
