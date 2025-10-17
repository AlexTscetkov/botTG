```
package org.example;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.OkHttpClient;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;



public class Bot extends TelegramLongPollingBot {

    private final String WEATHER_API_KEY = "2adab82a19e2d7808d4569e4e8f59a7f";
            private final OkHttpClient client = new OkHttpClient();

    @Override
    public String getBotUsername() {
        return "weatherTsvetkovBot";
    }

    @Override
    public String getBotToken() {
        return "8214199105:AAGi2QP7noFPSauvAQVbSGV9VM0v-YDJ7Pw";
    }

    @Override
public void onUpdateReceived(Update update){
    if (update.hasMessage() && update.getMessage().hasText()){
        String messageText = update.getMessage().getText();
        long chatId = update.getMessage().getChatId();
        String lowerMessage = messageText.toLowerCase().trim();

            System.out.println("DEBUG: Получено сообщение: '" + messageText + "'");

        if(lowerMessage.startsWith("погода")){
            System.out.println("DEBUG: Обрабатываю команду погода");
            handleWeatherCommand(chatId, messageText);
        } else if (messageText.equalsIgnoreCase("/start")) {
            sendText(chatId,"Привет! Здесь ты можешь узнать погоду.");
        }else {
            sendText(chatId,"Напиши слово 'погода' и 'название города', и ты увидишь какая погода в выбранном городе). Пиши без кавычек, можно с маленькой буквы.");
        }
    }
    }
private void handleWeatherCommand(long chatId,String message){
    System.out.println("DEBUG: handleWeatherCommand вызван с: '" + message + "'");
    try{
    String city = message.substring(6). trim();
        System.out.println("DEBUG: Извлечен город: '" + city + "'");

    if (city.isEmpty()){
        sendText(chatId, "Привет.Напиши погода (город)");
        return;
    }
    String weatherInfo = getWeather(city);
    sendText(chatId, weatherInfo);

    } catch (Exception e) {
        sendText(chatId, "Ошибка(((");
    }
}

private String getWeather(String city) throws IOException {
    String url = "http://api.openweathermap.org/data/2.5/weather?q=" + city +
            "&appid=" + WEATHER_API_KEY + "&units=metric&lang=ru";
    Request request = new Request.Builder().url(url).build();
    try (Response response = client.newCall(request).execute()) {
        if (!response.isSuccessful()) {
            return "Город " + city + " не найден";
        }

        String responseBody = response.body().string();

        double temp = extractDouble(responseBody, "\"temp\":");
        double feelsLike = extractDouble(responseBody, "\"feels_like\":");
        int humidity = extractInt(responseBody, "\"humidity\":");
        double windSpeed = extractDouble(responseBody, "\"speed\":");
        String description = extractString(responseBody, "\"description\":\"", "\"");

        return "🌤 Погода в " + city + ":\n" +
                "📝 " + capitalize(description) + "\n" +
                "🌡 Температура: " + temp + "°C\n" +
                "💭 Ощущается как: " + feelsLike + "°C\n" +
                "💧 Влажность: " + humidity + "%\n" +
                "💨 Ветер: " + windSpeed + " м/с";
    }
}

        private double extractDouble (String json, String key){
            try {
                int index = json.indexOf(key) + key.length();
                int endIndex = json.indexOf(",", index);
                if (endIndex == -1) endIndex = json.indexOf("}", index);
                return Double.parseDouble(json.substring(index, endIndex).trim());
            } catch (Exception e) {
                return 0.0;
            }
        }

        private int extractInt (String json, String key){
            try {
                int index = json.indexOf(key) + key.length();
                int endIndex = json.indexOf(",", index);
                if (endIndex == -1) endIndex = json.indexOf("}", index);
                return Integer.parseInt(json.substring(index, endIndex).trim());
            } catch (Exception e) {
                return 0;
            }
        }
        private String extractString (String json, String startKey, String endKey){
            try {
                int startIndex = json.indexOf(startKey) + startKey.length();
                int endIndex = json.indexOf(endKey, startIndex);
                return json.substring(startIndex, endIndex);
            } catch (Exception e) {
                return "неизвестно";
            }
        }

    private String capitalize(String str){
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public void sendText(Long who, String what){
        SendMessage sm = SendMessage.builder()
                .chatId(who.toString())
                .text(what)
                .build();
        try{
            execute(sm);
        } catch (TelegramApiException e){
            throw new RuntimeException(e);
        }
    }
}
```