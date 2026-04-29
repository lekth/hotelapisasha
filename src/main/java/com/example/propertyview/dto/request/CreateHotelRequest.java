package com.example.propertyview.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateHotelRequest(
        @NotBlank String name,
        @Size(max = 3000) String description,
        @NotBlank String brand,
        @Valid @NotNull AddressRequest address,
        @Valid @NotNull ContactsRequest contacts,
        @Valid ArrivalTimeRequest arrivalTime
) {
}
