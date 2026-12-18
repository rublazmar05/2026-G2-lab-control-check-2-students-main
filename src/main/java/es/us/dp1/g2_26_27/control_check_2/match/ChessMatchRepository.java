package es.us.dp1.g2_26_27.control_check_2.match;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

public interface ChessMatchRepository extends CrudRepository<ChessMatch, Integer> {

    List<ChessMatch> findAll();

    Optional<ChessMatch> findById(Integer id);

    ChessMatch save(ChessMatch match);

    void delete(ChessMatch match);
}
