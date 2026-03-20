package com.chatwithdocument.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "documents", indexes = {
        @Index(name = "idx_document_user", columnList = "user_id")
})
@Getter
@Setter
public class Document extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String storagePath;

    @Column(nullable = false)
    private String status; 
    // UPLOADED, PROCESSING, READY, FAILED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "document", fetch = FetchType.LAZY)
    private List<ChatSession> chatSessions;
}