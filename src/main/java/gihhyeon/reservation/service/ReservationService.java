package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.Reservation;
import gihhyeon.reservation.repository.ReservationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationMapper reservationMapper;

    @Transactional
    public Reservation createReservation(String userId, Long seatId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // 동시성 제어: 해당 좌석의 해당 날짜에 이미 예약이 있는지 확인
        List<Reservation> existingReservations = reservationMapper.findActiveReservationsBySeatIdAndDate(seatId, date);
        
        if (!existingReservations.isEmpty()) {
            throw new IllegalStateException("이미 예약된 좌석입니다.");
        }

        Reservation reservation = Reservation.builder()
                .userId(userId)
                .seatId(seatId)
                .reservationDate(date)
                .startTime(startTime)
                .endTime(endTime)
                .status("ACTIVE")
                .build();

        reservationMapper.insertReservation(reservation);
        return reservation;
    }

    public List<Reservation> getReservationsByUserId(String userId) {
        return reservationMapper.findByUserId(userId);
    }

    @Transactional
    public void cancelReservation(Long reservationId, String userId) {
        Optional<Reservation> reservationOpt = reservationMapper.findById(reservationId);
        
        if (reservationOpt.isEmpty()) {
            throw new IllegalArgumentException("예약을 찾을 수 없습니다.");
        }

        Reservation reservation = reservationOpt.get();
        if (!reservation.getUserId().equals(userId)) {
            throw new IllegalStateException("본인의 예약만 취소할 수 있습니다.");
        }

        reservationMapper.updateReservationStatus(reservationId, "CANCELLED");
    }

    public Optional<Reservation> getReservationById(Long reservationId) {
        return reservationMapper.findById(reservationId);
    }
}
