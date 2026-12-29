
package com.miniredis.protocol;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RespParser {

    private int readLength(InputStream input) throws IOException {

        StringBuilder sb = new StringBuilder();

        while (true) {
            int data = input.read();

            if (data == -1) {
                throw new IOException("Unexpected end of stream");
            }

            if (data == '\r') {
                int next = input.read();

                if (next != '\n') {
                    throw new IOException("Invalid RESP line ending");
                }

                break;
            }

            sb.append((char) data);
        }

        try {
            return Integer.parseInt(sb.toString());
        } catch (NumberFormatException e) {
            throw new IOException("Invalid RESP length", e);
        }
    }

    public String readBulkString(InputStream input) throws IOException {

        // Step 1: Read and validate '$'
        int prefix = input.read();

        if (prefix != '$') {
            throw new IOException("Expected bulk string prefix '$'");
        }

        // Step 2: Read the bulk string length
        int lengthToRead = readLength(input);

        if (lengthToRead < 0) {
            throw new IOException("Invalid bulk string length");
        }

        // Step 3: Read the actual string bytes
        byte[] buffer = input.readNBytes(lengthToRead);

        if (buffer.length != lengthToRead) {
            throw new IOException("Unexpected end of stream");
        }

        // Step 4: Validate ending CRLF
        int data = input.read();

        if (data == '\r') {
            int next = input.read();

            if (next == '\n') {
                return new String(buffer, StandardCharsets.UTF_8);
            }
        }

        throw new IOException("Invalid bulk string syntax");
    }

    public List<String> readArrayString(InputStream input) throws IOException {

        // Step 1: Read and validate '*'
        int prefix = input.read();

        if(prefix==-1)
        {
            return null;
        }

        if (prefix != '*') {
            throw new IOException("Expected array prefix '*'");
        }


        // Step 2: Read array length
        int arrayLength = readLength(input);

        if (arrayLength < 0) {
            throw new IOException("Invalid array length");
        }

        // Step 3: Read each bulk string
        List<String> messages = new ArrayList<>();

        for (int i = 0; i < arrayLength; i++) {
            messages.add(readBulkString(input));
        }

        return messages;
    }
}
