package com.berrychat.chat;

import static org.junit.jupiter.api.Assertions.*;

import com.berrychat.chat.dto.ChatDtos.Send;
import com.berrychat.chat.dto.Dtos.Register;
import com.berrychat.chat.repository.*;
import com.berrychat.chat.service.*;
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
    @Autowired AttachmentRepository attachments;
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
        chat.send(a, new Send(ab, "from a", null));
        chat.send(c, new Send(bc, "keep me", null));
        upload(a, ab);
        upload(c, bc);
        assertEquals("read", chat.mark(b, ab, true).statuses().get(ab));
        assertThrows(Exception.class, () -> accounts.delete(a, "wrong-password"));
        assertEquals(3, users.count());
        assertEquals(2, attachments.count());

        accounts.delete(a, "password123");
        assertFalse(users.existsById(a));
        assertEquals(1, attachments.count());
        assertEquals(2, users.count());
        assertEquals(1, conversations.count());
        assertEquals(2, members.count());
        assertEquals(2, messages.count());
        assertEquals(2, receipts.count());

        accounts.delete(c, "password123");
        assertEquals(0, attachments.count());
        assertEquals(0, messages.count());
        assertEquals(0, receipts.count());

        // Deleting a group owner removes only the owner's data.
        Long x = user("xxx"), y = user("yyy"), z = user("zzz");
        chat.createGroup(x, new com.berrychat.chat.dto.ChatDtos.NewGroup("Cafe", java.util.List.of(y, z)));
        Long group = chat.list(x).get(0).id();
        chat.send(x, new Send(group, "from x", null));
        Long kept = chat.send(y, new Send(group, "from y", null)).message().id();
        chat.react(x, kept, "👍");

        chat.hide(y, kept);
        assertTrue(chat.history(y, group, Long.MAX_VALUE).stream().noneMatch(v -> v.id().equals(kept)));
        assertTrue(chat.history(z, group, Long.MAX_VALUE).stream().anyMatch(v -> v.id().equals(kept)));

        accounts.delete(x, "password123");
        assertEquals(1, messages.count());
        assertEquals(2, members.count());
        assertTrue(chat.history(z, group, Long.MAX_VALUE).get(0).reactions().isEmpty());
        assertNotEquals(x, chat.list(y).get(0).ownerId());
    }

    private void upload(Long sender, Long conversation) {
        var file = new MockMultipartFile("file", "note.txt", "text/plain", "hello".getBytes());
        Long id = chat.upload(sender, conversation, file).message().id();
        assertNotNull(chat.download(sender, id).data());
    }
}
