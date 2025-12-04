package gihhyeon.reservation.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ranking {
    private String userId;
    private String name;
    private Long reservationCount;
    private Integer rank;
}





