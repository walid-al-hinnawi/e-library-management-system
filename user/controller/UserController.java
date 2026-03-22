package com.testingSecurity.beCareful.user.controller;

import com.testingSecurity.beCareful.user.User;
import com.testingSecurity.beCareful.user.UserMapper;
import com.testingSecurity.beCareful.user.UserService;
import com.testingSecurity.beCareful.user.request.AdminCreateRequest;
import com.testingSecurity.beCareful.user.request.ChangePasswordRequest;
import com.testingSecurity.beCareful.user.request.ProfileUpdateRequest;
import com.testingSecurity.beCareful.user.response.AdminUserResponse;
import com.testingSecurity.beCareful.user.response.UserProfileResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.List;


@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "User API")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    private String getUserId(Authentication authentication) {
        return ((User) Objects.requireNonNull(authentication.getPrincipal())).getId();
    }

    // ✅ GET MY PROFILE
    @GetMapping("/me")
    public UserProfileResponse me(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return userMapper.toProfileResponse(user);
    }

    // ✅ UPDATE PROFILE
    @PatchMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            Authentication authentication
    ) {
        userService.updateProfileInformation(request, getUserId(authentication));
    }

    // ✅ CHANGE PASSWORD
    @PostMapping("/change_password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        userService.changePassword(request, getUserId(authentication));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/by-role/{role}")
    public List<AdminUserResponse> getUsersByRole(@PathVariable String role) {
        return userService.findUsersByRole(role);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{userId}/deactivate")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deactivateAccount(@PathVariable String userId) {
        this.userService.deactivateAccount(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{userId}/reactivate")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void reactivateAccount(@PathVariable String userId) {
        this.userService.reactivateAccount(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteAccount(@PathVariable String userId) {
        this.userService.deleteAccount(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create_roles")
    public void createUser(@RequestBody @Valid AdminCreateRequest request) {
        userService.createAdminOrLibrarian(request);
    }

//    @PostMapping("/{userId}/promote/admin")
//    @PreAuthorize("hasRole('ADMIN')")
//    public void promoteToAdmin(@PathVariable String userId) {
//        userService.addRoleToUser(userId, "ROLE_ADMIN");
//    }
//
//    @PostMapping("/{userId}/promote/librarian")
//    @PreAuthorize("hasRole('ADMIN')")
//    public void promoteToLibrarian(@PathVariable String userId) {
//        userService.addRoleToUser(userId, "ROLE_LIBRARIAN");
//    }

}
