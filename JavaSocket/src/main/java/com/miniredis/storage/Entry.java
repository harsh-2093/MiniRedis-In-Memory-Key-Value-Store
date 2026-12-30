package com.miniredis.storage;

public class Entry {
    private volatile String value;
    private volatile Long expireAtMillis;

    public Entry(String value) {
        this.value = value;
        this.expireAtMillis = null;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Long getExpireAtMillis() {
        return expireAtMillis;
    }

    public void setExpireAtMillis(Long expireAtMillis) {
        this.expireAtMillis = expireAtMillis;
    }
}
