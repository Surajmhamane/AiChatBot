package com.chatwithdocument.backend.repository;

import com.chatwithdocument.backend.entity.Document;
import com.chatwithdocument.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Page<Document> findByUser(User user, Pageable pageable);
}