package com.example.email.controllers.response;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageDetailsResponse {
    Long idt;
    String sender;
    String recipient;
    String subject;
    String body;
    String sent_at;
    Boolean read;
}
