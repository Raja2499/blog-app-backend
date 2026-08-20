package com.blogapp.dto;

import lombok.Data;

@Data
public class JwtAuthenticationResponse {
    private MessageDetails msg;
    private long expires_in;
    private String token_type = "Bearer";
    private String access_token;

    public JwtAuthenticationResponse(String accessToken, long expiresInInSeconds, String detailsMessage) {
        this.access_token = accessToken;
        this.expires_in = expiresInInSeconds;
        this.msg = new MessageDetails("INFO", detailsMessage);
    }

    @Data
    public static class MessageDetails {
        private String type;
        private String details;

        public MessageDetails(String type, String details) {
            this.type = type;
            this.details = details;
        }
    }
}