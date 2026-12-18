package es.us.dp1.g2_26_27.control_check_2.course;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface ChessCourseRepository extends CrudRepository<ChessCourse, Integer> {

    /**
     * For each student of the course, the points obtained in its finished practice
     * matches: 2 points if the opponent resigned, 1 point if a draw was agreed.
     * Each row is a pair [SchoolMember, Long], sorted by points in descending order.
     */
    @Query("SELECT s, SUM(CASE WHEN m.drawAgreed = TRUE THEN 1 "
         + "                   WHEN m.resignedBy IS NOT NULL AND m.resignedBy <> s THEN 2 "
         + "                   ELSE 0 END) "
         + "FROM ChessCourse c JOIN c.students s JOIN c.practiceMatches m "
         + "WHERE c.id = :courseId AND m.finish IS NOT NULL "
         + "  AND (m.requester = s OR m.acceptor = s) "
         + "GROUP BY s ORDER BY 2 DESC")
    List<Object[]> findStudentPoints(@Param("courseId") Integer courseId);

    @Query("SELECT COUNT(m) FROM ChessCourse c JOIN c.practiceMatches m "
         + "WHERE c.id = :courseId AND m.finish IS NOT NULL")
    Long countFinishedPracticeMatches(@Param("courseId") Integer courseId);
}
