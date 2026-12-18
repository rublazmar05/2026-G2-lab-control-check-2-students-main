package es.us.dp1.g2_26_27.control_check_2.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;


public interface UserRepository extends  CrudRepository<SchoolMember, Integer>{


	Optional<SchoolMember> findByUsername(String username);

	Boolean existsByUsername(String username);

	Optional<SchoolMember> findById(Integer id);

	@Query("SELECT u FROM SchoolMember u WHERE u.authority.authority = :auth")
	Iterable<SchoolMember> findAllByAuthority(String auth);


}
