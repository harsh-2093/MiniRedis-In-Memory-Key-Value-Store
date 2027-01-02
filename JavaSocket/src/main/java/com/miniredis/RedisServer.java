package com.miniredis;

import com.miniredis.persistence.AofManager;
import com.miniredis.server.ClientHandler;
import com.miniredis.storage.RedisStore;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.*;

public class RedisServer {

    private final int port;
    private final RedisStore redisStore=new RedisStore();
    private final ExecutorService executor= Executors.newFixedThreadPool(4);
    int client=0;
    private volatile boolean running = true;
    private ServerSocket serverSocket;
    private final Set<Socket> activeClients= ConcurrentHashMap.newKeySet();
    private final ScheduledExecutorService scheduler=Executors.newSingleThreadScheduledExecutor();
    private final AofManager aofManager=new AofManager(Path.of("appendonly.aof"));

    public RedisServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {

        aofManager.recover(redisStore);
        serverSocket=new ServerSocket(port);
        scheduler.scheduleAtFixedRate(
                redisStore::cleanupExpiredKeys,
                1,
                1,
                TimeUnit.SECONDS
        );
        System.out.println("Port opened "+port);

        while(running)
        {

            try {
                Socket clientSocket = serverSocket.accept();
                activeClients.add(clientSocket);
                client++;
                System.out.println("client connected= " + client);
                ClientHandler clientHandler=new ClientHandler(clientSocket,activeClients,redisStore,aofManager);
                executor.submit(clientHandler);
            }
            catch (IOException e)
            {
                if(running)
                {
                    throw e;
                }
                break;
            }

        }

    }

    public void shutdown(){
        running=false;
        try{
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();

            }
        }catch (IOException e){
            System.out.println("Error closing server: " + e.getMessage());
        }
        for(Socket socket:activeClients)
        {
            try {
                socket.close();
            }catch (IOException e)
            {
                System.out.println("Error closing client: " + e.getMessage());
            }
        }
        executor.shutdown();

        try{
            if(!executor.awaitTermination(5,java.util.concurrent.TimeUnit.SECONDS)){
                executor.shutdownNow();
            }

        }catch(InterruptedException e)
        {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        scheduler.shutdown();

        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("Redis server shutdown complete.");
    }

}
