package gihhyeon.reservation.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    private Long reviewId;
    private Long reservationId;
    private String userId;
    private Long seatId;
    private Integer rating;
    private String comment;
    private String tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}





