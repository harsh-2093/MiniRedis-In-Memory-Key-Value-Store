package com.miniredis.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RedisStore {
    private Map<String,Entry> db=new ConcurrentHashMap<>();

    public void set(String key,String value)
    {
        Entry entry=new Entry(value);
        db.put(key, entry);
    }

    public String get(String key)
    {
        Entry entry= db.get(key);
        if(entry==null)return null;

        if(entry.getExpireAtMillis()!=null)
        {
            if(entry.getExpireAtMillis()<=System.currentTimeMillis())
            {
                delete(key);
                return null;
            }

        }
        return entry.getValue();
    }

    public boolean delete(String key)
    {

        return db.remove(key) != null;

    }

    public boolean exists(String key)
    {
        Entry entry= db.get(key);
        if(entry==null)return false;

        if(entry.getExpireAtMillis()!=null)
        {
            if(entry.getExpireAtMillis()<=System.currentTimeMillis())
            {
                delete(key);
                return false;
            }
        }
        return true;
    }

    public boolean expire(String key,long seconds)
    {
        Entry entry=db.get(key);

        if(entry==null)return false;

        long expire=System.currentTimeMillis()+(seconds*1000);
        entry.setExpireAtMillis(expire);
        return true;
    }

    public long ttl(String key)
    {
        Entry entry=db.get(key);

        if(entry==null)return -2;
        if(entry.getExpireAtMillis()==null)return -1;
        if(entry.getExpireAtMillis()<=System.currentTimeMillis())
        {
            delete(key);
            return -2;
        }

        long remSeconds=(entry.getExpireAtMillis()-System.currentTimeMillis())/1000;
        return remSeconds;
    }

}
