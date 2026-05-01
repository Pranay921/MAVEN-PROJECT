package com.devops.multitool.controller;

import com.devops.multitool.model.ApiKey;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Controller for the API Key Manager tool.
 * Stores API keys locally with basic Base64 obfuscation.
 */
public class ApiKeyController {

    private static final String STORE_DIR = System.getProperty("user.home")
            + File.separator + ".devops-multitool";
    private static final String KEYS_FILE = STORE_DIR + File.separator + "apikeys.json";
    private final Gson gson = new Gson();

    public ApiKeyController() {
        try {
            Files.createDirectories(Paths.get(STORE_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Save a new API key (stored with Base64 encoding for basic obfuscation).
     */
    public void saveKey(ApiKey apiKey) {
        // Encode key before saving
        String encoded = Base64.getEncoder().encodeToString(apiKey.getKey().getBytes());
        apiKey.setKey(encoded);

        List<ApiKey> keys = loadKeysRaw();
        keys.add(apiKey);
        writeKeys(keys);
    }

    /**
     * Load all API keys (decoded).
     */
    public List<ApiKey> loadKeys() {
        List<ApiKey> keys = loadKeysRaw();
        for (ApiKey k : keys) {
            try {
                k.setKey(new String(Base64.getDecoder().decode(k.getKey())));
            } catch (Exception e) {
                // key wasn't encoded, keep as-is
            }
        }
        return keys;
    }

    /**
     * Delete a key by index.
     */
    public void deleteKey(int index) {
        List<ApiKey> keys = loadKeysRaw();
        if (index >= 0 && index < keys.size()) {
            keys.remove(index);
            writeKeys(keys);
        }
    }

    /**
     * Retrieve the raw (decoded) key value at the given index.
     */
    public String getKeyValue(int index) {
        List<ApiKey> keys = loadKeys();
        if (index >= 0 && index < keys.size()) {
            return keys.get(index).getKey();
        }
        return "";
    }

    private List<ApiKey> loadKeysRaw() {
        try {
            Path path = Paths.get(KEYS_FILE);
            if (!Files.exists(path)) return new ArrayList<>();
            String content = Files.readString(path);
            if (content.isBlank()) return new ArrayList<>();
            Type listType = new TypeToken<ArrayList<ApiKey>>() {}.getType();
            List<ApiKey> keys = gson.fromJson(content, listType);
            return keys != null ? keys : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void writeKeys(List<ApiKey> keys) {
        try {
            Files.writeString(Paths.get(KEYS_FILE), gson.toJson(keys));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
