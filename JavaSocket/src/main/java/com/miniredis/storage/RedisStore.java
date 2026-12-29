package com.miniredis.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RedisStore {
    private Map<String,String> db=new ConcurrentHashMap<>();

    public void set(String key,String value)
    {
        db.put(key, value);
    }

    public String get(String key)
    {
        return db.get(key);
    }

    public Boolean delete(String key)
    {

        return db.remove(key) != null;

    }

}
