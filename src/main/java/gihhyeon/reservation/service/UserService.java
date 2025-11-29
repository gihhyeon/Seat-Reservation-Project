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
        
        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        
        userMapper.insertUser(user);
    }

    public Optional<User> findByUserId(String userId) {
        return userMapper.findByUserId(userId);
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

