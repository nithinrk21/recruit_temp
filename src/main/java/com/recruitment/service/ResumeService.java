package com.recruitment.service;

import com.recruitment.entity.Profile;
import com.recruitment.entity.User;
import com.recruitment.repository.ProfileRepository;
import com.recruitment.repository.UserRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Service
public class ResumeService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${resume.api.url}")
    private String resumeApiUrl;

    @Value("${resume.api.key}")
    private String apiKey;

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;

    public ResumeService(UserRepository userRepository, ProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public String uploadAndParseResume(String email, MultipartFile file) throws IOException {
        // ✅ 1. Validate file type
        String filename = file.getOriginalFilename();
        System.out.println("📄 Received file: " + file.getOriginalFilename() + ", size: " + file.getSize());
        if (filename == null || !(filename.endsWith(".pdf") || filename.endsWith(".docx"))) {
            return "❌ Only PDF or DOCX files are allowed.";
        }

        // ✅ 2. Save file locally (for record keeping)
        Path filePath = Paths.get(uploadDir, Paths.get(filename).getFileName().toString());
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, file.getBytes());

        // ✅ 3. Send file *bytes* directly to API (do NOT reopen it from disk)
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.set("apikey", apiKey);

        HttpEntity<byte[]> entity = new HttpEntity<>(file.getBytes(), headers);

        ResponseEntity<String> response = restTemplate.exchange(
                resumeApiUrl,
                HttpMethod.POST,
                entity,
                String.class
        );

        // ✅ 4. Parse JSON safely
        JSONObject json = new JSONObject(response.getBody());
        JSONArray skillsArr = json.optJSONArray("skills");
        JSONArray eduArr = json.optJSONArray("education");
        JSONArray expArr = json.optJSONArray("experience");

        String skills = skillsArr != null ? skillsArr.toString() : "";
        String education = eduArr != null ? eduArr.toString() : "";
        String experience = expArr != null ? expArr.toString() : "";

        // ✅ 5. Update applicant profile
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        Profile profile = user.getProfile();
        if (profile == null) profile = new Profile();

        profile.setApplicant(user);
        profile.setResumeFileAddress(filePath.toString());
        profile.setSkills(skills);
        profile.setEducation(education);
        profile.setExperience(experience);
        profile.setName(json.optString("name"));
        profile.setEmail(json.optString("email"));
        profile.setPhone(json.optString("phone"));

        profileRepository.save(profile);

        return "✅ Resume uploaded and parsed successfully!";
    }
}
