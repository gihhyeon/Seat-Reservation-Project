package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface ReservationMapper {
    void insertReservation(Reservation reservation);
    List<Reservation> findByUserId(String userId);
    Optional<Reservation> findBySeatIdAndDate(@Param("seatId") Long seatId, @Param("date") LocalDate date);
    void deleteReservation(Long reservationId);
    void updateReservationStatus(@Param("reservationId") Long reservationId, @Param("status") String status);
    Optional<Reservation> findById(Long reservationId);
    List<Reservation> findActiveReservationsBySeatIdAndDate(@Param("seatId") Long seatId, @Param("date") LocalDate date);
    void updateExpiredReservations();
    List<Reservation> findActiveReservationsByUserIdAndDate(@Param("userId") String userId, @Param("date") LocalDate date);
}

