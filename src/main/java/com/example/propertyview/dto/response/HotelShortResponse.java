package com.example.propertyview.dto.response;

public record HotelShortResponse(
        Long id,
        String name,
        String description,
        String address,
        String phone
) {
}
