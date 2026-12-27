package org.example;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException {

        String[] testCases = {
                "*2\r\n$3\r\nGET\r\n$4\r\nname\r\n",
                "*3\r\n$3\r\nSET\r\n$4\r\nname\r\n$5\r\nHarsh\r\n",
                "*1\r\n$4\r\nPING\r\n",
                "*0\r\n"
        };

        respParser parser = new respParser();

        for (int i = 0; i < testCases.length; i++) {

            byte[] bytes = testCases[i].getBytes(StandardCharsets.UTF_8);

            ByteArrayInputStream input = new ByteArrayInputStream(bytes);

            List<String> result = parser.readArrayString(input);

            System.out.println("Test " + (i + 1) + ": " + result);
        }
    }
}