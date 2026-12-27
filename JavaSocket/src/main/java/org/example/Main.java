package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket=new ServerSocket(6380);
        System.out.println("Port opend at 6380");

        Socket clientSocket=serverSocket.accept();
        System.out.println("Client is accepted");

        InputStream input=clientSocket.getInputStream();
        OutputStream output=clientSocket.getOutputStream();

        byte[] buffer=new byte[1024];
        int byteRead;

        while(true)
        {
            byteRead= input.read(buffer);

            if(byteRead==-1)
            {

                break;
            }
            String message=new String(buffer,0,byteRead);

            System.out.println(message);
            output.write("PONG".getBytes(StandardCharsets.UTF_8));

        }

        clientSocket.close();
        serverSocket.close();

    }
}