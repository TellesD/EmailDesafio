package com.example.email.controllers.response;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReceiveMessageRequest {
    String sender;
    String subject;
    String body;
    String folder;
}
