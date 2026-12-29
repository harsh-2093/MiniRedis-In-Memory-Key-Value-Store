package com.miniredis;

import com.miniredis.server.ClientHandler;
import com.miniredis.storage.RedisStore;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class RedisServer {
    private final int port;
    private final RedisStore redisStore=new RedisStore();
    int client=0;

    public RedisServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {

        ServerSocket serverSocket=new ServerSocket(port);
        System.out.println("Port opened "+port);

        while(true)
        {
            client++;
            Socket clientSocket=serverSocket.accept();
            System.out.println("client connected= "+client);
            ClientHandler clientHandler=new ClientHandler(clientSocket, redisStore);
            Thread thread=new Thread(clientHandler);
            thread.start();
        }

    }

}
