package com.miniredis.server;

import com.miniredis.persistence.AofManager;
import com.miniredis.protocol.RespParser;
import com.miniredis.protocol.RespSerializer;
import com.miniredis.storage.RedisStore;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final Set<Socket> activeClients;
    private final RedisStore redisStore;
    private final AofManager aofManager;

    public ClientHandler(Socket clientSocket, Set<Socket> activeClients, RedisStore redisStore, AofManager aofManager) {
        this.clientSocket = clientSocket;
        this.activeClients = activeClients;
        this.redisStore = redisStore;
        this.aofManager = aofManager;
    }

    @Override
    public void run() {
        List<String> commands;
        try(Socket socket=clientSocket){
            InputStream input=socket.getInputStream();
            OutputStream output=socket.getOutputStream();
            RespParser respParser=new RespParser();
            RespSerializer respSerializer=new RespSerializer();

            while(true) {
                commands = respParser.readArrayString(input);

                if (commands == null) break;
                if (commands.isEmpty()) {
                    output.write(respSerializer.error("empty command").getBytes(StandardCharsets.UTF_8));
                    continue;
                }
                System.out.println(commands);
                if (commands.get(0).equalsIgnoreCase("PING")) {
                    if (commands.size() == 1) {
                        String response = respSerializer.simpleString("PONG");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    } else if (commands.size() == 2) {
                        String response = respSerializer.bulkString(commands.get(1));
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    } else {
                        String response = respSerializer.error("wrong number of arguments for 'ping' command");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                } else if (commands.get(0).equalsIgnoreCase("ECHO")) {
                    if (commands.size() == 2) {
                        String response = respSerializer.bulkString(commands.get(1));
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    } else {
                        String response = respSerializer.error("wrong no of arguments");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                } else if (commands.get(0).equalsIgnoreCase("SET")) {
                    try {
                        if (commands.size() == 3) {
                            aofManager.appendCommand(commands);
                            String key = commands.get(1);
                            String val = commands.get(2);
                            redisStore.set(key, val);
                            String response = respSerializer.simpleString("OK");
                            output.write(response.getBytes(StandardCharsets.UTF_8));

                        } else {
                            String response = respSerializer.error("wrong no of arguments for SET");
                            output.write(response.getBytes(StandardCharsets.UTF_8));
                        }
                    }
                    catch (IOException e)
                    {
                        output.write(
                                respSerializer.error("AOF write failed")
                                        .getBytes(StandardCharsets.UTF_8)
                        );
                    }
                } else if (commands.get(0).equalsIgnoreCase("GET")) {
                    if (commands.size() == 2) {
                        String key = commands.get(1);
                        String result = redisStore.get(key);
                        String response;
                        if (result == null) {
                            response = respSerializer.nullBulkString();
                        } else {
                            response = respSerializer.bulkString(result);
                        }
                        output.write(response.getBytes(StandardCharsets.UTF_8));

                    } else {
                        String response = respSerializer.error("wrong no of arguments for GET");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                } else if (commands.get(0).equalsIgnoreCase("DEL")) {
                    if (commands.size() == 2) {

                        String key = commands.get(1);
                        boolean exist = redisStore.delete(key);
                        if(exist)
                        {
                            aofManager.appendCommand(commands);
                        }
                        int result;
                        if (exist == true) result = 1;
                        else result = 0;
                        String response = respSerializer.integer(result);
                        output.write(response.getBytes(StandardCharsets.UTF_8));

                    } else {
                        String response = respSerializer.error("wrong no of arguments for DEL");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                }else if (commands.get(0).equalsIgnoreCase("EXISTS")) {
                    if (commands.size() == 2) {
                        String key = commands.get(1);
                        boolean exist = redisStore.exists(key);
                        int result;
                        if (exist == true) result = 1;
                        else result = 0;
                        String response = respSerializer.integer(result);
                        output.write(response.getBytes(StandardCharsets.UTF_8));

                    } else {
                        String response = respSerializer.error("wrong no of arguments for EXISTS");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                } else if (commands.get(0).equalsIgnoreCase("EXPIRE")) {
                    if (commands.size() == 3) {
                        String key = commands.get(1);
                        String value=commands.get(2);
                        try {
                            boolean exists=redisStore.exists(key);
                            long seconds=Long.parseLong(value);
                            long deadline=redisStore.calculateExpireAt(seconds);


                            List<String> aofCommand = List.of(
                                    "PEXPIREAT",
                                    key,
                                    String.valueOf(deadline)
                            );

                            int result;
                            if (exists == true)
                            {

                                aofManager.appendCommand(aofCommand);
                                redisStore.expireAt(key,deadline);
                                result=1;
                            }
                            else result = 0;
                            String response = respSerializer.integer(result);
                            output.write(response.getBytes(StandardCharsets.UTF_8));
                        }
                        catch (NumberFormatException e)
                        {
                            String response = respSerializer.error("invalid expire time");
                            output.write(response.getBytes(StandardCharsets.UTF_8));
                        }
                        catch (IOException q)
                        {
                            String response = respSerializer.error("aof write faliure");
                            output.write(response.getBytes(StandardCharsets.UTF_8));
                        }

                    } else {
                        String response = respSerializer.error("wrong no of arguments for EXPIRE");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                }else if (commands.get(0).equalsIgnoreCase("TTL")) {
                    if (commands.size() == 2) {
                        String key = commands.get(1);
                        long result = redisStore.ttl(key);

                        String response = respSerializer.integer(result);
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    } else {
                        String response = respSerializer.error("wrong no of arguments for TTL");
                        output.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                }
                else {
                    String response = respSerializer.error("unknown command");
                    output.write(response.getBytes(StandardCharsets.UTF_8));
                }
            }

        }catch (IOException e)
        {
            System.out.println("Client connection closed: " + e.getMessage());
        }
        finally {
            activeClients.remove(clientSocket);
        }
    }
}
