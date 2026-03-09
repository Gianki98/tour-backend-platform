package com.odissey.booking_service.repository;

import com.odissey.booking_service.dto.response.BookingResponseForPaymentService;
import com.odissey.booking_service.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    //boolean existsByCustomerIdAndTourId(int customerId, int tourId);
    long countByCustomerIdAndTourIdAndCanceledFalse(int customerId, int tourId);
    Optional<Booking> findByCode(String code);

    long countByTourIdAndCanceledFalse(int tourId);

    @Query("SELECT new com.odissey.booking_service.dto.response.BookingResponseForPaymentService(" +
            "b.customerId, b.tourId) " +
            "FROM Booking b " +
            "WHERE b.code = :bookingCode " +
            "AND b.canceled = false")
    BookingResponseForPaymentService getBookingByCode(String bookingCode);

    @Query("SELECT b.code FROM Booking b WHERE b.tourId IN(:tourIds) AND b.canceled = false")
    List<String> getBookingCodes(List<Integer> tourIds);

    @Modifying @Transactional
    @Query("UPDATE Booking b SET " +
            "b.canceled = true, " +
            "b.updatedAt = :now, " +
            "b.updatedBy = :userService " +
            "WHERE b.code IN(:bookingCodes)")
    void cancelBookingsByTourIds(List<String> bookingCodes, LocalDateTime now, int userService);
}
