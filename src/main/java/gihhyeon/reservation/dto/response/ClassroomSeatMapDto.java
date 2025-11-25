package gihhyeon.reservation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ClassroomSeatMapDto {
    private Long classroomId;
    private String classroomName;
    private Integer totalRows;
    private Integer totalCols;
    private List<SeatStatusDto> seats;
}

