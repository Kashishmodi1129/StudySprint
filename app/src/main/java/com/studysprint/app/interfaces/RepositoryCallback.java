package com.studysprint.app.interfaces;

/**
 * Generic asynchronous callback used for background ExecutorService database tasks.
 *
 * @param <T> result payload type
 */
public interface RepositoryCallback<T> {
    void onSuccess(T result);

    default void onError(Exception error) {
        // Optional override for callers that need explicit error handling
    }
}
