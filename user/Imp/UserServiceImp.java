package com.testingSecurity.beCareful.user.Imp;

import com.testingSecurity.beCareful.exception.BusinessException;
import com.testingSecurity.beCareful.exception.ErrorCode;
import com.testingSecurity.beCareful.role.Role;
import com.testingSecurity.beCareful.role.RoleRepository;
import com.testingSecurity.beCareful.user.User;
import com.testingSecurity.beCareful.user.UserMapper;
import com.testingSecurity.beCareful.user.UserRepository;
import com.testingSecurity.beCareful.user.UserService;
import com.testingSecurity.beCareful.user.request.AdminCreateRequest;
import com.testingSecurity.beCareful.user.request.ChangePasswordRequest;
import com.testingSecurity.beCareful.user.request.ProfileUpdateRequest;
import com.testingSecurity.beCareful.user.response.AdminUserResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class UserServiceImp implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;


    @Override
    public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {

        return this.userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + userEmail));


    }


    @Override
    @Transactional
    public void updateProfileInformation(ProfileUpdateRequest request, String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().equals(user.getPhoneNumber())
                && userRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), userId)) {
            throw new BusinessException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);
        }

        userMapper.margeUserInfo(user, request);
        userRepository.save(user);
    }


    @Override
    public void changePassword(ChangePasswordRequest request, String userId) {

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.CHANGE_PASSWORD_MISMATCH);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CURRENT_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void deactivateAccount(String userId) {

        final User user= this.userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId));

        if (!user.isEnabled()) {
         throw new BusinessException(ErrorCode.USER_ALREADY_DEACTIVATED);
        }
        user.setEnabled(false);
        this.userRepository.save(user);
    }

    @Override
    public void reactivateAccount(String userId) {
final User user = this.userRepository.findById(userId)
        .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId));

       if(user.isEnabled()) {
           throw new BusinessException(ErrorCode.USER_ALREADY_ACTIVATED);
       }
       user.setEnabled(true);
       this.userRepository.save(user);
    }

    @Override
    public void deleteAccount(String userId) {
        final User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId));
        this.userRepository.delete(user);
    }



    @Override
    public void createAdminOrLibrarian(AdminCreateRequest request) {

        List<Role> roles = request.getRoles().stream()
                .map(roleName ->
                        roleRepository.findByName(roleName)
                                .orElseThrow(() ->
                                        new EntityNotFoundException("Role not found: " + roleName)
                                )
                )
                .collect(Collectors.toList());

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedPhone = request.getPhoneNumber().trim();
        User existingUser = userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
        if (existingUser != null) {
            if (existingUser.getRoles() == null) {
                existingUser.setRoles(new ArrayList<>());
            }
            boolean requestingLibrarian = roles.stream().anyMatch(role -> "ROLE_LIBRARIAN".equals(role.getName()));
            if (requestingLibrarian) {
                existingUser.getRoles().removeIf(role -> "ROLE_USER".equals(role.getName()));
            }

            for (Role role : roles) {
                boolean alreadyHasRole = existingUser.getRoles().stream()
                        .anyMatch(existingRole -> existingRole.getName().equals(role.getName()));
                if (!alreadyHasRole) {
                    existingUser.getRoles().add(role);
                }
            }

            // Keep same account usable after role upgrade.
            existingUser.setEnabled(true);
            existingUser.setLocked(false);
            existingUser.setExpired(false);
            existingUser.setCredentialsNonExpired(true);
            existingUser.setEmailVerified(true);
            existingUser.setPhoneVerified(true);
            userRepository.save(existingUser);
            return;
        }

        if (userRepository.existsByPhoneNumber(normalizedPhone)) {
            throw new BusinessException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);
        }

        User user = User.builder()
                .FirstName(request.getFirstName().trim())
                .LastName(request.getLastName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .createdAt(LocalDateTime.now())
                .phoneNumber(normalizedPhone)
                .dataOfBirth(LocalDateTime.now())
                .roles(roles)
                .enabled(true)
                .locked(false)
                .expired(false)
                .isCredentialsNonExpired(true)
                .emailVerified(true)
                .phoneVerified(true)
                .build();

        userRepository.save(user);
    }

    @Override
    public List<AdminUserResponse> findUsersByRole(String roleName) {
        String normalizedRole = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName.toUpperCase();
        return userRepository.findDistinctByRoles_Name(normalizedRole)
                .stream()
                .map(userMapper::toAdminUserResponse)
                .toList();
    }

}


//    @Override
//    public void addRoleToUser(String userId, String roleName) {
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new EntityNotFoundException("User not found"));
//
//        Role role = roleRepository.findByName(roleName)
//                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
//
//        // prevent duplicates
//        boolean alreadyHasRole = user.getRoles().stream()
//                .anyMatch(r -> r.getName().equals(roleName));
//
//        if (alreadyHasRole) {
//            return; // idempotent
//        }
//
//        user.getRoles().add(role);
//
//        // ONLY save the owning side
//        userRepository.save(user);
//    }


//        System.out.println("DEBUG USER FLAGS:");
//        System.out.println("enabled=" + user.isEnabled());
//        System.out.println("locked=" + !user.isAccountNonLocked());
//        System.out.println("expired=" + !user.isAccountNonExpired());
//        System.out.println("credNonExpired=" + user.isCredentialsNonExpired());
