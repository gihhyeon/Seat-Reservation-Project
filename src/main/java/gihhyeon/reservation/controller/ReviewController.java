package gihhyeon.reservation.controller;

import gihhyeon.reservation.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/review")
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

    @GetMapping("/api/seat/{seatId}/tags")
    public ResponseEntity<Map<String, Object>> getSeatTags(@PathVariable Long seatId) {
        var tags = reviewService.getRecentTagsBySeatId(seatId, 3);
        return ResponseEntity.ok(Map.of("tags", tags));
    }

    private String getUserIdFromCookie(HttpServletRequest request) {
        jakarta.servlet.http.Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (jakarta.servlet.http.Cookie cookie : cookies) {
                if ("userId".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}





