package com.miniredis.persistence;

import com.miniredis.protocol.RespParser;
import com.miniredis.storage.RedisStore;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class AofManager {

    private final Path filePath;
    private final RespParser respParser = new RespParser();

    public AofManager(Path filePath) {
        this.filePath = filePath;
    }

    public synchronized void  appendCommand(List<String> command) throws IOException {
        StringBuilder sb = new StringBuilder();

        sb.append("*").append(command.size()).append("\r\n");

        for (String value : command) {
            byte[] bytes = value.getBytes(StandardCharsets.UTF_8);

            sb.append("$")
                    .append(bytes.length)
                    .append("\r\n");

            sb.append(value).append("\r\n");
        }
        Files.writeString(
                filePath,
                sb.toString(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND
        );
    }

    public void recover(RedisStore redisStore) {
        if (!Files.exists(filePath)) {
            return;
        }
        try (InputStream input = Files.newInputStream(filePath)) {
            while (true) {
                List<String> commands = respParser.readArrayString(input);
                if (commands == null) break;

                if (commands.get(0).equalsIgnoreCase("SET")) {
                    if (commands.size() == 3) {
                        String key = commands.get(1);
                        String val = commands.get(2);
                        redisStore.set(key, val);

                    }
                }
                else if (commands.get(0).equalsIgnoreCase("DEL")) {
                    if (commands.size() == 2) {
                        String key = commands.get(1);
                        redisStore.delete(key);
                    }
                }
                else if(commands.get(0).equalsIgnoreCase("PEXPIREAT"))
                {
                    if (commands.size() == 3) {
                        String key = commands.get(1);
                        long timeStamp= Long.parseLong(commands.get(2));
                        redisStore.expireAt(key,timeStamp);

                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}