package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

@Mapper
public interface UserMapper {
    void insertUser(User user);
    Optional<User> findByUserId(String userId);
    boolean existsByUserId(String userId);
}





