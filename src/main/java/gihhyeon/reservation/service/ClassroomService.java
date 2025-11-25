package gihhyeon.reservation.service;

import gihhyeon.reservation.dto.request.ClassroomCreateRequest;
import gihhyeon.reservation.dto.response.ClassroomSeatMapDto;
import gihhyeon.reservation.dto.response.SeatStatusDto;
import gihhyeon.reservation.entity.Classroom;
import gihhyeon.reservation.repository.ClassroomRepository;
import gihhyeon.reservation.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassroomService {

    private final ClassroomRepository classroomRepository;
    private final SeatRepository seatRepository;

    /**
     * 모든 강의실 조회
     */
    public List<Classroom> getAllClassrooms() {
        return classroomRepository.findAll();
    }

    /**
     * 강의실 ID로 조회
     */
    public Classroom getClassroomById(Long classroomId) {
        return classroomRepository.findById(classroomId)
                .orElseThrow(() -> new IllegalArgumentException("강의실을 찾을 수 없습니다."));
    }

    /**
     * 강의실 좌석 배치도 조회
     */
    public ClassroomSeatMapDto getClassroomSeatMap(Long classroomId) {
        Classroom classroom = getClassroomById(classroomId);
        
        // 현재 시간 기준으로 예약 상태 조회
        LocalDateTime currentTime = LocalDateTime.now();
        List<SeatStatusDto> seats = seatRepository.findSeatsWithReservationStatus(classroomId, currentTime);
        
        return new ClassroomSeatMapDto(
                classroom.getClassroomId(),
                classroom.getName(),
                classroom.getTotalRows(),
                classroom.getTotalCols(),
                seats
        );
    }

    /**
     * 강의실 생성
     */
    @Transactional
    public Classroom createClassroom(ClassroomCreateRequest request) {
        Classroom classroom = new Classroom();
        classroom.setName(request.getName());
        classroom.setTotalRows(request.getTotalRows());
        classroom.setTotalCols(request.getTotalCols());
        
        classroomRepository.save(classroom);
        
        return classroom;
    }
}

