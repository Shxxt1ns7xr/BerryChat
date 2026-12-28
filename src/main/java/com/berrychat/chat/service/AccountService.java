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
        List<Long> chats = members.findByUserId(me).stream().map(m -> m.getConversation().getId()).toList();
        List<Long> partners = chats.stream().flatMap(c -> members.findByConversationId(c).stream())
            .map(m -> m.getUser().getId()).filter(id -> !id.equals(me)).distinct().toList();
        files.deleteAfterCommit(chats.stream().flatMap(c -> messages.findByConversationId(c).stream())
            .map(m -> m.getAttachment()).filter(java.util.Objects::nonNull).toList());
        for (Long c : chats) {
            receipts.deleteByMessageConversationId(c);
            messages.deleteByConversationId(c);
            members.deleteByConversationId(c);
            conversations.deleteById(c);
        }
        users.delete(user);
        return partners;
    }
}
