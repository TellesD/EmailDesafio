package com.example.email.services;

import com.example.email.entities.Folder;
import com.example.email.entities.Mailbox;
import com.example.email.repositories.FolderRepository;
import com.example.email.utils.ValidationRules;
import com.example.email.utils.exceptions.ApiBadRequestException;
import com.example.email.utils.exceptions.ApiConflictException;
import com.example.email.utils.exceptions.ApiNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FolderService {

    private final FolderRepository folderRepository;
    private final MailboxService mailboxService;

    public FolderService(FolderRepository folderRepository, MailboxService mailboxService) {
        this.folderRepository = folderRepository;
        this.mailboxService = mailboxService;
    }

    @Transactional
    public Folder createFolder(String mailboxPath, String folderName) {
        Mailbox mailbox = mailboxService.getMailboxOrThrow(mailboxPath);

        try {
            ValidationRules.validateFolderName(folderName);
        } catch (IllegalArgumentException e) {
            throw new ApiBadRequestException("Pasta inválida");
        }

        // case sensitive: não normalize folderName
        if (folderRepository.existsByMailbox_NameAndName(mailbox.getName(), folderName)) {
            throw new ApiConflictException("Pasta já existe");
        }

        Folder folder = new Folder(null, folderName, mailbox);
        return folderRepository.save(folder);
    }

    public List<Folder> listFolders(String mailboxPath) {
        Mailbox mailbox = mailboxService.getMailboxOrThrow(mailboxPath);
        return folderRepository.findByMailbox_NameOrderByIdtAsc(mailbox.getName());
    }

    public Folder getFolderOrThrow(String mailboxPath, String folderName) {
        Mailbox mailbox = mailboxService.getMailboxOrThrow(mailboxPath);
        return folderRepository.findByMailbox_NameAndName(mailbox.getName(), folderName)
                .orElseThrow(() -> new ApiNotFoundException("Pasta não existe"));
    }
}
