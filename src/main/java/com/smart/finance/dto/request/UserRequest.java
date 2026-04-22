package com.smart.finance.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Used by Admin to update a user's profile, role, or status.
 * Fields are optional — only non-null fields get updated (partial update pattern).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {

    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @Email(message = "Email must be valid")
    private String email;

    private String fullName;

    private String role; // "VIEWER", "ANALYST", "ADMIN"

    private Boolean active;
}
