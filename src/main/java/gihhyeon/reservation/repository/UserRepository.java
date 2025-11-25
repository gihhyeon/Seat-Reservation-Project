package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserRepository {

    /**
     * 로그인 ID로 사용자 조회
     */
    Optional<User> findByLoginId(@Param("loginId") String loginId);

    /**
     * 사용자 ID로 사용자 조회
     */
    Optional<User> findByUserId(@Param("userId") Long userId);

    /**
     * 회원가입 - 사용자 생성
     */
    void save(User user);

    /**
     * 로그인 ID 중복 확인
     */
    boolean existsByLoginId(@Param("loginId") String loginId);
}

