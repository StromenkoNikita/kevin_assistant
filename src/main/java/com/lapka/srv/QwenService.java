package com.lapka.srv;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.protocol.Protocol;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class QwenService {
    private final Generation gen;
    private final Message systemMsg;

    private final int MAX_MESSAGES = 20;
    private final String token;

    private final Deque<Message> msgWindow = new ArrayDeque<>();

    public QwenService(String token) throws IOException {
        gen = new Generation(Protocol.HTTP.getValue(), "https://dashscope-intl.aliyuncs.com/api/v1");
        systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content(Files.readString(Path.of("C:\\java_projects\\qwen-integration\\src\\main\\resources\\prompt\\Kevin_v1.md"), StandardCharsets.UTF_8))
                .build();
        this.token = token;
    }

    public String callLLM(String userMessage) throws NoApiKeyException, InputRequiredException {
        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(userMessage)
                .build();
        msgWindow.addLast(userMsg);
        trimWindow();

        List<Message> msgList = new ArrayList<>(msgWindow.size() + 1);
        msgList.add(systemMsg);
        msgList.addAll(msgWindow);

        GenerationParam param = GenerationParam.builder()
                .apiKey(token)
                .model("qwen-plus")
                .messages(msgList)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();

        GenerationResult result = gen.call(param);

        try {
            String assistantReply = result.getOutput().getChoices().getFirst().getMessage().getContent();
            if (assistantReply != null && !assistantReply.isEmpty()) {
                Message assistantMsg = Message.builder()
                        .role(Role.ASSISTANT.getValue())
                        .content(assistantReply)
                        .build();
                msgWindow.addLast(assistantMsg);
                trimWindow();
            }
        } catch (Exception e) {
            System.err.println("Не удалось сохранить ответ ассистента в контекст: " + e.getMessage());
        }

        return result.getOutput().getChoices().getFirst().getMessage().getContent();
    }

    private void trimWindow() {
        while (msgWindow.size() > MAX_MESSAGES) {
            msgWindow.removeFirst();
        }
    }
}

