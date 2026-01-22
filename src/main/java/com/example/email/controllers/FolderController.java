package com.example.email.controllers;

import com.example.email.controllers.response.FolderResponse;
import com.example.email.services.FolderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mailboxes/{mailbox}/folders")
public class FolderController {

    private final FolderService folderService;

    public FolderController(FolderService folderService) {
        this.folderService = folderService;
    }

    @PostMapping
    public ResponseEntity<FolderResponse> create(
            @PathVariable String mailbox,
            @RequestBody String folderName
    ) {
        var folder = folderService.createFolder(mailbox, folderName);
        return ResponseEntity
                .created(URI.create("/api/v1/mailboxes/" + mailbox + "/folders/" + folder.getName()))
                .body(new FolderResponse(folder.getIdt(), folder.getName()));
    }

    @GetMapping
    public ResponseEntity<List<FolderResponse>> list(@PathVariable String mailbox) {
        var out = folderService.listFolders(mailbox).stream()
                .map(f -> new FolderResponse(f.getIdt(), f.getName()))
                .toList();
        return ResponseEntity.ok(out);
    }
}
