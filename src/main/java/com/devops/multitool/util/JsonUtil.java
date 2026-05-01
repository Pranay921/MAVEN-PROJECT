package com.devops.multitool.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

/**
 * Utility class for JSON parsing using Gson.
 */
public class JsonUtil {

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    /**
     * Parse a JSON string into a JsonElement for manual traversal.
     */
    public static JsonElement parse(String json) {
        return JsonParser.parseString(json);
    }

    /**
     * Deserialize a JSON string into an object of the given class.
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    /**
     * Serialize an object to a JSON string.
     */
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }
}
