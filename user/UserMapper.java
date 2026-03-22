package com.testingSecurity.beCareful.user;

import com.testingSecurity.beCareful.auth.request.RegistrationRequest;
import com.testingSecurity.beCareful.user.response.AdminUserResponse;
import com.testingSecurity.beCareful.user.request.ProfileUpdateRequest;
import com.testingSecurity.beCareful.user.response.UserProfileResponse;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    public void margeUserInfo(final User user, final ProfileUpdateRequest request) {
       if (StringUtils.isNotBlank(user.getFirstName()) && !user.getFirstName().equals(request.getFirstName())) {
           user.setFirstName(request.getFirstName());
       }
       if (StringUtils.isNotBlank(user.getLastName()) && !user.getLastName().equals(request.getLastName())) {
           user.setLastName(request.getLastName());
       }
        if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().equals(user.getPhoneNumber())) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

    }

    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber()
        );
    }

    public User toUser(RegistrationRequest request) {
        return User.builder()
                .FirstName(request.getFirstName())
                .LastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .locked(false)
                .createdAt(LocalDateTime.now())
                .dataOfBirth(LocalDateTime.now())
                .isCredentialsNonExpired(true)
                .emailVerified(false)
                .phoneVerified(false)
                .phoneNumber(request.getPhoneNumber())
                .build();
    }

    public AdminUserResponse toAdminUserResponse(User user) {
        List<String> roles = user.getRoles() == null
                ? List.of()
                : user.getRoles().stream().map(role -> role.getName()).toList();

        return AdminUserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .enabled(user.isEnabled())
                .roles(roles)
                .build();
    }

}
