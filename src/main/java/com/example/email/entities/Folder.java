package com.example.email.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "folder",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_folder_mailbox_name", columnNames = {"mailbox_name", "name"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Folder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "idt", nullable = false)
    private Long idt;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mailbox_name", nullable = false)
    private Mailbox mailbox;

    public Folder(Long idt, String name, Mailbox mailbox) {
        this.idt = idt;
        this.name = name;
        this.mailbox = mailbox;
    }
}