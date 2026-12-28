package com.berrychat.chat.service;

import com.berrychat.chat.dto.ChatDtos.*;
import com.berrychat.chat.entity.*;
import com.berrychat.chat.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ChatService {
    private final UserRepository users;
    private final ConversationRepository conversations;
    private final ConversationMemberRepository members;
    private final MessageRepository messages;
    @org.springframework.beans.factory.annotation.Autowired private FileStore files;
    @org.springframework.beans.factory.annotation.Autowired private MessageReadStatusRepository receipts;

    public ChatService(UserRepository users, ConversationRepository conversations,
            ConversationMemberRepository members, MessageRepository messages) {
        this.users = users; this.conversations = conversations; this.members = members; this.messages = messages;
    }

    public List<UserItem> search(Long me, String q) {
        if (q.isBlank()) return List.of();
        return users.findTop20ByUsernameContainingIgnoreCaseAndIdNot(q.trim(), me).stream()
            .map(u -> new UserItem(u.getId(), u.getUsername(), u.getAvatar())).toList();
    }

    public ConversationItem open(Long me, Long other) {
        if (me.equals(other)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick another user");
        User a = user(me), b = user(other);
        String key = Math.min(me, other) + ":" + Math.max(me, other);
        Conversation c = conversations.findByPairKey(key).orElseGet(() -> {
            Conversation created = conversations.save(new Conversation(key));
            members.save(new ConversationMember(created, a));
            members.save(new ConversationMember(created, b));
            return created;
        });
        return chatItem(me, c.getId(), b);
    }

    public List<ConversationItem> list(Long me) {
        return members.findByUserId(me).stream().flatMap(mine ->
            members.findByConversationId(mine.getConversation().getId()).stream()
                .filter(m -> !m.getUser().getId().equals(me))
                .map(m -> chatItem(me, m.getConversation().getId(), m.getUser())))
            .toList();
    }

    private ConversationItem chatItem(Long me, Long chatId, User other) {
        return new ConversationItem(chatId, other.getId(), other.getUsername(), other.getAvatar(), other.getMood(),
            messages.findTopByConversationIdOrderByIdDesc(chatId).map(Message::getCreatedAt).orElse(null),
            receipts.countByUserIdAndMessageConversationIdAndReadAtIsNull(me, chatId));
    }

    public List<MessageView> history(Long me, Long conversationId, Long before) {
        requireMember(me, conversationId);
        return messages.findTop50ByConversationIdAndIdLessThanOrderByIdDesc(conversationId, before).reversed().stream().map(this::view).toList();
    }

    public Delivery send(Long me, Send s) {
        requireMember(me, s.conversationId());
        Message m = messages.save(new Message(conversations.getReferenceById(s.conversationId()), user(me), s.text().trim()));
        track(m);
        return delivery(m, false);
    }

    public Receipt mark(Long me, Long conversationId, boolean read) {
        requireMember(me, conversationId);
        List<MessageReadStatus> pending = read
            ? receipts.findByUserIdAndMessageConversationIdAndReadAtIsNull(me, conversationId)
            : receipts.findByUserIdAndMessageConversationIdAndDeliveredAtIsNull(me, conversationId);
        pending.forEach(r -> { if (read) r.read(); else r.delivered(); });
        return new Receipt(conversationId, pending.stream().map(r -> r.getMessage().getId()).toList(),
            read ? "read" : "delivered");
    }

    private void track(Message m) {
        members.findByConversationId(m.getConversation().getId()).stream()
            .filter(x -> !x.getUser().getId().equals(m.getSender().getId()))
            .forEach(x -> receipts.save(new MessageReadStatus(m, x.getUser())));
    }

    private String status(Long messageId) {
        List<MessageReadStatus> rows = receipts.findByMessageId(messageId);
        if (rows.isEmpty()) return "sent";
        if (rows.stream().allMatch(r -> r.getReadAt() != null)) return "read";
        return rows.stream().allMatch(r -> r.getDeliveredAt() != null) ? "delivered" : "sent";
    }

    public Delivery upload(Long me, Long conversationId, org.springframework.web.multipart.MultipartFile file) {
        requireMember(me, conversationId);
        String name = java.util.Objects.requireNonNullElse(file.getOriginalFilename(), "file");
        if (file.isEmpty() || name.isBlank() || name.length() > 200)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a non-empty file with a shorter name");
        String type = file.getContentType();
        if (type == null || !type.matches("image/(png|jpeg|gif|webp)")) type = "application/octet-stream";
        Message m = new Message(conversations.getReferenceById(conversationId), user(me), name);
        m.attach(files.save(file), type);
        messages.save(m);
        track(m);
        return delivery(m, false);
    }

    public Download download(Long me, Long messageId) {
        Message m = message(messageId);
        requireMember(me, m.getConversation().getId());
        if (m.getAttachment() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No file");
        return new Download(files.path(m.getAttachment()), m.getContent(), m.getAttachmentType());
    }

    public Delivery edit(Long me, Long messageId, String text) {
        Message m = own(me, messageId);
        if (m.getAttachment() != null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Files cannot be edited");
        if (m.getCreatedAt().plus(java.time.Duration.ofMinutes(15)).isBefore(java.time.Instant.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can only edit a message within 15 minutes");
        m.edit(text.trim());
        return delivery(m, false);
    }

    public List<MessageView> photos(Long me) {
        List<Long> ids = members.findByUserId(me).stream().map(x -> x.getConversation().getId()).toList();
        return messages.findTop60ByConversationIdInAndAttachmentTypeStartingWithAndContentNotOrderByIdDesc(ids, "image/", "sticker.png")
            .stream().map(this::view).toList();
    }

    public Delivery remove(Long me, Long messageId) {
        Message m = own(me, messageId);
        Delivery d = delivery(m, true);
        if (m.getAttachment() != null) files.deleteAfterCommit(List.of(m.getAttachment()));
        receipts.deleteByMessageId(messageId);
        messages.delete(m);
        return d;
    }

    public List<Long> partners(Long me, Long conversationId) {
        requireMember(me, conversationId);
        return members.findByConversationId(conversationId).stream()
            .map(x -> x.getUser().getId()).filter(id -> !id.equals(me)).toList();
    }

    private Message message(Long id) {
        return messages.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found"));
    }
    private Message own(Long me, Long id) {
        Message m = message(id);
        if (!m.getSender().getId().equals(me)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your message");
        return m;
    }
    private Delivery delivery(Message m, boolean deleted) {
        MessageView v = view(m);
        if (deleted) v = new MessageView(v.id(), v.conversationId(), v.senderId(), "", v.createdAt(), false, false, null, true, null);
        return new Delivery(v, members.findByConversationId(v.conversationId()).stream().map(x -> x.getUser().getId()).toList());
    }
    private void requireMember(Long me, Long conversationId) {
        if (!members.existsByConversationIdAndUserId(conversationId, me))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your conversation");
    }
    private User user(Long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
    private MessageView view(Message m) {
        return new MessageView(m.getId(), m.getConversation().getId(), m.getSender().getId(), m.getContent(), m.getCreatedAt(),
            m.isEdited(), m.getAttachment() != null, m.getAttachmentType(), false, status(m.getId()));
    }
}
