package com.devops.multitool.controller;

import com.devops.multitool.model.WeatherData;
import com.devops.multitool.util.HttpUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Controller for the Weather tool.
 * Fetches weather data from OpenWeatherMap API.
 */
public class WeatherController {

    private static final String API_KEY = "964b2a220e0eef0ef4e5726dee047d95";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    /**
     * Fetches weather data for the given city.
     *
     * @param city the city name
     * @return WeatherData object with parsed results
     * @throws Exception if API call or parsing fails
     */
    public WeatherData getWeather(String city) throws Exception {
        String url = BASE_URL + "?q=" + city.trim().replace(" ", "%20")
                + "&appid=" + API_KEY
                + "&units=metric";

        String response = HttpUtil.get(url);
        JsonObject json = JsonParser.parseString(response).getAsJsonObject();

        WeatherData data = new WeatherData();
        data.setCity(json.get("name").getAsString());
        data.setTemperature(json.getAsJsonObject("main").get("temp").getAsDouble());
        data.setFeelsLike(json.getAsJsonObject("main").get("feels_like").getAsDouble());
        data.setHumidity(json.getAsJsonObject("main").get("humidity").getAsInt());
        data.setWindSpeed(json.getAsJsonObject("wind").get("speed").getAsDouble());

        // Weather condition and icon
        JsonObject weather = json.getAsJsonArray("weather").get(0).getAsJsonObject();
        data.setCondition(weather.get("description").getAsString());
        data.setIcon(weather.get("icon").getAsString());

        return data;
    }

    /**
     * Returns the URL for a weather icon.
     */
    public String getIconUrl(String iconCode) {
        return "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
    }
}
