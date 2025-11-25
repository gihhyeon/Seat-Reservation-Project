package gihhyeon.reservation.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassroomCreateRequest {

    @NotBlank(message = "강의실 이름은 필수입니다.")
    @Size(max = 50, message = "강의실 이름은 50자 이하여야 합니다.")
    private String name;

    @Min(value = 1, message = "행 개수는 1 이상이어야 합니다.")
    private Integer totalRows;

    @Min(value = 1, message = "열 개수는 1 이상이어야 합니다.")
    private Integer totalCols;
}

