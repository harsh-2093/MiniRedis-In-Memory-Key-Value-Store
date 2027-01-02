package com.miniredis.persistence;

import com.miniredis.storage.RedisStore;

import java.nio.file.Path;
import java.util.List;

public class AofTest {
    public static void main(String[] args) throws Exception {
        RedisStore redisStore = new RedisStore();

        AofManager manager = new AofManager(Path.of("appendonly.aof"));

        manager.recover(redisStore);

        System.out.println(redisStore.get("name"));
        System.out.println(redisStore.get("city"));
    }
}
