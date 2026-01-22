package com.example.email.controllers.response;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendMessageRequest {
    String recipient;
    String subject;
    String body;
}
