package com.devops.multitool.controller;

import com.devops.multitool.model.CurrencyData;
import com.devops.multitool.util.HttpUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Controller for the Currency Converter tool.
 * Uses the open.er-api.com free endpoint (no key required).
 */
public class CurrencyController {

    private static final String BASE_URL = "https://open.er-api.com/v6/latest/";

    /** List of supported currency codes */
    public static final String[] CURRENCIES = {
        "USD", "EUR", "GBP", "INR", "JPY", "CAD", "AUD", "CHF",
        "CNY", "SEK", "NZD", "MXN", "SGD", "HKD", "NOK", "KRW",
        "TRY", "RUB", "BRL", "ZAR", "AED", "SAR"
    };

    /**
     * Converts the given amount from one currency to another.
     *
     * @param from   source currency code
     * @param to     target currency code
     * @param amount amount to convert
     * @return CurrencyData with results
     * @throws Exception if API call or parsing fails
     */
    public CurrencyData convert(String from, String to, double amount) throws Exception {
        String url = BASE_URL + from;
        String response = HttpUtil.get(url);

        JsonObject json = JsonParser.parseString(response).getAsJsonObject();
        JsonObject rates = json.getAsJsonObject("rates");

        double rate = rates.get(to).getAsDouble();
        double converted = amount * rate;

        CurrencyData data = new CurrencyData();
        data.setFromCurrency(from);
        data.setToCurrency(to);
        data.setAmount(amount);
        data.setRate(rate);
        data.setConvertedAmount(Math.round(converted * 100.0) / 100.0);

        return data;
    }
}
