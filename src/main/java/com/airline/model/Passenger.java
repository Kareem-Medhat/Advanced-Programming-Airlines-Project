package com.airline.model;

import com.airline.model.enums.LoyaltyTier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Represents a passenger who can hold bookings across flights.
 */
public class Passenger {
    // ── Static Constants & Fields ─────────────────────────────────────────
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static int nextPassengerSeq = 1001;

    // ── Instance Data Fields ──────────────────────────────────────────────
    private final String passengerId;
    private String fullName;
    private String passportNumber;
    private String email;
    private String phone;
    private LoyaltyTier loyaltyTier;
    private final List<Booking> bookings;

    // ── Constructors ──────────────────────────────────────────────────────
    /**
     * Constructs a default Passenger with an auto-generated ID.
     */
    public Passenger() {
        this(Passenger.generateNextId(), "Guest Passenger", "", "guest@example.com", "0000000000", LoyaltyTier.STANDARD);
    }

    /**
     * Constructs a Passenger with an auto-generated ID.
     */
    public Passenger(String fullName, String passportNumber, String email, String phone, LoyaltyTier loyaltyTier) {
        this(Passenger.generateNextId(), fullName, passportNumber, email, phone, loyaltyTier);
    }

    /**
     * Constructs a Passenger with an explicit passenger ID.
     */
    public Passenger(String passengerId,
                     String fullName,
                     String passportNumber,
                     String email,
                     String phone,
                     LoyaltyTier loyaltyTier) {
        if (passengerId == null || passengerId.isBlank()) {
            throw new IllegalArgumentException("Passenger ID cannot be null or blank.");
        }
        this.passengerId = passengerId.trim().toUpperCase(Locale.ROOT);
        this.bookings = new ArrayList<>();
        setFullName(fullName);
        setPassportNumber(passportNumber);
        setEmail(email);
        setPhone(phone);
        setLoyaltyTier(loyaltyTier);
    }

    // ── Static Helper ─────────────────────────────────────────────────────
    public static String generateNextId() {
        return "P-" + (Passenger.nextPassengerSeq++);
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public String getPassengerId() {
        return passengerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Passenger full name cannot be null or blank.");
        }
        this.fullName = fullName.trim();
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = (passportNumber == null) ? "" : passportNumber.trim().toUpperCase(Locale.ROOT);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("A valid email address (user@domain.tld) is required.");
        }
        String trimmed = email.trim();
        if (!Passenger.EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("A valid email address (user@domain.tld) is required.");
        }
        this.email = trimmed.toLowerCase(Locale.ROOT);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = (phone == null) ? "" : phone.trim();
    }

    public LoyaltyTier getLoyaltyTier() {
        return loyaltyTier;
    }

    public void setLoyaltyTier(LoyaltyTier loyaltyTier) {
        if (loyaltyTier == null) {
            throw new IllegalArgumentException("Loyalty tier cannot be null.");
        }
        this.loyaltyTier = loyaltyTier;
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    // ── Derived & Domain Methods ──────────────────────────────────────────
    public double getDiscountRate() {
        return loyaltyTier.getDiscountRate();
    }

    public boolean hasPassport() {
        return passportNumber != null && !passportNumber.isBlank();
    }

    public void addBooking(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }
        if (!this.equals(booking.getPassenger())) {
            throw new IllegalArgumentException(
                    "Booking " + booking.getBookingId() + " belongs to passenger "
                            + booking.getPassenger().getPassengerId() + ", not " + passengerId + ".");
        }
        if (!bookings.contains(booking)) {
            bookings.add(booking);
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%s - %s)", fullName, passengerId, loyaltyTier.getDisplayName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Passenger other)) {
            return false;
        }
        return passengerId.equalsIgnoreCase(other.passengerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passengerId.toUpperCase(Locale.ROOT));
    }
}
