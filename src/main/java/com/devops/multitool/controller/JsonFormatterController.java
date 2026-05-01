package com.devops.multitool.controller;

import com.google.gson.*;

/**
 * Controller for the JSON Formatter tool.
 * Provides formatting, minification, and validation of JSON.
 */
public class JsonFormatterController {

    private static final Gson prettyGson = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .disableHtmlEscaping()
            .create();

    private static final Gson compactGson = new GsonBuilder()
            .disableHtmlEscaping()
            .create();

    /**
     * Pretty-print the given JSON string.
     */
    public String format(String json) throws JsonSyntaxException {
        JsonElement element = JsonParser.parseString(json);
        return prettyGson.toJson(element);
    }

    /**
     * Minify (compact) the given JSON string.
     */
    public String minify(String json) throws JsonSyntaxException {
        JsonElement element = JsonParser.parseString(json);
        return compactGson.toJson(element);
    }

    /**
     * Validate the given JSON string.
     * Returns null if valid, or an error message if invalid.
     */
    public String validate(String json) {
        try {
            JsonParser.parseString(json);
            return null; // valid
        } catch (JsonSyntaxException e) {
            return e.getMessage();
        }
    }

    /**
     * Count the number of keys in a JSON object/array.
     */
    public String getStats(String json) {
        try {
            JsonElement element = JsonParser.parseString(json);
            int depth = getDepth(element);
            int keys = countKeys(element);
            int size = json.length();
            return String.format("Size: %d chars  |  Keys: %d  |  Depth: %d", size, keys, depth);
        } catch (Exception e) {
            return "Unable to analyze";
        }
    }

    private int countKeys(JsonElement element) {
        int count = 0;
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            count += obj.size();
            for (var entry : obj.entrySet()) {
                count += countKeys(entry.getValue());
            }
        } else if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                count += countKeys(item);
            }
        }
        return count;
    }

    private int getDepth(JsonElement element) {
        if (element.isJsonObject()) {
            int max = 0;
            for (var entry : element.getAsJsonObject().entrySet()) {
                max = Math.max(max, getDepth(entry.getValue()));
            }
            return 1 + max;
        } else if (element.isJsonArray()) {
            int max = 0;
            for (JsonElement item : element.getAsJsonArray()) {
                max = Math.max(max, getDepth(item));
            }
            return 1 + max;
        }
        return 0;
    }
}
