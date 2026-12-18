package es.us.dp1.g2_26_27.control_check_2.match;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.g2_26_27.control_check_2.exceptions.InvalidMatchResultException;
@Service 
public class ChessMatchService {

    ChessMatchRepository repository;

    public ChessMatchService(Optional<ChessMatchRepository> repository) {
        this.repository = repository.orElse(null);
    }

    @Transactional(readOnly = true) 
    public List<ChessMatch> getAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true) 
    public ChessMatch getById(Integer id) {
        return repository.findById(id).orElse(null);
    }
    @Transactional() 
    public void delete(ChessMatch match) {
        repository.delete(match);
    }

    @Transactional (rollbackFor = InvalidMatchResultException.class)
    public ChessMatch save(ChessMatch match) throws InvalidMatchResultException {
        if(match.getRequester()!=null && match.getRequester().equals(match.getAcceptor()) ) {
            throw new InvalidMatchResultException("The requester and the opponent cannot be the same player");
        }
        if(match.getResignedBy()!=null && (!match.getResignedBy().equals(match.getRequester()) && !match.getResignedBy().equals(match.getAcceptor())) ) {
            throw new InvalidMatchResultException("The player who resigned is not the requester or the opponent");
        }
        if(match.getResignedBy()!=null && match.getDrawAgreed()) { 
            throw new InvalidMatchResultException("A match cannot be both resigned and drawn");
        }
        if(match.getFinish()!=null && (match.getFinish().isBefore(match.getStart()) || match.getFinish().equals(match.getStart()))) {
            throw new InvalidMatchResultException("The finish date cannot be before the start date");
        }
        repository.save(match);
        return match;
    }
}
