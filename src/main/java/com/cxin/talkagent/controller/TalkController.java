package com.cxin.talkagent.controller;

import com.cxin.talkagent.service.TjcTalkAgentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/talk")
public class TalkController {
    @Resource
    private TjcTalkAgentService tjcTalkAgentService;

    @GetMapping("/chatWithTjc")
    public String chat(String question) {
        return tjcTalkAgentService.chat(question);
    }

    @GetMapping("/chatWithTjcStream")
    public void chatStream(String question) {
        tjcTalkAgentService.chatStream(question);
    }
}
