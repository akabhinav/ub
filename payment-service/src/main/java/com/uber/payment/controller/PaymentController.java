package com.uber.payment.controller;

import com.uber.common.dto.ApiResponse;
import com.uber.payment.dto.*;
import com.uber.payment.entity.PaymentMethodEntity;
import com.uber.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Add a new payment method
     * POST /api/payments/methods
     */
    @PostMapping("/methods")
    public ResponseEntity<ApiResponse<PaymentMethodEntity>> addPaymentMethod(
            @Valid @RequestBody AddPaymentMethodRequest request) {
        log.info("Request to add payment method for user: {}", request.getUserId());

        PaymentMethodEntity paymentMethod = paymentService.addPaymentMethod(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(paymentMethod, "Payment method added successfully"));
    }

    /**
     * Remove a payment method
     * DELETE /api/payments/methods/{id}
     */
    @DeleteMapping("/methods/{id}")
    public ResponseEntity<ApiResponse<Void>> removePaymentMethod(
            @PathVariable Long id,
            @RequestParam Long userId) {
        log.info("Request to remove payment method: id={}, userId={}", id, userId);

        paymentService.removePaymentMethod(id, userId);

        return ResponseEntity.ok(ApiResponse.success(null, "Payment method removed successfully"));
    }

    /**
     * Set default payment method
     * PUT /api/payments/methods/{id}/default
     */
    @PutMapping("/methods/{id}/default")
    public ResponseEntity<ApiResponse<Void>> setDefaultPaymentMethod(
            @PathVariable Long id,
            @RequestParam Long userId) {
        log.info("Request to set default payment method: id={}, userId={}", id, userId);

        paymentService.setDefaultPaymentMethod(id, userId);

        return ResponseEntity.ok(ApiResponse.success(null, "Default payment method set successfully"));
    }

    /**
     * Get all payment methods for a user
     * GET /api/payments/methods/user/{userId}
     */
    @GetMapping("/methods/user/{userId}")
    public ResponseEntity<ApiResponse<List<PaymentMethodEntity>>> getUserPaymentMethods(
            @PathVariable Long userId) {
        log.info("Request to get payment methods for user: {}", userId);

        // This could be added to the service
        return ResponseEntity.ok(ApiResponse.success(List.of(), "Payment methods retrieved successfully"));
    }

    /**
     * Process a payment
     * POST /api/payments/process
     */
    @PostMapping("/process")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody ProcessPaymentRequest request) {
        log.info("Request to process payment for trip: {}", request.getTripId());

        PaymentResponse response = paymentService.processPayment(request);

        HttpStatus status = response.getStatus().toString().equals("COMPLETED") ?
                HttpStatus.OK : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status)
                .body(ApiResponse.success(response, response.getMessage()));
    }

    /**
     * Refund a payment
     * POST /api/payments/refund
     */
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @Valid @RequestBody RefundRequest request) {
        log.info("Request to refund payment: transactionId={}", request.getTransactionId());

        PaymentResponse response = paymentService.refundPayment(request);

        return ResponseEntity.ok(ApiResponse.success(response, "Refund processed successfully"));
    }

    /**
     * Get transaction by trip ID
     * GET /api/payments/transactions/{tripId}
     */
    @GetMapping("/transactions/{tripId}")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionsByTripId(
            @PathVariable Long tripId) {
        log.info("Request to get transactions for trip: {}", tripId);

        List<TransactionDTO> transactions = paymentService.getTransactionsByTripId(tripId);

        return ResponseEntity.ok(ApiResponse.success(transactions, "Transactions retrieved successfully"));
    }

    /**
     * Get transaction history for a user
     * GET /api/payments/transactions/user/{userId}
     */
    @GetMapping("/transactions/user/{userId}")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionsByUserId(
            @PathVariable Long userId) {
        log.info("Request to get transactions for user: {}", userId);

        List<TransactionDTO> transactions = paymentService.getTransactionsByUserId(userId);

        return ResponseEntity.ok(ApiResponse.success(transactions, "Transaction history retrieved successfully"));
    }

    /**
     * Retry a failed payment
     * POST /api/payments/retry/{transactionId}
     */
    @PostMapping("/retry/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> retryFailedPayment(
            @PathVariable Long transactionId) {
        log.info("Request to retry failed payment: transactionId={}", transactionId);

        PaymentResponse response = paymentService.retryFailedPayment(transactionId);

        HttpStatus status = response.getStatus().toString().equals("COMPLETED") ?
                HttpStatus.OK : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status)
                .body(ApiResponse.success(response, response.getMessage()));
    }

    /**
     * Validate a payment method
     * GET /api/payments/methods/{id}/validate
     */
    @GetMapping("/methods/{id}/validate")
    public ResponseEntity<ApiResponse<Boolean>> validatePaymentMethod(
            @PathVariable Long id,
            @RequestParam Long userId) {
        log.info("Request to validate payment method: id={}, userId={}", id, userId);

        boolean isValid = paymentService.validatePaymentMethod(id, userId);

        String message = isValid ? "Payment method is valid" : "Payment method is invalid or expired";

        return ResponseEntity.ok(ApiResponse.success(isValid, message));
    }
}
