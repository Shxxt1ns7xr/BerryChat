package com.berrychat.chat.service;

import com.berrychat.chat.entity.Attachment;
import com.berrychat.chat.repository.AttachmentRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// Files live in the database, so they survive restarts and redeploys.
@Component
public class FileStore {
    private final AttachmentRepository files;
    public FileStore(AttachmentRepository files) { this.files = files; }

    public String save(MultipartFile file) {
        String id = UUID.randomUUID().toString();
        try { files.save(new Attachment(id, file.getBytes())); return id; }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public byte[] read(String id) {
        return files.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File is no longer available")).getData();
    }
    public void delete(List<String> ids) { files.deleteAllById(ids); }
}
