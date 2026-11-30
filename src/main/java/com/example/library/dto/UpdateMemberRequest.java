package com.example.library.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateMemberRequest(
        @NotBlank(message = "Name must not be blank")
        String fullName,
        @Email(message = "Email must be valid")
        String email,
        String phone
) {
}
