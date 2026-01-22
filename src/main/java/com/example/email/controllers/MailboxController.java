package com.example.email.controllers;

import com.example.email.entities.Mailbox;
import com.example.email.services.MailboxService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mailboxes")
public class MailboxController {

    private final MailboxService mailboxService;

    public MailboxController(MailboxService mailboxService) {
        this.mailboxService = mailboxService;
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody String req) {
        var mailbox = mailboxService.createMailbox(req);
        return ResponseEntity
                .created(URI.create("/api/v1/mailboxes/" + mailbox.getName()))
                .body(mailbox.getName());
    }

    @GetMapping
    public ResponseEntity<List<String>> list() {
        var out = mailboxService.listMailboxes().stream()
                .map(Mailbox::getName)
                .toList();
        return ResponseEntity.ok(out);
    }
}
