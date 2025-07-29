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

import com.example.Chat.dto.AppInstanceSummaryDto;

import software.amazon.awssdk.services.chime.ChimeClient;
import software.amazon.awssdk.services.chime.model.AppInstance;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceRequest;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceResponse;
import software.amazon.awssdk.services.chime.model.DeleteAppInstanceRequest;
import software.amazon.awssdk.services.chime.model.DescribeAppInstanceRequest;
import software.amazon.awssdk.services.chime.model.DescribeAppInstanceResponse;
import software.amazon.awssdk.services.chime.model.ListAppInstancesRequest;
import software.amazon.awssdk.services.chime.model.ListAppInstancesResponse;

@RestController
@RequestMapping("/instance")
@CrossOrigin
public class InstanceController {

    private final ChimeClient chimeClient;

    public InstanceController(ChimeClient chimeClient) {
        this.chimeClient = chimeClient;
    }

    @Value("${aws.chime.clientRequestToken.prefix}")
    private String clientRequestTokenPrefix;

    @PostMapping("/create")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> createAppInstance(@RequestParam String name) {
        String clientRequestToken = clientRequestTokenPrefix + "-" + UUID.randomUUID();

        CreateAppInstanceRequest request = CreateAppInstanceRequest.builder()
                .name(name)
                .clientRequestToken(clientRequestToken)
                .build();

        CreateAppInstanceResponse response = chimeClient.createAppInstance(request);

        return ResponseEntity.ok(response.appInstanceArn());
    }

    @PostMapping("/list")
    @SuppressWarnings("deprecation")
    public ResponseEntity<List<AppInstanceSummaryDto>> listAppInstances() {
        ListAppInstancesRequest request = ListAppInstancesRequest.builder().build();
        ListAppInstancesResponse response = chimeClient.listAppInstances(request);

        List<AppInstanceSummaryDto> result = response.appInstances().stream().map(app -> {
            AppInstanceSummaryDto dto = new AppInstanceSummaryDto();
            dto.setName(app.name());
            dto.setAppInstanceArn(app.appInstanceArn());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }


    // ✅ Delete AppInstance
    @DeleteMapping("/delete")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> deleteAppInstance(@RequestParam String appInstanceArn) {
        DeleteAppInstanceRequest request = DeleteAppInstanceRequest.builder()
                .appInstanceArn(appInstanceArn)
                .build();

        chimeClient.deleteAppInstance(request);
        return ResponseEntity.ok(appInstanceArn);
    }

    // ✅ Describe AppInstance
    @GetMapping("/describe")
    @SuppressWarnings("deprecation")
    public ResponseEntity<AppInstanceSummaryDto> describeAppInstance(@RequestParam String appInstanceArn) {
        DescribeAppInstanceRequest request = DescribeAppInstanceRequest.builder()
                .appInstanceArn(appInstanceArn)
                .build();

        DescribeAppInstanceResponse response = chimeClient.describeAppInstance(request);
        AppInstance instance = response.appInstance();

        AppInstanceSummaryDto dto = new AppInstanceSummaryDto();
        dto.setName(instance.name());
        dto.setAppInstanceArn(instance.appInstanceArn());

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/get-arn")
    @SuppressWarnings("deprecation")
    public ResponseEntity<String> getAppInstanceArnByName(@RequestParam String name) {
        ListAppInstancesRequest request = ListAppInstancesRequest.builder().build();
        ListAppInstancesResponse response = chimeClient.listAppInstances(request);

        String arn = response.appInstances().stream()
                .filter(app -> name.equalsIgnoreCase(app.name()))
                .map(app -> app.appInstanceArn())
                .findFirst()
                .orElse(null);

        return ResponseEntity.ok(arn);
        // if (arn != null) {
        //     return ResponseEntity.ok(arn);
        // } else {
        //     //return ResponseEntity.ok(null); // or use ResponseEntity.notFound().build() if preferred
        //     return ResponseEntity.notFound().build();
        // }
    }


}
