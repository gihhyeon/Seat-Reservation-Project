package gihhyeon.reservation.controller;

import gihhyeon.reservation.dto.request.LoginRequest;
import gihhyeon.reservation.dto.request.SignUpRequest;
import gihhyeon.reservation.dto.response.UserResponse;
import gihhyeon.reservation.entity.User;
import gihhyeon.reservation.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final UserService userService;
    private static final String SESSION_USER_ID = "userId";

    /**
     * 홈 페이지
     */
    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);
        
        if (userId != null) {
            try {
                UserResponse user = userService.getMyInfo(userId);
                model.addAttribute("user", user);
            } catch (Exception e) {
                // 사용자 정보를 가져오지 못한 경우 세션 제거
                session.removeAttribute(SESSION_USER_ID);
                model.addAttribute("isLoggedIn", false);
            }
        }
        return "index";
    }

    /**
     * 회원가입 페이지
     */
    @GetMapping("/signup")
    public String signupForm(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);
        model.addAttribute("signUpRequest", new SignUpRequest());
        return "signup";
    }

    /**
     * 회원가입 처리
     */
    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute SignUpRequest request,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "signup";
        }

        try {
            UserResponse userResponse = userService.signUp(request);
            redirectAttributes.addFlashAttribute("successMessage", "회원가입이 완료되었습니다. 로그인해주세요.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/signup";
        }
    }

    /**
     * 로그인 페이지
     */
    @GetMapping("/login")
    public String loginForm(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    /**
     * 로그인 처리
     */
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginRequest request,
                       BindingResult bindingResult,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            User user = userService.validateLogin(request);
            session.setAttribute(SESSION_USER_ID, user.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "로그인 성공!");
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/login";
        }
    }

    /**
     * 내 정보 페이지
     */
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);

        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "로그인이 필요합니다.");
            return "redirect:/login";
        }

        try {
            UserResponse userResponse = userService.getMyInfo(userId);
            model.addAttribute("user", userResponse);
            model.addAttribute("isLoggedIn", true);
            return "profile";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/login";
        }
    }

    /**
     * 로그아웃 처리
     */
    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("successMessage", "로그아웃되었습니다.");
        return "redirect:/";
    }
}

