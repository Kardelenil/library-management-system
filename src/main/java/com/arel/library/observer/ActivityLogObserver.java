package com.arel.library.observer;

import java.util.ArrayList;
import java.util.List;

public final class ActivityLogObserver implements LibraryObserver {
    private final List<LibraryEvent> events = new ArrayList<>();

    @Override
    public void onEvent(LibraryEvent event) {
        events.add(event);
    }

    public List<LibraryEvent> getEvents() {
        return List.copyOf(events);
    }
}
