package com.example.email.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mailbox")
@Getter
@Setter
@NoArgsConstructor
public class Mailbox {
    @Id
    @Column(name = "name", length = 100, nullable = false)
    private String name;
}
