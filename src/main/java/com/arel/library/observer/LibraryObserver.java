package com.arel.library.observer;

@FunctionalInterface
public interface LibraryObserver {
    void onEvent(LibraryEvent event);
}
