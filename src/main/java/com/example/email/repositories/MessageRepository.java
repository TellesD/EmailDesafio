package com.example.email.repositories;

import com.example.email.entities.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByFolder_Mailbox_NameAndFolder_NameOrderBySentAtDesc(String mailboxName, String folderName);

    Optional<Message> findByIdtAndFolder_Mailbox_NameAndFolder_Name(Long idt, String mailboxName, String folderName);
}
