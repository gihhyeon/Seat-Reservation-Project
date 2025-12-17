package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.Review;
import gihhyeon.reservation.repository.ReviewMapper;
import gihhyeon.reservation.repository.ReservationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final ReservationMapper reservationMapper;

    @Transactional
    public void createReview(Long reservationId, String userId, Integer rating, String comment, String tags) {
        // 예약이 종료되었는지 확인 (간단히 예약이 존재하는지만 확인)
        var reservationOpt = reservationMapper.findById(reservationId);
        if (reservationOpt.isEmpty()) {
            throw new IllegalArgumentException("예약을 찾을 수 없습니다.");
        }

        // 이미 리뷰가 작성되었는지 확인
        Optional<Review> existingReview = reviewMapper.findByReservationId(reservationId);
        if (existingReview.isPresent()) {
            throw new IllegalStateException("이미 리뷰가 작성되었습니다.");
        }

        var reservation = reservationOpt.get();
        Review review = Review.builder()
                .reservationId(reservationId)
                .userId(userId)
                .seatId(reservation.getSeatId())
                .rating(rating != null ? rating : 5)
                .comment(comment)
                .tags(tags)
                .build();

        reviewMapper.insertReview(review);
    }

    public Optional<Review> getReviewByReservationId(Long reservationId) {
        return reviewMapper.findByReservationId(reservationId);
    }

    public List<Review> getReviewsBySeatId(Long seatId) {
        return reviewMapper.findBySeatId(seatId);
    }

    public List<Review> getReviewsByUserId(String userId) {
        return reviewMapper.findByUserId(userId);
    }

    public Optional<Review> getReviewById(Long reviewId) {
        return reviewMapper.findById(reviewId);
    }

    @Transactional
    public void deleteReview(Long reviewId, String userId) {
        Optional<Review> reviewOpt = reviewMapper.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("리뷰를 찾을 수 없습니다.");
        }

        Review review = reviewOpt.get();
        if (!review.getUserId().equals(userId)) {
            throw new IllegalStateException("본인의 리뷰만 삭제할 수 있습니다.");
        }

        reviewMapper.deleteReview(reviewId);
    }

    public List<String> getRecentTagsBySeatId(Long seatId, int limit) {
        return reviewMapper.findRecentTagsBySeatId(seatId, limit);
    }
}

