package com.uber.admin.service;

import com.uber.admin.entity.TripSearchDocument;
import com.uber.admin.repository.elasticsearch.TripSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ElasticsearchService {

    private final TripSearchRepository tripSearchRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    public void indexTrip(TripSearchDocument trip) {
        tripSearchRepository.save(trip);
        log.info("Indexed trip: {}", trip.getTripId());
    }

    public List<TripSearchDocument> searchTrips(String keyword) {
        Criteria criteria = new Criteria("userName").contains(keyword)
                .or("driverName").contains(keyword)
                .or("pickupLocation").contains(keyword)
                .or("dropoffLocation").contains(keyword);

        CriteriaQuery query = new CriteriaQuery(criteria);
        SearchHits<TripSearchDocument> searchHits = elasticsearchOperations.search(query, TripSearchDocument.class);

        return searchHits.stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    public List<TripSearchDocument> searchTripsByCity(String city) {
        return tripSearchRepository.findByCity(city);
    }

    public List<TripSearchDocument> searchTripsByStatus(String status) {
        return tripSearchRepository.findByStatus(status);
    }

    public List<TripSearchDocument> searchTripsByDateRange(LocalDateTime start, LocalDateTime end) {
        return tripSearchRepository.findByRequestedAtBetween(start, end);
    }

    public List<TripSearchDocument> searchDisputedTrips() {
        return tripSearchRepository.findByHasDispute(true);
    }

    public List<TripSearchDocument> searchTripsByUser(String userName) {
        return tripSearchRepository.findByUserNameContaining(userName);
    }

    public List<TripSearchDocument> searchTripsByDriver(String driverName) {
        return tripSearchRepository.findByDriverNameContaining(driverName);
    }
}
