package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.User;
import gihhyeon.reservation.repository.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public void signup(User user) {
        if (userMapper.existsByUserId(user.getUserId())) {
            throw new IllegalArgumentException("이미 존재하는 사용자 ID입니다.");
        }
        
        // 비밀번호 유효성 검증
        validatePassword(user.getPassword());
        
        // 이메일 유효성 검증 (입력된 경우에만)
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            validateEmail(user.getEmail());
        }
        
        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        
        userMapper.insertUser(user);
    }

    /**
     * 비밀번호 유효성 검증
     * - 최소 8자 이상
     * - 대문자 포함
     * - 소문자 포함
     * - 숫자 포함
     * - 특수기호 포함
     */
    private void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("비밀번호는 최소 8자 이상이어야 합니다.");
        }
        
        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpperCase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowerCase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecialChar = true;
            }
        }
        
        if (!hasUpperCase) {
            throw new IllegalArgumentException("비밀번호에 대문자가 포함되어야 합니다.");
        }
        if (!hasLowerCase) {
            throw new IllegalArgumentException("비밀번호에 소문자가 포함되어야 합니다.");
        }
        if (!hasDigit) {
            throw new IllegalArgumentException("비밀번호에 숫자가 포함되어야 합니다.");
        }
        if (!hasSpecialChar) {
            throw new IllegalArgumentException("비밀번호에 특수기호가 포함되어야 합니다.");
        }
    }

    /**
     * 이메일 유효성 검증
     * - 올바른 이메일 형식인지 확인
     */
    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return; // 선택사항이므로 빈 값은 허용
        }
        
        // 이메일 정규식 패턴
        String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        
        if (!email.matches(emailPattern)) {
            throw new IllegalArgumentException("올바른 이메일 형식이 아닙니다.");
        }
        
        // 이메일 길이 제한
        if (email.length() > 100) {
            throw new IllegalArgumentException("이메일은 100자 이하여야 합니다.");
        }
    }

    public Optional<User> findByUserId(String userId) {
        return userMapper.findByUserId(userId);
    }

    public boolean existsByUserId(String userId) {
        return userMapper.existsByUserId(userId);
    }

    public boolean validateUser(String userId, String password) {
        Optional<User> userOpt = userMapper.findByUserId(userId);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        return passwordEncoder.matches(password, user.getPassword());
    }
}

