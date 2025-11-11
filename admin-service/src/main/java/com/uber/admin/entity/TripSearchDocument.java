package com.uber.admin.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(indexName = "trips")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripSearchDocument {

    @Id
    private String id;

    @Field(type = FieldType.Long)
    private Long tripId;

    @Field(type = FieldType.Long)
    private Long userId;

    @Field(type = FieldType.Text)
    private String userName;

    @Field(type = FieldType.Long)
    private Long driverId;

    @Field(type = FieldType.Text)
    private String driverName;

    @Field(type = FieldType.Text)
    private String pickupLocation;

    @Field(type = FieldType.Text)
    private String dropoffLocation;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Double)
    private BigDecimal fare;

    @Field(type = FieldType.Double)
    private BigDecimal distance;

    @Field(type = FieldType.Keyword)
    private String city;

    @Field(type = FieldType.Date)
    private LocalDateTime requestedAt;

    @Field(type = FieldType.Date)
    private LocalDateTime completedAt;

    @Field(type = FieldType.Keyword)
    private String paymentMethod;

    @Field(type = FieldType.Boolean)
    private Boolean hasDispute;
}
