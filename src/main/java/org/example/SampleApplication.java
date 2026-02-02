package org.example;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

public class SampleApplication {

    private final Map<String, String> cache;
    private final Map<String, Semaphore> semaphores;

    public SampleApplication() {
        cache = new ConcurrentHashMap<>();
        semaphores = new ConcurrentHashMap<>();
    }

    public String getData(String key) {
        System.out.println(Thread.currentThread().getId() + " task started");
        System.out.println(Thread.currentThread().getId() + " entered semaphore block");
        Optional<String> data;
        Semaphore semaphore = semaphores.computeIfAbsent(key, k -> new Semaphore(1));
        try {
            semaphore.acquire();
            if (cache.containsKey(key)) {
                System.out.println(Thread.currentThread().getId() + " got from cache");
                return cache.get(key);
            }
            if (!cache.containsKey(key)) {
                data = Optional.of("fromDB");
                cache.put(key, data.get());
            }
            semaphores.remove(key);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            semaphore.release();
        }
        System.out.println(Thread.currentThread().getId() + " " + "task completed");
        return cache.get(key);
    }
}
