package gihhyeon.reservation.controller;

import gihhyeon.reservation.dto.request.LoginRequest;
import gihhyeon.reservation.dto.request.SignUpRequest;
import gihhyeon.reservation.dto.response.ApiResponse;
import gihhyeon.reservation.dto.response.UserResponse;
import gihhyeon.reservation.entity.User;
import gihhyeon.reservation.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private static final String SESSION_USER_ID = "userId";

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserResponse>> signUp(@Valid @RequestBody SignUpRequest request) {
        try {
            UserResponse userResponse = userService.signUp(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("회원가입이 완료되었습니다.", userResponse));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(@Valid @RequestBody LoginRequest request,
                                                           HttpSession session) {
        try {
            User user = userService.validateLogin(request);
            
            // 세션에 사용자 ID 저장
            session.setAttribute(SESSION_USER_ID, user.getUserId());
            
            UserResponse userResponse = new UserResponse(
                    user.getUserId(),
                    user.getLoginId(),
                    user.getName(),
                    user.getStudentNum(),
                    user.getTitle(),
                    user.getCreatedAt()
            );
            
            return ResponseEntity.ok(ApiResponse.success("로그인 성공", userResponse));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 3. 내 정보 조회: 자신의 프로필 정보와 획득한 '칭호(Title)'를 확인한다.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyInfo(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("로그인이 필요합니다."));
        }
        
        try {
            UserResponse userResponse = userService.getMyInfo(userId);
            return ResponseEntity.ok(ApiResponse.success(userResponse));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 4. 로그아웃: 현재 세션을 만료시킨다.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(ApiResponse.success("로그아웃되었습니다.", null));
    }
}

