package com.lapka.srv;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.JsonUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TelegramService {

    private final TelegramBot bot;
    private final QwenService qwenService;
    private final TelegramUpdateListener telegramUpdateListener;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TypeReference<HashMap<String, Object>> tr = new TypeReference<HashMap<String, Object>>() {};

    public TelegramService(String token, String qwenToken) throws IOException {
        this.bot = new TelegramBot(token);
        this.qwenService = new QwenService(qwenToken);
        this.telegramUpdateListener = new TelegramUpdateListener();
        bot.setUpdatesListener(telegramUpdateListener);
    }

    public void sendMessage(long chatId, String message) {
        bot.execute(new SendMessage(chatId, message));
    }

    public class TelegramUpdateListener implements UpdatesListener {
        @Override
        public int process(List<Update> list) {
            list.forEach(update -> {
                if (update.message() != null && update.message().text() != null && !update.message().text().isEmpty()) {
                    try {
                        String result = qwenService.callLLM(update.message().text());
                        String answer = (String) objectMapper.readValue(result, tr).get("conversational_reply");
                        sendMessage(update.message().from().id(), answer);
                    } catch (NoApiKeyException | InputRequiredException | JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        }
    }
}
