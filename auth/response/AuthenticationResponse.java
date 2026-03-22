package com.testingSecurity.beCareful.auth.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthenticationResponse {

    @JsonProperty("access_Token")
    private String accessToken;
    @JsonProperty("refresh_Token")
    private String refreshToken;
    @JsonProperty("token_token")
    private String tokenType;
    @JsonProperty("roles")
    private List<String> roles;
}
