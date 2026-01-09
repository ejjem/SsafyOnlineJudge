package com.mvc.controller;

import com.mvc.dto.AiGenerateRequest;
import com.mvc.dto.AiGenerateResponse;
import com.mvc.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
public class AiController {
    private final AiService aiService;
    @PostMapping("/generate")
    public AiGenerateResponse generate(@Valid @RequestBody AiGenerateRequest req) {
        String text = aiService.generateText(req.getText());

        AiGenerateResponse res = new AiGenerateResponse();
        res.setText(text);
        return res;
    }
}
