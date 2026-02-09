package com.rental.model;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class Payment {
    private String paymentId;
    private String bookingId;
    private double amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private LocalDateTime paymentDate;

    // Pattern for payment IDs like P-001, P-002, etc.
    private static final String ID_PATTERN_REGEX = "^P-\\d{3,}$";
    private static final Pattern ID_PATTERN = Pattern.compile(ID_PATTERN_REGEX);

    public enum PaymentMethod {
        CASH, CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER
    }

    public enum PaymentStatus {
        PENDING, COMPLETED, FAILED, REFUNDED
    }

    public Payment(String paymentId, String bookingId, double amount, PaymentMethod method) {
        if (!isValidId(paymentId)) {
            throw new IllegalArgumentException("Invalid Payment ID: " + paymentId + "\nIt must follow this pattern ('P-xxx').");
        }
        if (bookingId == null || bookingId.isEmpty()) {
            throw new IllegalArgumentException("Booking ID cannot be null or empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive.");
        }
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }

        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
        this.paymentDate = LocalDateTime.now();
    }

    // Constructor for loading from CSV
    public Payment(String paymentId, String bookingId, double amount, PaymentMethod method, PaymentStatus status, LocalDateTime paymentDate, boolean isLoading) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    public static boolean isValidId(String id) {
        return id != null && ID_PATTERN.matcher(id).matches();
    }

    public void processPayment() {
        if (this.status == PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Payment has already been processed.");
        }
        if (this.status == PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Cannot process a refunded payment.");
        }
        this.status = PaymentStatus.COMPLETED;
        this.paymentDate = LocalDateTime.now();
    }

    public void refundPayment() {
        if (this.status != PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Can only refund completed payments.");
        }
        this.status = PaymentStatus.REFUNDED;
    }

    public void failPayment() {
        if (this.status == PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot fail a completed payment.");
        }
        this.status = PaymentStatus.FAILED;
    }

    public String toCSV() {
        return paymentId + "," + bookingId + "," + amount + "," + method.name() + "," + status.name() + "," + paymentDate;
    }

    // Getters
    public String getPaymentId() {
        return paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public boolean isPaid() {
        return status == PaymentStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return String.format("Payment %s: $%.2f via %s (%s)", paymentId, amount, method, status);
    }
}
