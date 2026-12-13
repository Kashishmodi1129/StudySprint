package com.studysprint.app.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

/**
 * Manages background ExecutorService threads for SQLite operations and
 * dispatches results back to the Android main thread via Consumer callbacks.
 */
public final class StudyExecutors {

    private static final ExecutorService DB_EXECUTOR = Executors.newFixedThreadPool(2);

    private StudyExecutors() {}

    public static <T> Future<?> executeAsync(Callable<T> backgroundTask,
                                             Consumer<T> onSuccess,
                                             Consumer<Exception> onError) {
        return DB_EXECUTOR.submit(() -> {
            try {
                T result = backgroundTask.call();
                dispatchToMain(() -> {
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                });
            } catch (Exception ex) {
                dispatchToMain(() -> {
                    if (onError != null) {
                        onError.accept(ex);
                    }
                });
            }
        });
    }

    public static Future<?> executeWrite(Runnable backgroundWrite, Runnable onComplete) {
        return DB_EXECUTOR.submit(() -> {
            backgroundWrite.run();
            if (onComplete != null) {
                dispatchToMain(onComplete);
            }
        });
    }

    public static void dispatchToMain(Runnable runnable) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null) {
                if (Looper.myLooper() == mainLooper) {
                    runnable.run();
                } else {
                    new Handler(mainLooper).post(runnable);
                }
                return;
            }
        } catch (RuntimeException ignored) {
            // Pure JVM unit test fallback when Android Looper is unavailable
        }
        runnable.run();
    }
}
