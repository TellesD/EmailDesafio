package com.example.email.controllers;

import com.example.email.controllers.response.MessageDetailsResponse;
import com.example.email.controllers.response.MessageListItemResponse;
import com.example.email.controllers.response.ReceiveMessageRequest;
import com.example.email.controllers.response.SendMessageRequest;
import com.example.email.services.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mailboxes/{mailbox}")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }


    @PostMapping("/send-message")
    public ResponseEntity<MessageDetailsResponse> send(
            @PathVariable String mailbox,
            @RequestBody SendMessageRequest req
    ) {
        var msg = messageService.sendMessage(mailbox, req.getRecipient(), req.getSubject(), req.getBody());

        var body = messageService.getMessage(mailbox, "SENT", msg.getIdt());
        return ResponseEntity
                .created(URI.create("/api/v1/mailboxes/" + mailbox + "/folders/SENT/messages/" + msg.getIdt()))
                .body(body);
    }


    @PostMapping("/receive-message")
    public ResponseEntity<MessageDetailsResponse> receive(
            @PathVariable String mailbox,
            @RequestBody ReceiveMessageRequest req
    ) {
        var msg = messageService.receiveMessage(mailbox, req.getSender(), req.getSubject(), req.getBody(), req.getFolder());

        String folder = (req.getFolder() == null || req.getFolder().isBlank()) ? "INBOX" : req.getFolder();
        var body = messageService.getMessage(mailbox, folder, msg.getIdt());

        return ResponseEntity
                .created(URI.create("/api/v1/mailboxes/" + mailbox + "/folders/" + folder + "/messages/" + msg.getIdt()))
                .body(body);
    }


    @PutMapping("/folders/{folder}/messages/{messageId}/read")
    public ResponseEntity<Void> updateRead(
            @PathVariable String mailbox,
            @PathVariable String folder,
            @PathVariable Long messageId,
            @RequestBody Boolean read
    ) {
        messageService.updateRead(mailbox, folder, messageId, read);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/folders/{folder}/messages")
    public ResponseEntity<List<MessageListItemResponse>> listMessages(
            @PathVariable String mailbox,
            @PathVariable String folder
    ) {
        return ResponseEntity.ok(messageService.listMessages(mailbox, folder));
    }


    @GetMapping("/folders/{folder}/messages/{messageId}")
    public ResponseEntity<MessageDetailsResponse> getMessage(
            @PathVariable String mailbox,
            @PathVariable String folder,
            @PathVariable Long messageId
    ) {
        return ResponseEntity.ok(messageService.getMessage(mailbox, folder, messageId));
    }
}
