package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.Seat;
import gihhyeon.reservation.entity.SeatStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface SeatMapper {
    List<SeatStatus> findSeatsWithStatusByClassroomId(@Param("classroomId") Long classroomId, @Param("date") LocalDate date);
    List<SeatStatus> findSeatsWithStatusByClassroomIdAndTime(@Param("classroomId") Long classroomId, 
                                                              @Param("date") LocalDate date,
                                                              @Param("startTime") LocalTime startTime,
                                                              @Param("endTime") LocalTime endTime,
                                                              @Param("userId") String userId);
    Seat findById(Long seatId);
    void updateNickname(@Param("seatId") Long seatId, @Param("nickname") String nickname);
    int updateSeatVersionWithOptimisticLock(@Param("seatId") Long seatId, @Param("version") Integer version);
}

