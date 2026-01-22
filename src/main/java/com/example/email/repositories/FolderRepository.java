package com.example.email.repositories;

import com.example.email.entities.Folder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FolderRepository extends JpaRepository<Folder, Long> {
    boolean existsByMailbox_NameAndName(String mailboxName, String name);
    Optional<Folder> findByMailbox_NameAndName(String mailboxName, String name);
    List<Folder> findByMailbox_NameOrderByIdtAsc(String mailboxName);
}
