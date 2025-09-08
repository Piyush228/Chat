package com.example.Chat.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Chat.dto.AppInstanceUserDto;

import software.amazon.awssdk.services.chime.ChimeClient;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceUserResponse;
import software.amazon.awssdk.services.chime.model.DeleteAppInstanceUserRequest;
import software.amazon.awssdk.services.chime.model.ListAppInstanceUsersRequest;
import software.amazon.awssdk.services.chime.model.ListAppInstanceUsersResponse;



@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    private final ChimeClient chimeClient;

    public UserController(ChimeClient chimeClient) {
        this.chimeClient = chimeClient;
    }

    @Value("${aws.chime.appInstanceArn}")
    private String appInstanceArn;

    @Value("${aws.chime.clientRequestToken.prefix}")
    private String clientRequestTokenPrefix;

    // ✅ Create AppInstanceUser
    @PostMapping("/create")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> createUser(@RequestParam String userId, @RequestParam String name) {
        String userArn = appInstanceArn + "/user/" + userId;

        System.err.println("\n\n\nCreating user with ARN: " + userArn + "\n\n\n");

        String clientToken = clientRequestTokenPrefix + "-" + UUID.randomUUID();

        CreateAppInstanceUserRequest request = CreateAppInstanceUserRequest.builder()
                .appInstanceArn(appInstanceArn)
                .appInstanceUserId(userId)
                .name(name)
                .clientRequestToken(clientToken)
                .build();

        CreateAppInstanceUserResponse response = chimeClient.createAppInstanceUser(request);
        return ResponseEntity.ok(response.appInstanceUserArn());
    }

    // ✅ Delete AppInstanceUser
    @DeleteMapping("/delete")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> deleteUser(@RequestParam String userArn) {
        DeleteAppInstanceUserRequest request = DeleteAppInstanceUserRequest.builder()
                .appInstanceUserArn(userArn)
                .build();

        chimeClient.deleteAppInstanceUser(request);
        return ResponseEntity.ok(userArn);
    }

    // ✅ List all AppInstanceUsers
    @PostMapping("/list")
    @SuppressWarnings("deprecation")
    public ResponseEntity<List<AppInstanceUserDto>> listUsers() {
        ListAppInstanceUsersRequest request = ListAppInstanceUsersRequest.builder()
                .appInstanceArn(appInstanceArn)
                .build();

        ListAppInstanceUsersResponse response = chimeClient.listAppInstanceUsers(request);

        System.err.println("\n\n\nList of users: " + response.appInstanceUsers() + "\n\n\n");

        List<AppInstanceUserDto> users = response.appInstanceUsers().stream().map(user -> {
            AppInstanceUserDto dto = new AppInstanceUserDto();
            dto.setName(user.name());
            // Extract userId from userArn (format: arn:aws:chime:...:app-instance/appInstanceId/user/userId)
            String userArn = user.appInstanceUserArn();
            String userId = userArn != null && userArn.contains("/user/") ? userArn.substring(userArn.lastIndexOf("/user/") + 6) : null;
            dto.setUserId(userId);
            dto.setUserArn(user.appInstanceUserArn());
            // dto.setCreatedTimestamp(user.createdTimestamp() != null ? user.createdTimestamp().toString() : null);
            return dto;
        }).collect(Collectors.toList());

        System.err.println("\n\n\nMapped users: " + users + "\n\n\n");

        return ResponseEntity.ok(users);
    }

    // ✅ Describe AppInstanceUser
    // @GetMapping("/describe")
    // @SuppressWarnings("deprecation")
    // public ResponseEntity<AppInstanceUser> describeUser(@RequestParam String userArn) {
    //     DescribeAppInstanceUserRequest request = DescribeAppInstanceUserRequest.builder()
    //             .appInstanceUserArn(userArn)
    //             .build();

    //     DescribeAppInstanceUserResponse response = chimeClient.describeAppInstanceUser(request);
    //     System.err.println("\n\n\nARN Response: " + response + "\n\n\n");
    //     return ResponseEntity.ok(response.appInstanceUser());
    // }
}
