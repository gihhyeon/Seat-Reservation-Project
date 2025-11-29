package gihhyeon.reservation.controller;

import gihhyeon.reservation.entity.Ranking;
import gihhyeon.reservation.service.RankingService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final RankingService rankingService;

    @GetMapping("/")
    public String home(HttpServletRequest request, Model model) {
        // 쿠키에서 userId 확인
        String userId = getUserIdFromCookie(request);
        model.addAttribute("isLoggedIn", userId != null);
        model.addAttribute("userId", userId);

        // 랭킹 Top 3 조회
        List<Ranking> topRankings = rankingService.getTopUsers(3);
        model.addAttribute("rankings", topRankings);

        // 로그인한 사용자의 예약 횟수와 랭킹 정보
        if (userId != null) {
            Long reservationCount = rankingService.getReservationCountByUserId(userId);
            model.addAttribute("myReservationCount", reservationCount);
            
            // 칭호 결정 (예약 횟수에 따라)
            String title = getTitleByReservationCount(reservationCount);
            model.addAttribute("myTitle", title);
            
            // 전체 랭킹에서 내 순위 찾기
            List<Ranking> allRankings = rankingService.getTopUsers(100);
            int myRank = findMyRank(allRankings, userId);
            model.addAttribute("myRank", myRank > 0 ? myRank : null);
        }

        return "index";
    }

    private String getTitleByReservationCount(Long count) {
        if (count == null || count == 0) {
            return "예약 초보";
        } else if (count < 5) {
            return "예약 입문자";
        } else if (count < 10) {
            return "예약 중급자";
        } else if (count < 20) {
            return "예약 고수";
        } else {
            return "예약 마스터";
        }
    }

    private int findMyRank(List<Ranking> rankings, String userId) {
        for (int i = 0; i < rankings.size(); i++) {
            if (rankings.get(i).getUserId().equals(userId)) {
                return i + 1;
            }
        }
        return -1;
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

