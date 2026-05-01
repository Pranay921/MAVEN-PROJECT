package com.devops.multitool.model;

/**
 * Model class representing weather data from OpenWeatherMap API.
 */
public class WeatherData {
    private String city;
    private double temperature;
    private int humidity;
    private String condition;
    private String icon;
    private double feelsLike;
    private double windSpeed;

    public WeatherData() {}

    public WeatherData(String city, double temperature, int humidity, String condition, String icon, double feelsLike, double windSpeed) {
        this.city = city;
        this.temperature = temperature;
        this.humidity = humidity;
        this.condition = condition;
        this.icon = icon;
        this.feelsLike = feelsLike;
        this.windSpeed = windSpeed;
    }

    // Getters and Setters
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public double getFeelsLike() { return feelsLike; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }

    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
}
