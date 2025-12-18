package gihhyeon.reservation.controller;

import gihhyeon.reservation.entity.User;
import gihhyeon.reservation.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String userId, 
                       @RequestParam String password,
                       HttpServletResponse response,
                       Model model) {
        if (userService.validateUser(userId, password)) {
            // 쿠키 생성
            Cookie cookie = new Cookie("userId", userId);
            cookie.setPath("/");
            cookie.setMaxAge(60 * 60 * 24 * 7); // 7일
            response.addCookie(cookie);
            return "redirect:/";
        } else {
            model.addAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
            return "login";
        }
    }

    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String userId,
                        @RequestParam String password,
                        @RequestParam String name,
                        @RequestParam(required = false) String email,
                        Model model) {
        try {
            User user = User.builder()
                    .userId(userId)
                    .password(password)
                    .name(name)
                    .email(email)
                    .build();
            
            userService.signup(user);
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("userId", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/";
    }

    @GetMapping("/check-userid")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkUserId(@RequestParam String userId) {
        boolean exists = userService.existsByUserId(userId);
        return ResponseEntity.ok(Map.of("exists", exists, "available", !exists));
    }
}
