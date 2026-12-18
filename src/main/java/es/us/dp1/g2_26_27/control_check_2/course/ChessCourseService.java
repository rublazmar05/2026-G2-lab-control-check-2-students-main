package es.us.dp1.g2_26_27.control_check_2.course;



import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.g2_26_27.control_check_2.exceptions.AccessDeniedException;
import es.us.dp1.g2_26_27.control_check_2.exceptions.ResourceNotFoundException;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import es.us.dp1.g2_26_27.control_check_2.user.UserService;

@Service
public class ChessCourseService {

    ChessCourseRepository repository;
    UserService userService;

    @Autowired
    public ChessCourseService(ChessCourseRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Optional<ChessCourse> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<RankingEntry> getRanking(Integer courseId) {
        SchoolMember currentUser = userService.findCurrentUser();
        ChessCourse course = findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        if(!course.getTeacher().equals(currentUser) && !course.getStudents().contains(currentUser) )
            throw new AccessDeniedException("You are not authorized to view the ranking of this course");
        List<Object[]> rankingData = repository.findStudentPoints(courseId);
        List<RankingEntry> result=rankingData.stream().map(entry -> new RankingEntry((SchoolMember) entry[0], (Long) entry[1]))
                   .collect(Collectors.toList());
        if(result.isEmpty()) {
            throw new ResourceNotFoundException("No ranking available for this course");
        }                
        return result;
    }
}
