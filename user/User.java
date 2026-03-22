package com.testingSecurity.beCareful.user;

import com.testingSecurity.beCareful.role.Role;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.CollectionUtils;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@Entity
@Builder
@Table(name = "USERS")
@EntityListeners(AuditingEntityListener.class)
@AllArgsConstructor
@NoArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "FIRST_NAME", nullable = false)
    private String FirstName;

    @Column(name = "LAST_NAME", nullable = false)
    private String LastName;

    @Column(name = "BIRTHDATE", nullable = false)
    private LocalDateTime dataOfBirth;

    @Column(name = "EMAIL", nullable = false)
    private String email;

    @Column(name = "PASSWORD", nullable = false)
    private String password;

    @Column(name = "EMAIL_VERIFIED", nullable = false)
    private boolean emailVerified;

    @Column(name = "PHONE_NUMBER", nullable = false)
    private String phoneNumber;

    @Column(name = "PHONE_VERIFIED", nullable = false)
    private boolean phoneVerified;

    @Column(name = "LOCKED", nullable = false)
    private boolean locked;

    @Column(name = "ENABLED", nullable = false)
    private boolean enabled;

    @Column(name = "is_Credential_Non_Expired", nullable = false)
    private boolean isCredentialsNonExpired;

    @Column(name = "EXPIRED", nullable = false)
    private boolean expired;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", insertable = false)
    private LocalDateTime updatedAt;

//.....................................
//    @ManyToMany(
//            cascade ={ CascadeType.PERSIST, CascadeType.MERGE},
//            fetch = FetchType.EAGER
//    )
//    @JoinTable(
//            name = "USER_ROLES",
//            joinColumns = {
//                    @JoinColumn(name = "USER_ID")
//            },
//            inverseJoinColumns = {@JoinColumn(name = "ROLES_ID")}
//    )
//    private List<Role> roles;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "roles_id")
    )
    private List<Role> roles;



    //    ................................................
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (CollectionUtils.isEmpty(roles)) {
            return List.of();
        }
        return this.roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();
    }
    @PostLoad
    public void debug() {
        System.out.println("DEBUG USER FLAGS:");
        System.out.println("enabled=" + enabled);
        System.out.println("locked=" + locked);
        System.out.println("expired=" + expired);
        System.out.println("credNonExpired=" + isCredentialsNonExpired);
    }


    @Override
    @NonNull
    public String getUsername() {
        return this.email;
    }
    @Override
    public String getPassword(){
        return this.password;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !locked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return isCredentialsNonExpired;
    }

    public boolean setAccountNonExpired(boolean b) {
        return  !expired;
    }
}
