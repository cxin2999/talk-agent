package com.cxin.talkagent.service;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.cxin.talkagent.infrastructure.constant.PromptConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class TjcTalkAgentService {

//    public TjcTalkAgentService() {
//        DashScopeApi dashScopeApi = DashScopeApi.builder()
//                .apiKey(System.getenv("AI_DASHSCOPE_API_KEY"))
//                .build();
//
//        this.chatModel = DashScopeChatModel.builder()
//                .dashScopeApi(dashScopeApi)
//                .defaultOptions(DashScopeChatOptions.builder()
//                        // Note: model must be set when use options build.
//                        .withModel("qwen3.5-plus")
//                        .withTemperature(0.5)
//                        .withMaxToken(1000)
//                        .build())
//                .build();
//    }
//
//    private final DashScopeChatModel chatModel;

    @Resource
    private DashScopeChatModel chatModel;



    public String chat(String question) {
        SystemMessage systemMsg = new SystemMessage(PromptConstant.TJC_CHAT_PROMPT);
        UserMessage userMsg = new UserMessage(question);
        // 与聊天模型一起使用
        List<Message> messages = List.of(systemMsg, userMsg);
        Prompt prompt = new Prompt(messages);
        log.info("question: {}", question);
        ChatResponse chatResponse = chatModel.call(prompt);

        return chatResponse.getResult().getOutput().getText();
    }

    public void chatStream(String question) {
        log.info("question: {}", question);
        Prompt prompt = getPrompt(question);
        Flux<ChatResponse> stream = chatModel.stream(prompt);

        StringBuilder completeAnswer = new StringBuilder();

        AtomicInteger lastProcessedPos = new AtomicInteger(0);

        stream.doOnNext(chunk -> {
                    String text = chunk.getResult().getOutput().getText();
                    completeAnswer.append(text);
                    String full = completeAnswer.toString();

                    int searchFrom = lastProcessedPos.get();
                    int len = full.length();
                    int newEnd = searchFrom;

                    for (int i = searchFrom; i < len; i++) {
                        char c = full.charAt(i);
                        if (c == '。' || c == '！' || c == '？' || c == '!' || c == '?' || c == '\n') {
                            String sentence = full.substring(searchFrom, i + 1).trim();
                            if (!sentence.isEmpty()) {
                                // TODO: 转为语音返回给客户端
                                System.out.println("TTS: " + sentence);
                            }
                            searchFrom = i + 1;
                            newEnd = i + 1;
                        }
                    }
                    lastProcessedPos.set(newEnd);
                }).doOnComplete(
                        () -> {
                            String remaining = completeAnswer.substring(lastProcessedPos.get()).trim();
                            if (!remaining.isEmpty()) {
                                // TODO: 转为语音返回给客户端
                                System.out.println("TTS remaining: " + remaining);
                            }
                            System.out.println("completeAnswer: " + completeAnswer);
                        }
                )
                .blockLast();
    }

    private static Prompt getPrompt(String question) {
        SystemMessage systemMsg = new SystemMessage(PromptConstant.TJC_CHAT_PROMPT);
        UserMessage userMsg = new UserMessage(question);
        // 与聊天模型一起使用
        List<Message> messages = List.of(systemMsg, userMsg);
        return new Prompt(messages);
    }



}
