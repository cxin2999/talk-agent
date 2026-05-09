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

import java.util.List;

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
}
