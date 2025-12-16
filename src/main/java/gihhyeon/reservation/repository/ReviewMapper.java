package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ReviewMapper {
    void insertReview(Review review);
    Optional<Review> findByReservationId(Long reservationId);
    Optional<Review> findById(Long reviewId);
    List<Review> findBySeatId(Long seatId);
    List<Review> findByUserId(String userId);
    void deleteReview(Long reviewId);
    List<String> findRecentTagsBySeatId(@Param("seatId") Long seatId, @Param("limit") int limit);
}

