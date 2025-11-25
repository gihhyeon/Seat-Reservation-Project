package gihhyeon.reservation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SeatStatusDto {
    private Long seatId;
    private Integer rowNum;
    private Integer colNum;
    private String seatNumber;
    private String nickname;
    private Boolean isActive;
    private Boolean isReserved; // 현재 예약되어 있는지 여부
    private String reservedBy; // 예약한 사용자 이름 (선택적)
}

