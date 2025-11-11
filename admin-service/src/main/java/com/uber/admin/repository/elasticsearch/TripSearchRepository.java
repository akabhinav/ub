package com.uber.admin.repository.elasticsearch;

import com.uber.admin.entity.TripSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TripSearchRepository extends ElasticsearchRepository<TripSearchDocument, String> {

    List<TripSearchDocument> findByCity(String city);

    List<TripSearchDocument> findByStatus(String status);

    List<TripSearchDocument> findByUserNameContaining(String userName);

    List<TripSearchDocument> findByDriverNameContaining(String driverName);

    List<TripSearchDocument> findByRequestedAtBetween(LocalDateTime start, LocalDateTime end);

    List<TripSearchDocument> findByHasDispute(Boolean hasDispute);
}
