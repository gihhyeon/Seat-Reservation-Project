package gihhyeon.reservation.controller;

import gihhyeon.reservation.entity.Reservation;
import gihhyeon.reservation.entity.Review;
import gihhyeon.reservation.entity.Seat;
import gihhyeon.reservation.service.ReviewService;
import gihhyeon.reservation.service.ReservationService;
import gihhyeon.reservation.service.SeatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ReservationService reservationService;
    private final SeatService seatService;

    @GetMapping("/review/{reservationId}")
    public String reviewForm(@PathVariable Long reservationId, 
                            HttpServletRequest request, 
                            Model model) {
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return "redirect:/login";
        }

        Optional<Reservation> reservationOpt = reservationService.getReservationById(reservationId);
        if (reservationOpt.isEmpty()) {
            model.addAttribute("error", "예약을 찾을 수 없습니다.");
            return "redirect:/mypage";
        }

        Reservation reservation = reservationOpt.get();
        if (!reservation.getUserId().equals(userId)) {
            model.addAttribute("error", "본인의 예약만 리뷰를 작성할 수 있습니다.");
            return "redirect:/mypage";
        }

        // 이미 리뷰가 작성되었는지 확인
        Optional<Review> existingReview = reviewService.getReviewByReservationId(reservationId);
        if (existingReview.isPresent()) {
            model.addAttribute("error", "이미 리뷰가 작성되었습니다.");
            return "redirect:/mypage";
        }

        // 예약이 완료되었는지 확인
        if (!"COMPLETED".equals(reservation.getStatus())) {
            model.addAttribute("error", "완료된 예약만 리뷰를 작성할 수 있습니다.");
            return "redirect:/mypage";
        }

        model.addAttribute("reservation", reservation);
        model.addAttribute("userId", userId);
        return "review-form";
    }

    @PostMapping("/review")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createReview(
            @RequestParam Long reservationId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment,
            @RequestParam(required = false) String tags,
            HttpServletRequest request) {
        
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }

        try {
            reviewService.createReview(reservationId, userId, rating, comment, tags);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/reviews/my")
    public String myReviews(HttpServletRequest request, Model model) {
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return "redirect:/login";
        }

        var reviews = reviewService.getReviewsByUserId(userId);
        
        // 각 리뷰의 좌석 정보를 가져와서 Map으로 저장
        Map<Long, Seat> seatMap = new HashMap<>();
        for (Review review : reviews) {
            if (review.getSeatId() != null && !seatMap.containsKey(review.getSeatId())) {
                Seat seat = seatService.getSeatById(review.getSeatId());
                if (seat != null) {
                    seatMap.put(review.getSeatId(), seat);
                }
            }
        }
        
        // 각 리뷰의 예약 정보를 가져와서 Map으로 저장
        Map<Long, Reservation> reservationMap = new HashMap<>();
        for (Review review : reviews) {
            if (review.getReservationId() != null && !reservationMap.containsKey(review.getReservationId())) {
                Optional<Reservation> reservationOpt = reservationService.getReservationById(review.getReservationId());
                if (reservationOpt.isPresent()) {
                    reservationMap.put(review.getReservationId(), reservationOpt.get());
                }
            }
        }
        
        model.addAttribute("reviews", reviews);
        model.addAttribute("seatMap", seatMap);
        model.addAttribute("reservationMap", reservationMap);
        model.addAttribute("userId", userId);
        return "review-list";
    }

    @GetMapping("/reviews/seat/{seatId}")
    public String seatReviews(@PathVariable Long seatId, Model model) {
        var reviews = reviewService.getReviewsBySeatId(seatId);
        var seat = seatService.getSeatById(seatId);
        
        model.addAttribute("reviews", reviews);
        model.addAttribute("seat", seat);
        return "review-list";
    }

    @GetMapping("/reviews/reservation/{reservationId}")
    public String reservationReview(@PathVariable Long reservationId,
                                   HttpServletRequest request,
                                   Model model) {
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return "redirect:/login";
        }

        // 예약 정보 조회
        Optional<Reservation> reservationOpt = reservationService.getReservationById(reservationId);
        if (reservationOpt.isEmpty()) {
            model.addAttribute("error", "예약을 찾을 수 없습니다.");
            return "redirect:/mypage";
        }

        Reservation reservation = reservationOpt.get();
        // 본인의 예약인지 확인
        if (!reservation.getUserId().equals(userId)) {
            model.addAttribute("error", "본인의 예약만 조회할 수 있습니다.");
            return "redirect:/mypage";
        }

        // 해당 예약의 리뷰 조회
        Optional<Review> reviewOpt = reviewService.getReviewByReservationId(reservationId);
        if (reviewOpt.isEmpty()) {
            model.addAttribute("error", "이 예약에 대한 리뷰가 없습니다.");
            return "redirect:/mypage";
        }

        Review review = reviewOpt.get();
        Seat seat = seatService.getSeatById(review.getSeatId());
        
        model.addAttribute("reviews", List.of(review));
        model.addAttribute("seat", seat);
        model.addAttribute("reservation", reservation);
        model.addAttribute("userId", userId);
        return "review-list";
    }

    @GetMapping("/api/reviews/seat/{seatId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSeatReviews(@PathVariable Long seatId) {
        var reviews = reviewService.getReviewsBySeatId(seatId);
        
        // 평균 평점 계산
        double averageRating = 0.0;
        if (!reviews.isEmpty()) {
            averageRating = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);
        }
        
        return ResponseEntity.ok(Map.of(
            "reviews", reviews,
            "averageRating", averageRating,
            "totalCount", reviews.size()
        ));
    }

    @DeleteMapping("/review/{reviewId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteReview(
            @PathVariable Long reviewId,
            HttpServletRequest request) {
        
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }

        try {
            reviewService.deleteReview(reviewId, userId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "리뷰 삭제 중 오류가 발생했습니다."));
        }
    }

    @GetMapping("/api/seat/{seatId}/review-status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSeatReviewStatus(@PathVariable Long seatId) {
        var reviews = reviewService.getReviewsBySeatId(seatId);
        boolean hasReview = !reviews.isEmpty();
        return ResponseEntity.ok(Map.of("hasReview", hasReview));
    }

    @GetMapping("/api/seat/{seatId}/tags")
    public ResponseEntity<Map<String, Object>> getSeatTags(@PathVariable Long seatId) {
        var tags = reviewService.getRecentTagsBySeatId(seatId, 3);
        return ResponseEntity.ok(Map.of("tags", tags));
    }

    private String getUserIdFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("userId".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}


