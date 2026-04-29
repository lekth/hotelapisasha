package com.example.propertyview.service;

import com.example.propertyview.domain.Hotel;
import com.example.propertyview.dto.request.CreateHotelRequest;
import com.example.propertyview.dto.response.HotelDetailResponse;
import com.example.propertyview.dto.response.HotelShortResponse;
import com.example.propertyview.exception.NotFoundException;
import com.example.propertyview.repository.HotelRepository;
import com.example.propertyview.service.mapper.HotelMapper;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.SetJoin;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HotelService {

    private static final Set<String> HISTOGRAM_PARAMS = Set.of("brand", "city", "country", "amenities");

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    public HotelService(HotelRepository hotelRepository, HotelMapper hotelMapper) {
        this.hotelRepository = hotelRepository;
        this.hotelMapper = hotelMapper;
    }

    @Transactional(readOnly = true)
    public List<HotelShortResponse> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toShortResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HotelDetailResponse getHotelById(Long id) {
        Hotel hotel = findHotel(id);
        return hotelMapper.toDetailResponse(hotel);
    }

    @Transactional
    public HotelShortResponse createHotel(CreateHotelRequest request) {
        Hotel hotel = hotelMapper.toEntity(request);
        Hotel saved = hotelRepository.save(hotel);
        return hotelMapper.toShortResponse(saved);
    }

    @Transactional
    public void addAmenities(Long hotelId, List<String> amenities) {
        Hotel hotel = findHotel(hotelId);
        Set<String> cleanedAmenities = amenities.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toSet());
        hotel.getAmenities().addAll(cleanedAmenities);
        hotelRepository.save(hotel);
    }

    @Transactional(readOnly = true)
    public List<HotelShortResponse> search(
            String name,
            String brand,
            String city,
            String country,
            List<String> amenities
    ) {
        Specification<Hotel> specification = Specification.where(null);
        if (StringUtils.hasText(name)) {
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase(Locale.ROOT) + "%"));
        }
        if (StringUtils.hasText(brand)) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("brand")), brand.trim().toLowerCase(Locale.ROOT)));
        }
        if (StringUtils.hasText(city)) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("address").get("city")), city.trim().toLowerCase(Locale.ROOT)));
        }
        if (StringUtils.hasText(country)) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("address").get("country")), country.trim().toLowerCase(Locale.ROOT)));
        }
        if (amenities != null && !amenities.isEmpty()) {
            List<String> normalized = amenities.stream()
                    .filter(StringUtils::hasText)
                    .map(value -> value.trim().toLowerCase(Locale.ROOT))
                    .toList();
            specification = specification.and((root, query, cb) -> {
                query.distinct(true);
                SetJoin<Hotel, String> amenitiesJoin = root.joinSet("amenities", JoinType.LEFT);
                return cb.lower(amenitiesJoin).in(normalized);
            });
        }
        return hotelRepository.findAll(specification).stream()
                .map(hotelMapper::toShortResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getHistogram(String param) {
        String normalized = param == null ? "" : param.toLowerCase(Locale.ROOT);
        if (!HISTOGRAM_PARAMS.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported histogram parameter: " + param);
        }

        List<Hotel> hotels = hotelRepository.findAll();
        Map<String, Long> result = new LinkedHashMap<>();
        switch (normalized) {
            case "brand" -> collectSimpleHistogram(hotels.stream().map(Hotel::getBrand).toList(), result);
            case "city" -> collectSimpleHistogram(hotels.stream().map(h -> h.getAddress().getCity()).toList(), result);
            case "country" -> collectSimpleHistogram(hotels.stream().map(h -> h.getAddress().getCountry()).toList(), result);
            case "amenities" -> hotels.stream()
                    .flatMap(hotel -> hotel.getAmenities().stream())
                    .forEach(value -> result.merge(value, 1L, Long::sum));
            default -> throw new IllegalStateException("Unexpected histogram parameter: " + param);
        }
        return result;
    }

    private void collectSimpleHistogram(List<String> values, Map<String, Long> result) {
        values.forEach(value -> result.merge(value, 1L, Long::sum));
    }

    private Hotel findHotel(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hotel with id " + id + " was not found"));
    }
}
