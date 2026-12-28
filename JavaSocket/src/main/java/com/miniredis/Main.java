package com.miniredis;

import com.miniredis.protocol.RespSerializer;
import com.miniredis.server.RedisServer;

import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        RedisServer server = new RedisServer(6380);
        server.start();
    }
}