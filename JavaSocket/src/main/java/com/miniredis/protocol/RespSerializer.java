package com.miniredis.protocol;

import java.nio.charset.StandardCharsets;

public class RespSerializer {

    public String simpleString(String message)
    {
        StringBuilder sb=new StringBuilder();

        sb.append('+');
        sb.append(message);
        sb.append("\r\n");
        return sb.toString();
    }

    public String error(String message)
    {
        StringBuilder sb=new StringBuilder();

        sb.append("-ERR ");
        sb.append(message);
        sb.append("\r\n");
        return sb.toString();
    }

    public String integer(int value)
    {
        StringBuilder sb=new StringBuilder();

        sb.append(":");
        sb.append(value);
        sb.append("\r\n");
        return sb.toString();
    }

    public String bulkString(String messsage)
    {
        byte[] bytes=messsage.getBytes(StandardCharsets.UTF_8);
        int byteLen= bytes.length;
        StringBuilder sb=new StringBuilder();

        sb.append("$"+byteLen+"\r\n"+messsage+"\r\n");
        return sb.toString();
    }

    public String nullBulkString() {
        return "$-1\r\n";
    }

}
