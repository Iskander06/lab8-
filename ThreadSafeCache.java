import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ThreadSafeCache<K, V> {
    private final Map<K, V> cache = new HashMap<>();
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock readLock;
    private final Lock writeLock;

    public ThreadSafeCache() {
        this.readLock = rwLock.readLock();
        this.writeLock = rwLock.writeLock();
    }

    public V get(K key) {
        readLock.lock();
        try {
            return cache.get(key);
        } finally {
            readLock.unlock();
        }
    }

    public void put(K key, V value) {
        writeLock.lock();
        try {
            cache.put(key, value);
        } finally {
            writeLock.unlock();
        }
    }

    public V remove(K key) {
        writeLock.lock();
        try {
            return cache.remove(key);
        } finally {
            writeLock.unlock();
        }
    }

    public V computeIfAbsent(K key, java.util.function.Function<K, V> valueFactory) {
        // 1) quick-read with readLock
        readLock.lock();
        try {
            V existing = cache.get(key);
            if (existing != null) {
                return existing;
            }
        } finally {
            readLock.unlock();
        }

        // 2) upgrade to write lock
        writeLock.lock();
        try {
            // double-check
            V existing = cache.get(key);
            if (existing != null) {
                return existing;
            }
            V created = valueFactory.apply(key);
            cache.put(key, created);
            return created;
        } finally {
            writeLock.unlock();
        }
    }

    public int size() {
        readLock.lock();
        try {
            return cache.size();
        } finally {
            readLock.unlock();
        }
    }

    public void clear() {
        writeLock.lock();
        try {
            cache.clear();
        } finally {
            writeLock.unlock();
        }
    }
}
