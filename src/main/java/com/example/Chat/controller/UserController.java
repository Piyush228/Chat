package com.example.Chat.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.AppInstanceUserDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import software.amazon.awssdk.services.chime.ChimeClient;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceUserResponse;
import software.amazon.awssdk.services.chime.model.DeleteAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.DescribeAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.DescribeAppInstanceUserResponse;
import software.amazon.awssdk.services.chime.model.ListAppInstanceUsersRequest;
import software.amazon.awssdk.services.chime.model.ListAppInstanceUsersResponse;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "${frontend.url}")
public class UserController {

    private final ChimeClient chimeClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserController(ChimeClient chimeClient) {
        this.chimeClient = chimeClient;
    }

    @Value("${aws.chime.appInstanceArn}")
    private String appInstanceArn;

    @Value("${aws.chime.clientRequestToken.prefix:chat}")
    private String clientRequestTokenPrefix;

    // Only CDN base (no S3 base)
    @Value("${app.profilePhoto.cdnBase}")
    private String profilePhotoCdnBase;

    // -----------------------------
    // Create AppInstanceUser (with metadata)
    // -----------------------------
    @PostMapping("/create")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> createUser(
            @RequestParam String userId,
            @RequestParam String name,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String managerName
            // profilePhoto param REMOVED — always derive from userId + CDN base
    ) {
        if (userId == null || userId.isBlank()) {
            return ResponseEntity.badRequest().body("userId is required");
        }
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body("name is required");
        }

        // defaults
        String pos = (position == null || position.isBlank()) ? "Member" : position.trim();
        String mgr = (managerName == null || managerName.isBlank()) ? "None" : managerName.trim();

        // Always derive from CDN base + userId
        String photo = buildDefaultPhotoUrl(userId);

        // metadata JSON
        String metadataJson;
        try {
            JsonNode meta = objectMapper.createObjectNode()
                    .put("position", pos)
                    .put("managerName", mgr)
                    .put("profilePhoto", photo);
            metadataJson = objectMapper.writeValueAsString(meta);
        } catch (JsonProcessingException e) {
            return ResponseEntity.internalServerError().body("Failed to encode metadata JSON");
        }

        String clientToken = clientRequestTokenPrefix + "-" + UUID.randomUUID();
        System.out.println("[UserController] Creating user " + userId + " with metadata: " + metadataJson);

        CreateAppInstanceUserRequest request = CreateAppInstanceUserRequest.builder()
                .appInstanceArn(appInstanceArn)
                .appInstanceUserId(userId)
                .name(name)
                .metadata(metadataJson)              // attach metadata
                .clientRequestToken(clientToken)
                .build();

