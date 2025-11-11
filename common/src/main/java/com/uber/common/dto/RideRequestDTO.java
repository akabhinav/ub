package com.uber.common.dto;

import com.uber.common.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestDTO {
    @NotNull
    private String riderId;

    @NotNull
    private LocationDTO pickupLocation;

    @NotNull
    private LocationDTO dropoffLocation;

    @NotNull
    private VehicleType vehicleType;

    private String paymentMethodId;
    private String promoCode;
    private String notes;
}
