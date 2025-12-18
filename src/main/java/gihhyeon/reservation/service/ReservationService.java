package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.Reservation;
import gihhyeon.reservation.entity.Seat;
import gihhyeon.reservation.repository.ReservationMapper;
import gihhyeon.reservation.repository.SeatMapper;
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
    private final SeatMapper seatMapper;

    @Transactional
    public Reservation createReservation(String userId, Long seatId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // 종료 시간이 지난 예약을 자동으로 완료 상태로 변경
        updateExpiredReservations();
        
        // 1. 현재 좌석 정보 조회 (여기서 version을 가져옴)
        Seat seat = seatMapper.findById(seatId);
        
        if (seat == null) {
            throw new IllegalArgumentException("좌석을 찾을 수 없습니다.");
        }
        
        // 동시성 테스트를 위한 일시적 지연 (테스트용)
//        try {
//            Thread.sleep(3000); // 3000ms = 3초 멈춤
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
        
        // 2. 해당 좌석의 해당 날짜에 시간이 겹치는 예약이 있는지 확인
        List<Reservation> existingReservations = reservationMapper.findActiveReservationsBySeatIdAndDate(seatId, date);
        
        // 시간이 겹치는 예약이 있는지 확인
        for (Reservation existingReservation : existingReservations) {
            if (isTimeOverlapping(
                    startTime, endTime,
                    existingReservation.getStartTime(), existingReservation.getEndTime()
            )) {
                // 시간이 겹치고, 다른 사람이 예약한 경우
                if (!existingReservation.getUserId().equals(userId)) {
                    throw new IllegalStateException("다른 사용자가 이미 이 좌석을 예약했습니다.");
                }
                // 같은 사용자라도 시간이 겹치면 예약 불가 (같은 좌석을 같은 시간에 중복 예약 불가)
                throw new IllegalStateException(
                    String.format("해당 시간대(%s ~ %s)에 이미 이 좌석을 예약하셨습니다. (예약된 시간: %s ~ %s)",
                        startTime, endTime,
                        existingReservation.getStartTime(), existingReservation.getEndTime())
                );
            }
        }
        
        // 3. 사용자가 같은 날짜에 겹치는 시간대에 다른 예약이 있는지 확인
        List<Reservation> userActiveReservations = reservationMapper.findActiveReservationsByUserIdAndDate(userId, date);
        
        for (Reservation existingReservation : userActiveReservations) {
            if (isTimeOverlapping(
                    startTime, endTime,
                    existingReservation.getStartTime(), existingReservation.getEndTime()
            )) {
                throw new IllegalStateException(
                    String.format("해당 시간대(%s ~ %s)에 이미 다른 좌석을 예약하셨습니다. (예약된 시간: %s ~ %s)",
                        startTime, endTime,
                        existingReservation.getStartTime(), existingReservation.getEndTime())
                );
            }
        }
        
        // 4. 낙관적 락을 이용한 업데이트 시도
        // 파라미터: 대상 seatId, 그리고 '조회했던 version'
        int updatedRows = seatMapper.updateSeatVersionWithOptimisticLock(
                seat.getSeatId(),
                seat.getVersion()
        );
        
        // 5. 결과 확인
        if (updatedRows == 0) {
            // DB의 버전이 내가 가진 버전과 다름 -> 누군가 중간에 수정함
            throw new RuntimeException("다른 사용자가 방금 이 좌석을 예약했습니다. 다시 시도해주세요.");
        }
        
        // 6. 예약 테이블에 Insert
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

    /**
     * 두 시간대가 겹치는지 확인
     * 겹치면 true, 겹치지 않으면 false
     */
    private boolean isTimeOverlapping(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        // 두 시간대가 겹치는 조건: start1 < end2 && start2 < end1
        // 즉, 첫 번째 시간대의 시작이 두 번째 시간대의 종료보다 이전이고,
        // 두 번째 시간대의 시작이 첫 번째 시간대의 종료보다 이전이면 겹침
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
