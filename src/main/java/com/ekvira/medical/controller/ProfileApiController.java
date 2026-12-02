package com.ekvira.medical.controller;

import com.ekvira.medical.model.Licence;
import com.ekvira.medical.repository.LicenceRepository;
import com.ekvira.medical.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/profile")
public class ProfileApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private LicenceRepository licenceRepository;

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).build();

        String oldPass = body.get("oldPassword");
        String newPass = body.get("newPassword");

        if (oldPass == null || newPass == null || newPass.trim().length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 4 characters long."));
        }

        boolean success = userService.changePassword(auth.getName(), oldPass, newPass);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Password changed successfully!"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("message", "Current password does not match."));
        }
    }

    @PostMapping("/upload-dp")
    public ResponseEntity<?> uploadDp(@RequestParam("photo") MultipartFile photo, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).build();
        if (photo == null || photo.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Please select a photo to upload."));
        }

        try {
            String filename = "dp_" + auth.getName() + "_" + System.currentTimeMillis() + "_" + photo.getOriginalFilename();
            Path target = Paths.get("uploads").resolve(filename);
            Files.copy(photo.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String photoUrl = "/uploads/" + filename;

            userService.updateProfilePhoto(auth.getName(), photoUrl);
            return ResponseEntity.ok(Map.of("success", true, "message", "Profile photo updated!", "photoUrl", photoUrl));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Could not upload file: " + e.getMessage()));
        }
    }

    @GetMapping("/licence")
    public ResponseEntity<?> getLicence() {
        Optional<Licence> lic = licenceRepository.findFirstByOrderByUpdatedAtDesc();
        return lic.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.ok(new Licence("MH-JZ2-184523 / 184524", "01/01/2024", "31/12/2028", null)));
    }

    @PostMapping("/upload-licence")
    public ResponseEntity<?> uploadLicence(
            @RequestParam("licenceNumber") String licenceNumber,
            @RequestParam(value = "issueDate", required = false) String issueDate,
            @RequestParam(value = "expiryDate", required = false) String expiryDate,
            @RequestParam(value = "file", required = false) MultipartFile file) {

        String filePath = null;
        if (file != null && !file.isEmpty()) {
            try {
                String filename = "licence_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path target = Paths.get("uploads").resolve(filename);
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
                filePath = "/uploads/" + filename;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        Licence lic = licenceRepository.findFirstByOrderByUpdatedAtDesc().orElse(new Licence());
        lic.setLicenceNumber(licenceNumber);
        if (issueDate != null) lic.setIssueDate(issueDate);
        if (expiryDate != null) lic.setExpiryDate(expiryDate);
        if (filePath != null) lic.setFilePath(filePath);
        lic.setUpdatedAt(LocalDateTime.now());

        licenceRepository.save(lic);

        return ResponseEntity.ok(Map.of("success", true, "message", "Licence information and PDF updated successfully!", "licence", lic));
    }
}
