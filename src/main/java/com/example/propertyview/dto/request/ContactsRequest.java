package com.example.propertyview.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactsRequest(
        @NotBlank String phone,
        @Email @NotBlank String email
) {
}
