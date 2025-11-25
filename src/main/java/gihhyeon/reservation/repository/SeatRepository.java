package gihhyeon.reservation.repository;

import gihhyeon.reservation.dto.response.SeatStatusDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SeatRepository {

    /**
     * 강의실의 모든 좌석 조회 (예약 상태 포함)
     * 현재 시간 기준으로 활성 예약이 있는 좌석을 표시
     */
    List<SeatStatusDto> findSeatsWithReservationStatus(
            @Param("classroomId") Long classroomId,
            @Param("currentTime") LocalDateTime currentTime
    );
}

