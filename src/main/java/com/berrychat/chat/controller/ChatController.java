package com.berrychat.chat.controller;

import com.berrychat.chat.dto.ChatDtos.*;
import com.berrychat.chat.service.ChatService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class ChatController {
    private final ChatService chat;
    private final SimpMessagingTemplate broker;
    public ChatController(ChatService chat, SimpMessagingTemplate broker) { this.chat = chat; this.broker = broker; }

    @GetMapping("/api/users")
    public List<UserItem> search(@RequestParam String q, Principal p) { return chat.search(id(p), q); }

    @PostMapping("/api/conversations")
    public ConversationItem open(@Valid @RequestBody Open o, Principal p) { return chat.open(id(p), o.userId()); }

    @GetMapping("/api/conversations")
    public List<ConversationItem> list(Principal p) { return chat.list(id(p)); }

    @GetMapping("/api/conversations/{conversationId}/messages")
    public List<MessageView> history(@PathVariable("conversationId") Long conversationId,
            @RequestParam(name = "before", defaultValue = "9223372036854775807") Long before, Principal p) {
        return chat.history(id(p), conversationId, before);
    }

    @MessageMapping("/chat.send")
    public void send(@Valid @Payload Send s, Principal p) {
        Delivery d = chat.send(id(p), s);
        d.recipients().forEach(r -> broker.convertAndSendToUser(r.toString(), "/queue/messages", d.message()));
    }

    private Long id(Principal p) { return Long.valueOf(p.getName()); }
}
