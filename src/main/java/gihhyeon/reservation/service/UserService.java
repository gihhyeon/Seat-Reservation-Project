package gihhyeon.reservation.service;

import gihhyeon.reservation.dto.request.LoginRequest;
import gihhyeon.reservation.dto.request.SignUpRequest;
import gihhyeon.reservation.dto.response.UserResponse;
import gihhyeon.reservation.entity.User;
import gihhyeon.reservation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse signUp(SignUpRequest request) {
        // 로그인 ID 중복 확인
        if (userRepository.existsByLoginId(request.getLoginId())) {
            throw new IllegalArgumentException("이미 사용 중인 로그인 ID입니다.");
        }

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // User 엔티티 생성
        User user = new User();
        user.setLoginId(request.getLoginId());
        user.setPassword(encodedPassword);
        user.setName(request.getName());
        user.setStudentNum(request.getStudentNum());
        user.setTitle("새내기");
        user.setCreatedAt(java.time.LocalDateTime.now());

        // 저장
        userRepository.save(user);

        return new UserResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getName(),
                user.getStudentNum(),
                user.getTitle(),
                user.getCreatedAt()
        );
    }

    /**
     * 로그인 - ID와 비밀번호 검증
     */
    public User validateLogin(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByLoginId(request.getLoginId());

        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("로그인 ID 또는 비밀번호가 올바르지 않습니다.");
        }

        User user = userOpt.get();

        // 비밀번호 검증
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("로그인 ID 또는 비밀번호가 올바르지 않습니다.");
        }

        return user;
    }

    /**
     * 내 정보 조회
     */
    public UserResponse getMyInfo(Long userId) {
        Optional<User> userOpt = userRepository.findByUserId(userId);

        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
        }

        User user = userOpt.get();

        return new UserResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getName(),
                user.getStudentNum(),
                user.getTitle(),
                user.getCreatedAt()
        );
    }
}

