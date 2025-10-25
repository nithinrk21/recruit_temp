package com.recruitment.controller;

import com.recruitment.service.ResumeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/uploadResume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadResume(
            @RequestParam(value = "file", required = false) MultipartFile file,
            Authentication auth,
            HttpServletRequest request) throws Exception {

        // 🧠 Debugging output
        System.out.println("--------------------------------------------------");
        System.out.println("📦 Incoming request to /uploadResume");
        System.out.println("Content-Type: " + request.getContentType());
        request.getParameterMap().forEach((k, v) ->
                System.out.println("🧩 Param received: " + k)
        );
        System.out.println("--------------------------------------------------");

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ No file detected. Check your form-data key name (should be 'file').");
        }

        System.out.println("📄 Received file: " + file.getOriginalFilename());
        System.out.println("🔍 Auth name: " + auth.getName());

        String email = auth.getName();
        String result = resumeService.uploadAndParseResume(email, file);
        return ResponseEntity.ok(result);
    }
}
