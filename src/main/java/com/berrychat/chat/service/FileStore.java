package com.berrychat.chat.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileStore {
    private final Path root = Path.of("uploads").toAbsolutePath();

    public Path path(String name) { return root.resolve(name); }

    public String save(MultipartFile file) {
        String name = UUID.randomUUID().toString();
        try {
            Files.createDirectories(root);
            file.transferTo(path(name));
        } catch (IOException e) { throw new UncheckedIOException(e); }
        return name;
    }

    /** Removes files only once the database change has really committed. */
    public void deleteAfterCommit(List<String> names) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { names.forEach(FileStore.this::delete); }
        });
    }

    private void delete(String name) {
        try { Files.deleteIfExists(path(name)); }
        catch (IOException e) { System.err.println("Could not delete upload " + name); }
    }
}
