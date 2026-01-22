package com.example.email.controllers.response;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageListItemResponse {
    Long idt;
    String sender;
    String subject;
    String sent_at;
    Boolean read;
}
