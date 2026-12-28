package com.miniredis;

import com.miniredis.protocol.RespSerializer;

public class Main {

    public static void main(String[] args) {

        RespSerializer serializer = new RespSerializer();

        // Test 1: Simple String
        System.out.println("Test 1: Simple String");
        System.out.println(
                serializer.simpleString("PONG")
                        .replace("\r", "\\r")
                        .replace("\n", "\\n")
        );

        // Test 2: Error
        System.out.println("\nTest 2: Error");
        System.out.println(
                serializer.error("unknown command")
                        .replace("\r", "\\r")
                        .replace("\n", "\\n")
        );

        // Test 3: Integer
        System.out.println("\nTest 3: Integer");
        System.out.println(
                serializer.integer(100)
                        .replace("\r", "\\r")
                        .replace("\n", "\\n")
        );

        // Test 4: Bulk String
        System.out.println("\nTest 4: Bulk String");
        System.out.println(
                serializer.bulkString("Hello")
                        .replace("\r", "\\r")
                        .replace("\n", "\\n")
        );

        // Test 5: UTF-8 byte length
        System.out.println("\nTest 5: UTF-8 Bulk String");
        System.out.println(
                serializer.bulkString("你好")
                        .replace("\r", "\\r")
                        .replace("\n", "\\n")
        );
    }
}