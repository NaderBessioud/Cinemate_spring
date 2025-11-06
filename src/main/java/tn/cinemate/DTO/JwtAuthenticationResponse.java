package tn.cinemate.DTO;

import lombok.Data;
import tn.cinemate.Entities.User;

@Data
public class JwtAuthenticationResponse {
	
	private User user;
	private String token;

}
