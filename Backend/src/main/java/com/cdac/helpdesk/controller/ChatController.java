package com.cdac.helpdesk.controller;

import com.cdac.helpdesk.dto.Dtos;
import com.cdac.helpdesk.service.ChatService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chat;

    @PostMapping("/messages")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Map<String, String> send(@Valid @RequestBody Dtos.ChatRequest r, Authentication a) {
        return Map.of("text", chat.answer(a.getName(), r.message()));
    }
}
