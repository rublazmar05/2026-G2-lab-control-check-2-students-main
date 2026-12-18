package es.us.dp1.g2_26_27.control_check_2.auth;

import java.util.ArrayList;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.us.dp1.g2_26_27.control_check_2.auth.payload.request.SignupRequest;
import es.us.dp1.g2_26_27.control_check_2.user.Authorities;
import es.us.dp1.g2_26_27.control_check_2.user.AuthoritiesService;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import es.us.dp1.g2_26_27.control_check_2.user.UserService;

@Service
public class AuthService {

	private final AuthoritiesService authoritiesService;
	private final UserService userService;
	//private final PlayerService playerService;
	

	@Autowired
	public AuthService(AuthoritiesService authoritiesService, UserService userService
			// PlayerService playerService
			) {
		this.authoritiesService = authoritiesService;
		this.userService = userService;
		//this.playerService = ownerService;		
	}

	@Transactional
	public void createUser(@Valid SignupRequest request) {
		SchoolMember user = new SchoolMember();
		user.setUsername(request.getUsername());
		// Raw password: UserService.saveUser encodes it (encoding it here too would hash it twice)
		user.setPassword(request.getPassword());
		String strRoles = request.getAuthority();
		Authorities role;

		switch (strRoles.toLowerCase()) {
		case "admin":
			role = authoritiesService.findByAuthority("ADMIN");
			user.setAuthority(role);
			userService.saveUser(user);
			break;
		default:
			role = authoritiesService.findByAuthority("PLAYER");
			user.setAuthority(role);
			userService.saveUser(user);
			/*Player player = new Player();
			player.setFirstName(request.getFirstName());
			player.setLastName(request.getLastName());
			player.setAddress(request.getAddress());
			player.setCity(request.getCity());
			player.setTelephone(request.getTelephone());
			player.setUser(user);
			playerService.savePlayer(player);
			*/
		}
	}

}
