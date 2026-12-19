package pw.rxj.iron_quarry.event;

public interface GameLifecycleCallback {
    Event<TagsLoaded> TAGS_LOADED = Event.createArrayBacked(TagsLoaded.class, (listeners) -> () -> {
        for (TagsLoaded event : listeners) {
            event.onTagsLoaded();
        }
    });

    interface TagsLoaded {
        void onTagsLoaded();
    }
}
