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
        // 종료 시간이 지난 예약을 자동으로 완료 상태로 변경
        updateExpiredReservations();
        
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
        // 종료 시간이 지난 예약을 자동으로 완료 상태로 변경
        updateExpiredReservations();
        return reservationMapper.findByUserId(userId);
    }

    @Transactional
    public void cancelReservation(Long reservationId, String userId) {
        // 종료 시간이 지난 예약을 자동으로 완료 상태로 변경
        updateExpiredReservations();
        
        Optional<Reservation> reservationOpt = reservationMapper.findById(reservationId);
        
        if (reservationOpt.isEmpty()) {
            throw new IllegalArgumentException("예약을 찾을 수 없습니다.");
        }

        Reservation reservation = reservationOpt.get();
        if (!reservation.getUserId().equals(userId)) {
            throw new IllegalStateException("본인의 예약만 취소할 수 있습니다.");
        }

        // 종료 시간이 지난 예약은 취소할 수 없음
        if (isReservationExpired(reservation)) {
            throw new IllegalStateException("종료 시간이 지난 예약은 취소할 수 없습니다.");
        }

        // 이미 완료된 예약은 취소할 수 없음
        if ("COMPLETED".equals(reservation.getStatus()) || "CANCELLED".equals(reservation.getStatus())) {
            throw new IllegalStateException("이미 완료되거나 취소된 예약입니다.");
        }

        reservationMapper.updateReservationStatus(reservationId, "CANCELLED");
    }

    public Optional<Reservation> getReservationById(Long reservationId) {
        return reservationMapper.findById(reservationId);
    }

    /**
     * 종료 시간이 지난 예약을 자동으로 완료 상태로 변경
     */
    @Transactional
    public void updateExpiredReservations() {
        reservationMapper.updateExpiredReservations();
    }

    /**
     * 예약의 종료 시간이 지났는지 확인
     */
    private boolean isReservationExpired(Reservation reservation) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        // 예약 날짜가 오늘보다 이전이면 만료됨
        if (reservation.getReservationDate().isBefore(today)) {
            return true;
        }
        
        // 예약 날짜가 오늘이고 종료 시간이 현재 시간보다 이전이면 만료됨
        if (reservation.getReservationDate().equals(today) && 
            reservation.getEndTime().isBefore(now)) {
            return true;
        }
        
        return false;
    }
}
