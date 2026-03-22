package com.testingSecurity.beCareful.user.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserProfileResponse {

    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
}
