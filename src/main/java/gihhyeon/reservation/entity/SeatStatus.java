package gihhyeon.reservation.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatStatus {
    private Long seatId;
    private Long classroomId;
    private Integer seatRow;
    private Integer seatCol;
    private String nickname;
    private String status; // "Available" or "Reserved"
    private Long reservationId; // 예약이 있는 경우
    private String userId;
}

