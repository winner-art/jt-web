package com.jt.common.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * 本地 Mock：用 JVM 内存 Map 代替 Redis，支持过期时间，重启即失效。
 */
@Service
public class RedisService {

    private static class Value {

        private final String data;

        private final long expireAt;

        private Value(String data, long expireAt) {
            this.data = data;
            this.expireAt = expireAt;
        }
    }

    private final Map<String, Value> store = new ConcurrentHashMap<String, Value>();

    public String get(String key) {
        Value value = this.store.get(key);
        if (value == null) {
            return null;
        }
        if (value.expireAt > 0 && value.expireAt < System.currentTimeMillis()) {
            this.store.remove(key);
            return null;
        }
        return value.data;
    }

    public void set(String key, String value) {
        this.store.put(key, new Value(value, 0));
    }

    public void set(String key, String value, int seconds) {
        long expireAt = seconds > 0 ? System.currentTimeMillis() + seconds * 1000L : 0;
        this.store.put(key, new Value(value, expireAt));
    }

    public void del(String key) {
        this.store.remove(key);
    }
}
