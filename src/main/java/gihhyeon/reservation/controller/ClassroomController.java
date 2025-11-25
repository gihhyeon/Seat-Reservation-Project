package gihhyeon.reservation.controller;

import gihhyeon.reservation.dto.request.ClassroomCreateRequest;
import gihhyeon.reservation.dto.response.ClassroomSeatMapDto;
import gihhyeon.reservation.entity.Classroom;
import gihhyeon.reservation.service.ClassroomService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/classrooms")
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;
    private static final String SESSION_USER_ID = "userId";

    /**
     * 강의실 목록 페이지
     */
    @GetMapping
    public String classroomList(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);
        
        List<Classroom> classrooms = classroomService.getAllClassrooms();
        model.addAttribute("classrooms", classrooms);
        return "classroom-list";
    }

    /**
     * 강의실 좌석 배치도 페이지
     */
    @GetMapping("/{classroomId}")
    public String seatMap(@PathVariable Long classroomId, 
                         HttpSession session, 
                         Model model) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);
        
        try {
            ClassroomSeatMapDto seatMap = classroomService.getClassroomSeatMap(classroomId);
            model.addAttribute("seatMap", seatMap);
            return "seat-map";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/classrooms";
        }
    }

    /**
     * 강의실 등록 페이지 (관리자용)
     */
    @GetMapping("/create")
    public String createForm(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);
        model.addAttribute("classroomCreateRequest", new ClassroomCreateRequest());
        return "classroom-create";
    }

    /**
     * 강의실 등록 처리
     */
    @PostMapping("/create")
    public String create(@Valid @ModelAttribute ClassroomCreateRequest request,
                        BindingResult bindingResult,
                        HttpSession session,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        model.addAttribute("isLoggedIn", userId != null);

        if (bindingResult.hasErrors()) {
            return "classroom-create";
        }

        try {
            Classroom classroom = classroomService.createClassroom(request);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "강의실 '" + classroom.getName() + "'이(가) 등록되었습니다.");
            return "redirect:/classrooms";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "강의실 등록 중 오류가 발생했습니다: " + e.getMessage());
            return "redirect:/classrooms/create";
        }
    }
}

