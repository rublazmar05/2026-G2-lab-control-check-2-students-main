package es.us.dp1.g2_26_27.control_check_2.course;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.g2_26_27.control_check_2.exceptions.AccessDeniedException;
import es.us.dp1.g2_26_27.control_check_2.exceptions.ResourceNotFoundException;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import es.us.dp1.g2_26_27.control_check_2.user.UserService;

@RestController
@RequestMapping("/api/v1/courses")
public class ChessCourseController {

    ChessCourseService courseService;

    @Autowired
    public ChessCourseController(ChessCourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/{courseId}/ranking")
    public ResponseEntity<List<RankingEntry>> getCourseRanking(@PathVariable Integer courseId) {
        List<RankingEntry> ranking = courseService.getRanking(courseId);       
        return ResponseEntity.ok(ranking);
    }
}
