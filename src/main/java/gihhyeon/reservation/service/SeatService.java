package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.Seat;
import gihhyeon.reservation.entity.SeatStatus;
import gihhyeon.reservation.repository.SeatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatMapper seatMapper;

    public List<SeatStatus> getSeatsWithStatus(Long classroomId, LocalDate date) {
        return seatMapper.findSeatsWithStatusByClassroomId(classroomId, date);
    }

    public List<SeatStatus> getSeatsWithStatusByTime(Long classroomId, LocalDate date, LocalTime startTime, LocalTime endTime, String userId) {
        return seatMapper.findSeatsWithStatusByClassroomIdAndTime(classroomId, date, startTime, endTime, userId);
    }

    public Seat getSeatById(Long seatId) {
        return seatMapper.findById(seatId);
    }

    public void updateSeatNickname(Long seatId, String nickname) {
        seatMapper.updateNickname(seatId, nickname);
    }
}


