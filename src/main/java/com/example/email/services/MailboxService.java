package com.example.email.services;

import com.example.email.entities.Folder;
import com.example.email.entities.Mailbox;
import com.example.email.repositories.FolderRepository;
import com.example.email.repositories.MailboxRepository;
import com.example.email.utils.ValidationRules;
import com.example.email.utils.exceptions.ApiBadRequestException;
import com.example.email.utils.exceptions.ApiConflictException;
import com.example.email.utils.exceptions.ApiNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MailboxService {

    private final MailboxRepository mailboxRepository;
    private final FolderRepository folderRepository;

    public MailboxService(MailboxRepository mailboxRepository, FolderRepository folderRepository) {
        this.mailboxRepository = mailboxRepository;
        this.folderRepository = folderRepository;
    }

    @Transactional
    public Mailbox createMailbox(String rawName) {
        try {
            ValidationRules.validateMailboxEmail(rawName);
        } catch (IllegalArgumentException e) {
            throw new ApiBadRequestException("Nome da caixa é inválido");
        }

        String name = ValidationRules.normalizeMailbox(rawName);

        if (mailboxRepository.existsById(name)) {
            throw new ApiConflictException("Caixa já existe");
        }

        Mailbox mailbox = new Mailbox();
        mailbox.setName(name);
        mailboxRepository.save(mailbox);

        // pastas automáticas
        folderRepository.save(new Folder(null, "INBOX", mailbox));
        folderRepository.save(new Folder(null, "JUNK", mailbox));
        folderRepository.save(new Folder(null, "SENT", mailbox));

        return mailbox;
    }

    public List<Mailbox> listMailboxes() {
        return mailboxRepository.findAll();
    }

    public Mailbox getMailboxOrThrow(String mailboxRawFromPath) {
        // path pode vir com maiúsculas; normaliza
        String normalized = ValidationRules.normalizeMailbox(mailboxRawFromPath);
        return mailboxRepository.findById(normalized)
                .orElseThrow(() -> new ApiNotFoundException("Mailbox não existe"));
    }
}
