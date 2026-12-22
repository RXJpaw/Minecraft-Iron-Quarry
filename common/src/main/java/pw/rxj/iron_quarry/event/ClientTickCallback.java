package pw.rxj.iron_quarry.event;

import net.minecraft.client.Minecraft;

public interface ClientTickCallback {
    Event<Start> START = Event.createArrayBacked(Start.class, (listeners) -> (client) -> {
        for (Start event : listeners) {
            event.onStart(client);
        }
    });

    interface Start {
        void onStart(Minecraft client);
    }
}
