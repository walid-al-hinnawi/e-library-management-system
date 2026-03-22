package com.testingSecurity.beCareful.user;

import com.testingSecurity.beCareful.user.request.AdminCreateRequest;
import com.testingSecurity.beCareful.user.request.ChangePasswordRequest;
import com.testingSecurity.beCareful.user.request.ProfileUpdateRequest;
import com.testingSecurity.beCareful.user.response.AdminUserResponse;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {

    void updateProfileInformation(ProfileUpdateRequest request, String userId);

    void changePassword(ChangePasswordRequest request, String userId);

    void deactivateAccount(String userId);

    void reactivateAccount(String userId);

    void deleteAccount(String userId);

    void createAdminOrLibrarian(AdminCreateRequest request);

    List<AdminUserResponse> findUsersByRole(String roleName);


}
