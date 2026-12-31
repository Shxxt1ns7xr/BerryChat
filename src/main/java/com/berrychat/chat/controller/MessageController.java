package com.berrychat.chat.controller;

import com.berrychat.chat.dto.ChatDtos.*;
import com.berrychat.chat.service.ChatService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.*;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MessageController {
    private final ChatService chat;
    private final SimpMessagingTemplate broker;
    private final SimpUserRegistry online;
    @org.springframework.beans.factory.annotation.Autowired private com.berrychat.chat.repository.UserRepository users;

    public MessageController(ChatService chat, SimpMessagingTemplate broker, SimpUserRegistry online) {
        this.chat = chat; this.broker = broker; this.online = online;
    }

    @PostMapping("/api/conversations/{id}/files")
    public void upload(@PathVariable("id") Long id, @RequestParam("file") MultipartFile file, Principal p) {
        publish(chat.upload(user(p), id, file));
    }

    @GetMapping("/api/messages/{id}/file")
    public ResponseEntity<byte[]> download(@PathVariable("id") Long id, Principal p) {
        Download d = chat.download(user(p), id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(d.type()))
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(d.name(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
            .body(d.data());
    }

    @PutMapping("/api/messages/{id}")
    public void edit(@PathVariable("id") Long id, @Valid @RequestBody Edit body, Principal p) {
        publish(chat.edit(user(p), id, body.text()));
    }

    @DeleteMapping("/api/messages/{id}")
    public void delete(@PathVariable("id") Long id, Principal p) { publish(chat.remove(user(p), id)); }

    @PostMapping("/api/conversations/{id}/receipts")
    public void receipts(@PathVariable("id") Long id, @RequestParam("read") boolean read, Principal p) {
        Receipt receipt = chat.mark(user(p), id, read);
        if (!receipt.statuses().isEmpty()) chat.partners(user(p), id)
            .forEach(u -> broker.convertAndSendToUser(u.toString(), "/queue/receipts", receipt));
    }

    @GetMapping("/api/members")
    public long members() { return users.count(); }

    public record Person(Long id, String username, int avatar, String mood) {}

    @GetMapping("/api/explore")
    public List<Person> explore(@RequestParam(name = "q", defaultValue = "") String q, Principal p) {
        return users.findTop100ByUsernameContainingIgnoreCaseAndIdNotOrderByUsernameAsc(q.trim(), user(p)).stream()
            .map(u -> new Person(u.getId(), u.getUsername(), u.getAvatar(), u.getMood())).toList();
    }

    @GetMapping("/api/photos")
    public List<MessageView> photos(Principal p) { return chat.photos(user(p)); }

    @PutMapping("/api/messages/{id}/reaction")
    public void react(@PathVariable("id") Long id, @Valid @RequestBody React body, Principal p) {
        publish(chat.react(user(p), id, body.emoji()));
    }

    @PostMapping("/api/groups")
    public void createGroup(@Valid @RequestBody NewGroup g, Principal p) { changed(chat.createGroup(user(p), g)); }

    @GetMapping("/api/groups/{id}/members")
    public List<UserItem> groupMembers(@PathVariable("id") Long id, Principal p) { return chat.groupMembers(user(p), id); }

    @PostMapping("/api/groups/{id}/members/{userId}")
    public void addMember(@PathVariable("id") Long id, @PathVariable("userId") Long userId, Principal p) {
        changed(chat.addMember(user(p), id, userId));
    }

    @DeleteMapping("/api/groups/{id}/members/{userId}")
    public void removeMember(@PathVariable("id") Long id, @PathVariable("userId") Long userId, Principal p) {
        changed(chat.removeMember(user(p), id, userId));
    }

    private void changed(List<Long> ids) {
        ids.forEach(u -> broker.convertAndSendToUser(u.toString(), "/queue/events", "chats-changed"));
    }

    @DeleteMapping("/api/messages/{id}/me")
    public void deleteForMe(@PathVariable("id") Long id, Principal p) { publish(chat.hide(user(p), id)); }

    @GetMapping("/api/presence")
    public List<Long> presence(Principal p) {
        return chat.list(user(p)).stream().map(ConversationItem::userId).filter(java.util.Objects::nonNull)
            .filter(id -> online.getUser(id.toString()) != null).toList();
    }

    @MessageMapping("/chat.typing")
    public void typing(@Payload Typing t, Principal p) {
        chat.partners(user(p), t.conversationId())
            .forEach(id -> broker.convertAndSendToUser(id.toString(), "/queue/typing", t));
    }

    private void publish(Delivery d) {
        d.recipients().forEach(r -> broker.convertAndSendToUser(r.toString(), "/queue/messages", d.message()));
    }
    private Long user(Principal p) { return Long.valueOf(p.getName()); }
}
