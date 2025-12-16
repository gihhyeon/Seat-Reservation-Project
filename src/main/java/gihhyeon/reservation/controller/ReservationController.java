package gihhyeon.reservation.controller;

import gihhyeon.reservation.entity.Reservation;
import gihhyeon.reservation.entity.SeatStatus;
import gihhyeon.reservation.service.ReservationService;
import gihhyeon.reservation.service.SeatService;
import gihhyeon.reservation.service.ClassroomService;
import gihhyeon.reservation.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ReservationController {

    private final SeatService seatService;
    private final ReservationService reservationService;
    private final ClassroomService classroomService;
    private final ReviewService reviewService;

    @GetMapping("/reservation/{classroomId}")
    public String seatMap(@PathVariable Long classroomId,
                         @RequestParam(required = false) String date,
                         HttpServletRequest request,
                         Model model) {
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return "redirect:/login";
        }

        LocalDate reservationDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        
        var classroom = classroomService.getClassroomById(classroomId);
        if (classroom == null) {
            return "redirect:/classroom";
        }

        List<SeatStatus> seats = seatService.getSeatsWithStatus(classroomId, reservationDate);
        
        // 2차원 배열로 변환 (5행 x 10열)
        SeatStatus[][] seatGrid = new SeatStatus[5][10];
        for (SeatStatus seat : seats) {
            int row = seat.getSeatRow() - 1;
            int col = seat.getSeatCol() - 1;
            if (row >= 0 && row < 5 && col >= 0 && col < 10) {
                seatGrid[row][col] = seat;
            }
        }

        model.addAttribute("classroom", classroom);
        model.addAttribute("seatGrid", seatGrid);
        model.addAttribute("reservationDate", reservationDate);
        model.addAttribute("userId", userId);

        return "seat-map";
    }

    @PostMapping("/reservation")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createReservation(
            @RequestParam Long seatId,
            @RequestParam String date,
            @RequestParam String startTime,
            @RequestParam String endTime,
            HttpServletRequest request) {
        
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }

        try {
            LocalDate reservationDate = LocalDate.parse(date);
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);

            Reservation reservation = reservationService.createReservation(
                    userId, seatId, reservationDate, start, end);

            return ResponseEntity.ok(Map.of("success", true, "reservationId", reservation.getReservationId()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/mypage")
    public String myPage(HttpServletRequest request, Model model) {
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return "redirect:/login";
        }

        List<Reservation> reservations = reservationService.getReservationsByUserId(userId);
        
        // 각 예약에 대해 리뷰 작성 여부 확인
        Map<Long, Boolean> hasReviewMap = new java.util.HashMap<>();
        for (Reservation reservation : reservations) {
            if ("COMPLETED".equals(reservation.getStatus())) {
                var reviewOpt = reviewService.getReviewByReservationId(reservation.getReservationId());
                hasReviewMap.put(reservation.getReservationId(), reviewOpt.isPresent());
            }
        }
        
        model.addAttribute("reservations", reservations);
        model.addAttribute("hasReviewMap", hasReviewMap);
        model.addAttribute("userId", userId);

        return "profile";
    }

    @PostMapping("/reservation/{reservationId}/cancel")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> cancelReservation(
            @PathVariable Long reservationId,
            HttpServletRequest request) {
        
        String userId = getUserIdFromCookie(request);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }

        try {
            reservationService.cancelReservation(reservationId, userId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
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
