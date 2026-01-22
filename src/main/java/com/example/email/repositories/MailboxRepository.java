package com.example.email.repositories;


import com.example.email.entities.Mailbox;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MailboxRepository extends JpaRepository<Mailbox, String> {
}
