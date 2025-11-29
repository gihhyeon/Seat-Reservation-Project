package gihhyeon.reservation.service;

import gihhyeon.reservation.entity.Classroom;
import gihhyeon.reservation.repository.ClassroomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassroomService {

    private final ClassroomMapper classroomMapper;

    public List<Classroom> getAllClassrooms() {
        return classroomMapper.findAll();
    }

    public Classroom getClassroomById(Long classroomId) {
        return classroomMapper.findById(classroomId);
    }
}
