package gihhyeon.reservation.repository;

import gihhyeon.reservation.entity.Classroom;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ClassroomMapper {
    List<Classroom> findAll();
    Classroom findById(Long classroomId);
}





