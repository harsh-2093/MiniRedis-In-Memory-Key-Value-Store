package com.miniredis;

import com.miniredis.storage.RedisStore;

import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        RedisServer server = new RedisServer(6380);

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::shutdown)
        );

        server.start();

    }
}