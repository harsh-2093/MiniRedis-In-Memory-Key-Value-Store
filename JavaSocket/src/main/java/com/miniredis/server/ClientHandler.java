package com.miniredis.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler {
    private final Socket clientSocket;

    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    public void run() throws IOException {
        InputStream input=clientSocket.getInputStream();
        OutputStream output=clientSocket.getOutputStream();

        byte[] buffer=new byte[1024];
        int byteRead;
        String message;
        while(true)
        {
            byteRead= input.read(buffer);

            if(byteRead==-1)break;
            message=new String(buffer,0,byteRead, StandardCharsets.UTF_8);
            System.out.println("Received "+message);
            output.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
        }
    }
}
