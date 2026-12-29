package com.berrychat.chat.entity;

import jakarta.persistence.*;

@Entity @Table(name = "attachments")
public class Attachment {
    @Id @Column(length = 36) private String id;
    @Column(nullable = false, length = 6000000) private byte[] data;
    protected Attachment() {}
    public Attachment(String id, byte[] data) { this.id = id; this.data = data; }
    public byte[] getData() { return data; }
}
