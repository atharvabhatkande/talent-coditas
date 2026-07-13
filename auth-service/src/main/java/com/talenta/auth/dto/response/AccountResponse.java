package com.talenta.auth.dto.response;

import com.talenta.auth.entity.Account;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private boolean active;

    public static AccountResponse of(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .email(account.getEmail())
                .firstName(account.getFirstName())
                .lastName(account.getLastName())
                .role(account.getRole().name())
                .active(account.isActive())
                .build();
    }
}
