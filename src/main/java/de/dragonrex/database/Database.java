package de.dragonrex.database;

import java.util.HashMap;
import java.util.Map;

public class Database {
    public Map<String, String> values = new HashMap<>();

    public void put(String k, String v) {
        values.put(k, v);
    }

    @Override
    public String toString() {
        return values.toString();
    }
}

