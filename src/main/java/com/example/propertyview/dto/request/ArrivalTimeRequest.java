package com.example.propertyview.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ArrivalTimeRequest(
        @NotBlank String checkIn,
        String checkOut
) {
}
