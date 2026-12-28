package com.miniredis.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class RedisServer {
    private final int port;

    public RedisServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        ServerSocket serverSocket=new ServerSocket(port);
        System.out.println("Port opened "+port);

        Socket clientSocket=serverSocket.accept();
        System.out.println("client connected");

        ClientHandler clientHandler=new ClientHandler(clientSocket);
        clientHandler.run();
    }

}
