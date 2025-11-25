package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.Classroom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ClassroomRepository {

    /**
     * 모든 강의실 조회
     */
    List<Classroom> findAll();

    /**
     * 강의실 ID로 조회
     */
    Optional<Classroom> findById(@Param("classroomId") Long classroomId);

    /**
     * 강의실 생성
     */
    void save(Classroom classroom);
}

