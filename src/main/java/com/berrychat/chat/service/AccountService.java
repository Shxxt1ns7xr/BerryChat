package com.berrychat.chat.service;

import com.berrychat.chat.entity.User;
import com.berrychat.chat.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final UserRepository users;
    private final ConversationRepository conversations;
    private final ConversationMemberRepository members;
    private final MessageRepository messages;
    private final PasswordEncoder passwords;
    @org.springframework.beans.factory.annotation.Autowired private FileStore files;
    @org.springframework.beans.factory.annotation.Autowired private ChatService chat;
    @org.springframework.beans.factory.annotation.Autowired private MessageReadStatusRepository receipts;

    public AccountService(UserRepository users, ConversationRepository conversations,
            ConversationMemberRepository members, MessageRepository messages, PasswordEncoder passwords) {
        this.users = users; this.conversations = conversations; this.members = members;
        this.messages = messages; this.passwords = passwords;
    }

    /** Deletes everything or nothing. Returns the ids of chat partners to notify. */
    @Transactional
    public List<Long> delete(Long me, String password) {
        User user = users.findById(me).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!passwords.matches(password, user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wrong password");
        var mine = members.findByUserId(me).stream().map(m -> m.getConversation()).toList();
        List<Long> partners = mine.stream().flatMap(c -> members.findByConversationId(c.getId()).stream())
            .map(m -> m.getUser().getId()).filter(id -> !id.equals(me)).distinct().toList();
        // One-to-one chats go completely.
        for (var c : mine) {
            if (c.getName() != null) continue;
            files.delete(messages.findByConversationId(c.getId()).stream()
                .map(m -> m.getAttachment()).filter(java.util.Objects::nonNull).toList());
            receipts.deleteByMessageConversationId(c.getId());
            messages.deleteByConversationId(c.getId());
            members.deleteByConversationId(c.getId());
            conversations.delete(c);
        }
        // In groups (including ones already left) only this user's data goes.
        messages.findHiddenBy(me).forEach(m -> m.getHiddenFor().remove(me));
        messages.findReactedBy(me).forEach(m -> m.getReactions().remove(me));
        var sent = messages.findBySenderId(me);
        files.delete(sent.stream().map(m -> m.getAttachment()).filter(java.util.Objects::nonNull).toList());
        sent.forEach(m -> receipts.deleteByMessageId(m.getId()));
        messages.deleteAll(sent);
        receipts.deleteByUserId(me);
        for (var c : mine) {
            if (c.getName() == null) continue;
            members.findByConversationId(c.getId()).stream().filter(m -> m.getUser().getId().equals(me))
                .forEach(members::delete);
            chat.tidyGroup(c, me);
        }
        users.delete(user);
        return partners;
    }
}
