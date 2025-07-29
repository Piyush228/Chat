package com.example.Chat;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.chime.ChimeClient;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceRequest;
import software.amazon.awssdk.services.chime.model.CreateAppInstanceResponse;

public class ChimeAppInstanceCreator {

    @SuppressWarnings("deprecation")
    public void createAppInstance() {
        AwsBasicCredentials awsCreds = AwsBasicCredentials.create("ACCESS_KEY", "SECRET_KEY");

        ChimeClient chimeClient = ChimeClient.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build();

        CreateAppInstanceRequest request = CreateAppInstanceRequest.builder()
                .name("VideoCallChatApp")
                .build();

        CreateAppInstanceResponse response = chimeClient.createAppInstance(request);
        System.out.println("✅ \n\n\n\n\n\nAppInstance ARN: " + response.appInstanceArn());
    }
}