        CreateAppInstanceUserResponse response = chimeClient.createAppInstanceUser(request);
        return ResponseEntity.ok(response.appInstanceUserArn());
    }

    // -----------------------------
    // Delete AppInstanceUser
    // -----------------------------
    @DeleteMapping("/delete")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> deleteUser(@RequestParam String userArn) {
        if (userArn == null || userArn.isBlank()) {
            return ResponseEntity.badRequest().body("userArn is required");
        }
        System.out.println("[UserController] Deleting user: " + userArn);

        DeleteAppInstanceUserRequest request = DeleteAppInstanceUserRequest.builder()
                .appInstanceUserArn(userArn)
                .build();
        chimeClient.deleteAppInstanceUser(request);
        return ResponseEntity.ok(userArn);
    }

    // -----------------------------
    // List all AppInstanceUsers (maps metadata → fields)
    // Kept POST to match your existing client; switch to GET if you like.
    // -----------------------------
    @PostMapping("/list")
    @SuppressWarnings("deprecation")
    public ResponseEntity<List<AppInstanceUserDto>> listUsers() {
        ListAppInstanceUsersRequest request = ListAppInstanceUsersRequest.builder()
                .appInstanceArn(appInstanceArn)
                .build();

        ListAppInstanceUsersResponse response = chimeClient.listAppInstanceUsers(request);

        List<AppInstanceUserDto> users = response.appInstanceUsers().stream().map(user -> {
            AppInstanceUserDto dto = new AppInstanceUserDto();
            dto.setName(user.name());
            String uArn = user.appInstanceUserArn();
            String userId = (uArn != null && uArn.contains("/user/"))
                    ? uArn.substring(uArn.lastIndexOf("/user/") + 6)
                    : null;
            dto.setUserId(userId);
            dto.setUserArn(uArn);

            String metadata = user.metadata(); // may be null/empty
            dto.setMetadata(metadata);

            // Defaults
            String pos = "Member";
            String mgr = "None";
            String photo = buildDefaultPhotoUrl(userId);

            if (metadata != null && !metadata.isBlank()) {
                try {
                    JsonNode node = objectMapper.readTree(metadata);
                    if (node.hasNonNull("position")) pos = node.get("position").asText(pos);
                    if (node.hasNonNull("managerName")) mgr = node.get("managerName").asText(mgr);
                    if (node.hasNonNull("profilePhoto")) {
                        String metaPhoto = node.get("profilePhoto").asText("");
                        if (metaPhoto != null && !metaPhoto.isBlank()) {
                            photo = normalizePhoto(metaPhoto, userId);
                        }
                    }
                } catch (Exception ignored) { /* keep defaults */ }
            }

            dto.setPosition(pos);
            dto.setManagerName(mgr);
            dto.setProfilePhoto(photo);
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    // -----------------------------
    // Describe AppInstanceUser (maps metadata → fields)
    // -----------------------------
    @GetMapping("/describe")
    @SuppressWarnings("deprecation")
    public ResponseEntity<AppInstanceUserDto> describeUser(@RequestParam String userArn) {
        if (userArn == null || userArn.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        DescribeAppInstanceUserResponse resp = chimeClient.describeAppInstanceUser(
                DescribeAppInstanceUserRequest.builder()
                        .appInstanceUserArn(userArn)
                        .build()
        );

        var u = resp.appInstanceUser();

        AppInstanceUserDto dto = new AppInstanceUserDto();
        dto.setName(u.name());
        dto.setUserArn(u.appInstanceUserArn());
        String id = (u.appInstanceUserArn() != null && u.appInstanceUserArn().contains("/user/"))
                ? u.appInstanceUserArn().substring(u.appInstanceUserArn().lastIndexOf("/user/") + 6)
                : null;
        dto.setUserId(id);

        String metadata = u.metadata();
        dto.setMetadata(metadata);

        String pos = "Member";
        String mgr = "None";
        String photo = buildDefaultPhotoUrl(id);

        if (metadata != null && !metadata.isBlank()) {
            try {
                JsonNode node = objectMapper.readTree(metadata);
                if (node.hasNonNull("position")) pos = node.get("position").asText(pos);
                if (node.hasNonNull("managerName")) mgr = node.get("managerName").asText(mgr);
                if (node.hasNonNull("profilePhoto")) {
                    String metaPhoto = node.get("profilePhoto").asText("");
                    if (metaPhoto != null && !metaPhoto.isBlank()) {
                        photo = normalizePhoto(metaPhoto, id);
                    }
                }
            } catch (Exception ignored) { /* keep defaults */ }
        }

        dto.setPosition(pos);
        dto.setManagerName(mgr);
        dto.setProfilePhoto(photo);

        return ResponseEntity.ok(dto);
    }

    // -----------------------------
    // Helpers
    // -----------------------------
    private String buildDefaultPhotoUrl(String userId) {
        String base = (profilePhotoCdnBase == null || profilePhotoCdnBase.isBlank())
                ? "https://cdn.example.com/profiles"
                : profilePhotoCdnBase.trim();
        base = ensureTrailingSlash(base);
        return base + safeId(userId) + ".jpg";
    }

    private String normalizePhoto(String value, String userId) {
        // If metadata already contains an absolute URL (http/https), keep it.
        String v = value.trim();
        if (v.startsWith("http://") || v.startsWith("https://")) {
            return v;
        }
        // If it's a bare filename or relative key, join with CDN base
        String base = (profilePhotoCdnBase == null || profilePhotoCdnBase.isBlank())
                ? "https://cdn.example.com/profiles"
                : profilePhotoCdnBase.trim();
        base = ensureTrailingSlash(base);
        if (v.isEmpty()) {
            return buildDefaultPhotoUrl(userId);
        }
        // Avoid double slashes
        if (v.startsWith("/")) v = v.substring(1);
        return base + v;
    }

    private String ensureTrailingSlash(String s) {
        return s.endsWith("/") ? s : s + "/";
    }

    private String safeId(String userId) {
        return (userId == null || userId.isBlank()) ? "unknown" : userId;
    }
}
