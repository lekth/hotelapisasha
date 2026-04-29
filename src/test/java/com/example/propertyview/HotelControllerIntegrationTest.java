package com.example.propertyview;

import com.example.propertyview.domain.Address;
import com.example.propertyview.domain.ArrivalTime;
import com.example.propertyview.domain.Contacts;
import com.example.propertyview.domain.Hotel;
import com.example.propertyview.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HotelControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @BeforeEach
    void setUp() {
        hotelRepository.deleteAll();
        Hotel hotel = new Hotel();
        hotel.setName("DoubleTree by Hilton Minsk");
        hotel.setDescription("Test description");
        hotel.setBrand("Hilton");

        Address address = new Address();
        address.setHouseNumber(9);
        address.setStreet("Pobediteley Avenue");
        address.setCity("Minsk");
        address.setCountry("Belarus");
        address.setPostCode("220004");
        hotel.setAddress(address);

        Contacts contacts = new Contacts();
        contacts.setPhone("+375 17 309-80-00");
        contacts.setEmail("doubletreeminsk.info@hilton.com");
        hotel.setContacts(contacts);

        ArrivalTime arrivalTime = new ArrivalTime();
        arrivalTime.setCheckIn("14:00");
        arrivalTime.setCheckOut("12:00");
        hotel.setArrivalTime(arrivalTime);
        hotel.setAmenities(Set.of("Free WiFi", "Fitness center"));
        hotelRepository.save(hotel);
    }

    @Test
    void shouldReturnHotels() throws Exception {
        mockMvc.perform(get("/property-view/hotels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("DoubleTree by Hilton Minsk"));
    }

    @Test
    void shouldCreateHotel() throws Exception {
        String body = """
                {
                  "name":"Hotel Test",
                  "description":"Description",
                  "brand":"Test Brand",
                  "address":{
                    "houseNumber":1,
                    "street":"Main Street",
                    "city":"Minsk",
                    "country":"Belarus",
                    "postCode":"220000"
                  },
                  "contacts":{
                    "phone":"+375 11 111-11-11",
                    "email":"info@test.com"
                  }
                }
                """;

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Hotel Test"));
    }
}
