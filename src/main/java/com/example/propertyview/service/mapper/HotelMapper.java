package com.example.propertyview.service.mapper;

import com.example.propertyview.domain.Address;
import com.example.propertyview.domain.ArrivalTime;
import com.example.propertyview.domain.Contacts;
import com.example.propertyview.domain.Hotel;
import com.example.propertyview.dto.request.CreateHotelRequest;
import com.example.propertyview.dto.response.AddressResponse;
import com.example.propertyview.dto.response.ArrivalTimeResponse;
import com.example.propertyview.dto.response.ContactsResponse;
import com.example.propertyview.dto.response.HotelDetailResponse;
import com.example.propertyview.dto.response.HotelShortResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashSet;

@Component
public class HotelMapper {

    public Hotel toEntity(CreateHotelRequest request) {
        Hotel hotel = new Hotel();
        hotel.setName(request.name());
        hotel.setDescription(request.description());
        hotel.setBrand(request.brand());

        Address address = new Address();
        address.setHouseNumber(request.address().houseNumber());
        address.setStreet(request.address().street());
        address.setCity(request.address().city());
        address.setCountry(request.address().country());
        address.setPostCode(request.address().postCode());
        hotel.setAddress(address);

        Contacts contacts = new Contacts();
        contacts.setPhone(request.contacts().phone());
        contacts.setEmail(request.contacts().email());
        hotel.setContacts(contacts);

        String checkIn = "14:00";
        String checkOut = "12:00";
        if (request.arrivalTime() != null) {
            checkIn = request.arrivalTime().checkIn();
            if (StringUtils.hasText(request.arrivalTime().checkOut())) {
                checkOut = request.arrivalTime().checkOut();
            }
        }

        ArrivalTime arrival = new ArrivalTime();
        arrival.setCheckIn(checkIn);
        arrival.setCheckOut(checkOut);
        hotel.setArrivalTime(arrival);

        hotel.setAmenities(new HashSet<>());
        return hotel;
    }

    public HotelShortResponse toShortResponse(Hotel hotel) {
        String compactAddress = String.format("%s %s, %s, %s, %s",
                hotel.getAddress().getHouseNumber(),
                hotel.getAddress().getStreet(),
                hotel.getAddress().getCity(),
                hotel.getAddress().getPostCode(),
                hotel.getAddress().getCountry()
        );
        return new HotelShortResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                compactAddress,
                hotel.getContacts().getPhone()
        );
    }

    public HotelDetailResponse toDetailResponse(Hotel hotel) {
        AddressResponse address = new AddressResponse(
                hotel.getAddress().getHouseNumber(),
                hotel.getAddress().getStreet(),
                hotel.getAddress().getCity(),
                hotel.getAddress().getCountry(),
                hotel.getAddress().getPostCode()
        );
        ContactsResponse contacts = new ContactsResponse(
                hotel.getContacts().getPhone(),
                hotel.getContacts().getEmail()
        );
        ArrivalTimeResponse arrivalTime = new ArrivalTimeResponse(
                hotel.getArrivalTime().getCheckIn(),
                hotel.getArrivalTime().getCheckOut()
        );
        return new HotelDetailResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getBrand(),
                address,
                contacts,
                arrivalTime,
                hotel.getAmenities()
        );
    }
}
