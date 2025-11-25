package gihhyeon.reservation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class UserResponse {

    private Long userId;
    private String loginId;
    private String name;
    private String studentNum;
    private String title;
    private LocalDateTime createdAt;
}

