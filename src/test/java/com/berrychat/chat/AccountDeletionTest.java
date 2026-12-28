package com.berrychat.chat;

import static org.junit.jupiter.api.Assertions.*;

import com.berrychat.chat.dto.ChatDtos.Send;
import com.berrychat.chat.dto.Dtos.Register;
import com.berrychat.chat.repository.*;
import com.berrychat.chat.service.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:test", "spring.datasource.username=sa",
    "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.jwt.secret=test-secret-that-is-at-least-32-characters"})
class AccountDeletionTest {
    @Autowired AuthService auth;
    @Autowired ChatService chat;
    @Autowired AccountService accounts;
    @Autowired UserRepository users;
    @Autowired ConversationRepository conversations;
    @Autowired ConversationMemberRepository members;
    @Autowired MessageRepository messages;
    @Autowired MessageReadStatusRepository receipts;

    private Long user(String name) {
        return auth.register(new Register(name, name + "@test.com", "password123")).user().id();
    }

    @Test
    void removesOnlyTheDeletedUsersData() {
        Long a = user("aaa"), b = user("bbb"), c = user("ccc");
        Long ab = chat.open(a, b).id(), bc = chat.open(b, c).id();
        chat.send(a, new Send(ab, "from a"));
        chat.send(c, new Send(bc, "keep me"));
        Path gone = upload(a, ab), kept = upload(c, bc);
        assertEquals("read", chat.mark(b, ab, true).status());

        assertThrows(Exception.class, () -> accounts.delete(a, "wrong-password"));
        assertEquals(3, users.count());
        assertTrue(Files.exists(gone));

        accounts.delete(a, "password123");
        assertFalse(users.existsById(a));
        assertFalse(Files.exists(gone));
        assertTrue(Files.exists(kept));
        assertEquals(2, users.count());
        assertEquals(1, conversations.count());
        assertEquals(2, members.count());
        assertEquals(2, messages.count());
        assertEquals(2, receipts.count());

        accounts.delete(c, "password123");
        assertFalse(Files.exists(kept));
        assertEquals(0, messages.count());
        assertEquals(0, receipts.count());
    }

    private Path upload(Long sender, Long conversation) {
        var file = new MockMultipartFile("file", "note.txt", "text/plain", "hello".getBytes());
        Long id = chat.upload(sender, conversation, file).message().id();
        return chat.download(sender, id).path();
    }
}
