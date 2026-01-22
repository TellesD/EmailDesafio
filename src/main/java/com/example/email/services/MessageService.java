package com.example.email.services;

import com.example.email.controllers.response.MessageDetailsResponse;
import com.example.email.controllers.response.MessageListItemResponse;
import com.example.email.entities.Folder;
import com.example.email.entities.Mailbox;
import com.example.email.entities.Message;
import com.example.email.repositories.MessageRepository;
import com.example.email.utils.ValidationRules;
import com.example.email.utils.exceptions.ApiBadRequestException;
import com.example.email.utils.exceptions.ApiNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MessageService {

    private static final DateTimeFormatter OUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MessageRepository messageRepository;
    private final MailboxService mailboxService;
    private final FolderService folderService;

    public MessageService(MessageRepository messageRepository, MailboxService mailboxService, FolderService folderService) {
        this.messageRepository = messageRepository;
        this.mailboxService = mailboxService;
        this.folderService = folderService;
    }

    @Transactional
    public Message sendMessage(String mailboxPath, String recipientRaw, String subject, String body) {
        Mailbox senderMailbox = mailboxService.getMailboxOrThrow(mailboxPath);

        try {
            ValidationRules.validateEmail(recipientRaw, "Destinatário");
            ValidationRules.validateSubject(subject);
        } catch (IllegalArgumentException e) {
            // o enunciado pede 400 para destinatário inválido / assunto inválido
            throw new ApiBadRequestException(e.getMessage().contains("Assunto") ? "Assunto inválido" : "Destinatário inválido");
        }

        Folder sent = folderService.getFolderOrThrow(senderMailbox.getName(), "SENT");

        Message m = new Message();
        m.setSender(senderMailbox.getName());
        m.setRecipient(ValidationRules.normalizeMailbox(recipientRaw)); // email case-insensitive
        m.setSubject(subject);
        m.setBody(body);
        m.setSentAt(LocalDateTime.now());
        m.setRead(true);
        m.setFolder(sent);

        return messageRepository.save(m);
    }

    @Transactional
    public Message receiveMessage(String mailboxPath, String senderRaw, String subject, String body, String folderName) {
        Mailbox recipientMailbox = mailboxService.getMailboxOrThrow(mailboxPath);

        try {
            ValidationRules.validateEmail(senderRaw, "Remetente");
            ValidationRules.validateSubject(subject);
        } catch (IllegalArgumentException e) {
            throw new ApiBadRequestException(e.getMessage().contains("Assunto") ? "Assunto inválido" : "Remetente inválido");
        }

        String targetFolderName = (folderName == null || folderName.isBlank()) ? "INBOX" : folderName;


        if ("SENT".equalsIgnoreCase(targetFolderName)) {
            throw new ApiBadRequestException("Pasta SENT não recebe e-mails");
        }

        Folder targetFolder;
        try {
            targetFolder = folderService.getFolderOrThrow(recipientMailbox.getName(), targetFolderName);
        } catch (ApiNotFoundException ex) {
            throw new ApiBadRequestException("Pasta não existe");
        }

        Message m = new Message();
        m.setSender(ValidationRules.normalizeMailbox(senderRaw));
        m.setRecipient(recipientMailbox.getName());
        m.setSubject(subject);
        m.setBody(body);
        m.setSentAt(LocalDateTime.now());
        m.setRead(false);
        m.setFolder(targetFolder);

        return messageRepository.save(m);
    }

    @Transactional
    public void updateRead(String mailboxPath, String folderName, Long messageId, Boolean read) {
        mailboxService.getMailboxOrThrow(mailboxPath);
        folderService.getFolderOrThrow(mailboxPath, folderName);

        if (read == null) throw new ApiBadRequestException("Campo read é obrigatório");

        Message m = messageRepository
                .findByIdtAndFolder_Mailbox_NameAndFolder_Name(messageId, ValidationRules.normalizeMailbox(mailboxPath), folderName)
                .orElseThrow(() -> new ApiNotFoundException("Mensagem não existe"));

        m.setRead(read);
        messageRepository.save(m);
    }

    public List<MessageListItemResponse> listMessages(String mailboxPath, String folderName) {
        mailboxService.getMailboxOrThrow(mailboxPath);
        folderService.getFolderOrThrow(mailboxPath, folderName);

        String mailbox = ValidationRules.normalizeMailbox(mailboxPath);

        return messageRepository
                .findByFolder_Mailbox_NameAndFolder_NameOrderBySentAtDesc(mailbox, folderName)
                .stream()
                .map(m -> new MessageListItemResponse(
                        m.getIdt(),
                        m.getSender(),
                        m.getSubject(),
                        m.getSentAt().format(OUT_FMT),
                        m.getRead()
                ))
                .toList();
    }

    public MessageDetailsResponse getMessage(String mailboxPath, String folderName, Long messageId) {
        mailboxService.getMailboxOrThrow(mailboxPath);
        folderService.getFolderOrThrow(mailboxPath, folderName);

        String mailbox = ValidationRules.normalizeMailbox(mailboxPath);

        Message m = messageRepository
                .findByIdtAndFolder_Mailbox_NameAndFolder_Name(messageId, mailbox, folderName)
                .orElseThrow(() -> new ApiNotFoundException("Mensagem não existe"));

        return new MessageDetailsResponse(
                m.getIdt(),
                m.getSender(),
                m.getRecipient(),
                m.getSubject(),
                m.getBody(),
                m.getSentAt().format(OUT_FMT),
                m.getRead()
        );
    }
}
