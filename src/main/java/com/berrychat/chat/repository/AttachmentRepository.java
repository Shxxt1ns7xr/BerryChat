package com.berrychat.chat.repository;

import com.berrychat.chat.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, String> {}
