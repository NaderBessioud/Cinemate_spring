package tn.cinemate.Services;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collections;
import java.util.Date;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.stripe.service.FileService;

import lombok.RequiredArgsConstructor;
import tn.cinemate.DTO.FacebookUser;
import tn.cinemate.DTO.JwtAuthenticationResponse;
import tn.cinemate.Entities.User;
import tn.cinemate.Entities.UserType;
import tn.cinemate.Repositories.UserRepo;

import org.springframework.mock.web.MockMultipartFile;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;







@Service
@RequiredArgsConstructor
public class AuthenticationService {
	
	@Autowired
	private final UserRepo rep;
	
	@Autowired
	private final PasswordEncoder encoder;
	
	@Autowired
	private final AuthenticationManager authenticationManager;
	@Autowired
	private final JWTService jwtService;
	
	
	@Autowired
	private final FileFTPService fileFTPService;
	
	 private final RestTemplate restTemplate = new RestTemplate();
	 
	 private static final String CLIENT_ID = "866201557957-ck2l14b8et8ss15288in93gcpsfgdnee.apps.googleusercontent.com";
	
	public User singup(User user) {
		user.setType(UserType.Admin);
		user.setDateofsignup(new Date());
		user.setPassword(encoder.encode(user.getPassword()));
		return rep.save(user);
	}
	
	public User singupUser(User user) {
		user.setType(UserType.User);
		user.setDateofsignup(new Date());
		user.setPassword(encoder.encode(user.getPassword()));
		return rep.save(user);
	}
	
public JwtAuthenticationResponse signin(String email, String password) {
		
	
		try {
		    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
		    var user = rep.findByEmail(email).orElseThrow(()->new IllegalArgumentException("Invalid email or password"));
			var jwt =jwtService.generateToken(user);
			JwtAuthenticationResponse authenticationResponse = new JwtAuthenticationResponse();
			authenticationResponse.setUser(user);
			authenticationResponse.setToken(jwt);
			
			return authenticationResponse;
		} catch (Exception e) {
			e.printStackTrace();
		    return null;
			
		}
		
	
		
		
	}

		public boolean CheckEmail(String email) {
			return rep.existsByEmail(email);
		}
		public boolean CheckCin(String cin) {
			return rep.existsByCin(cin);
		}
		
		
		  

		public FacebookUser verifyFacebookToken(String accessToken) {
		        String url = "https://graph.facebook.com/me?fields=id,name,email,picture.type(large)&access_token=" + accessToken;
		        ResponseEntity<FacebookUser> response = restTemplate.getForEntity(url, FacebookUser.class);
		        if(response.getBody().getEmail() == null) {
		        	response.getBody().setEmail(response.getBody().getName().replace(" ", "")+"@facebook.com");
		        }
		        return response.getBody();
		    }

		public byte[] downloadImage(String imageUrl) throws IOException {
		        return restTemplate.getForObject(imageUrl, byte[].class);
		    }
		
		public MultipartFile convertBytesToMultipartFile(byte[] imageBytes, String fileName) {
		    return new MockMultipartFile(fileName, fileName, "image/jpeg", imageBytes);
		}
		
		public JwtAuthenticationResponse RegisterWithFB(String accessToken) {
			FacebookUser fbuser=verifyFacebookToken(accessToken);
			if(CheckEmail(fbuser.getEmail())){
				return null;
			}
			else {
				try {
					MultipartFile img=convertBytesToMultipartFile(downloadImage(fbuser.getPicture().getData().getUrl()), fbuser.getName()+"fb.jpg");
					String imgname=fileFTPService.uploadImage(img);
					User newuser=new User();
					newuser.setNom(fbuser.getName());
					newuser.setEmail(fbuser.getEmail());
					newuser.setImage(imgname);
					newuser.setType(UserType.User);
					newuser.setDateofsignup(new Date());
					newuser.setCin("");
					newuser.setPassword(encoder.encode(""));
					newuser= rep.save(newuser);
					return signinwithemail(newuser.getEmail());
					
				} catch (IOException e) {
					
					e.printStackTrace();
				}
			}
			return null;
		}
		
		public JwtAuthenticationResponse signinWithFb(String accesstoken) {
			FacebookUser fbuser=verifyFacebookToken(accesstoken);
			return signinwithemail(fbuser.getEmail());
			
			
		}
		
		private JwtAuthenticationResponse signinwithemail(String email) {
				try {
			    
			    var user = rep.findByEmail(email).orElseThrow(()->new IllegalArgumentException("Invalid email or password"));
				var jwt =jwtService.generateToken(user);
				JwtAuthenticationResponse authenticationResponse = new JwtAuthenticationResponse();
				authenticationResponse.setUser(user);
				authenticationResponse.setToken(jwt);
				
				return authenticationResponse;
			} catch (Exception e) {
				e.printStackTrace();
			    return null;
				
			}
		}
		
		
		  public byte[] downloadImageForGoogle(String imageUrl) {
		        try (InputStream in = new URL(imageUrl).openStream()) {
		            return IOUtils.toByteArray(in);
		        } catch (Exception e) {
		            e.printStackTrace();
		            return null;
		        }
		    }
		
		
		  public GoogleIdToken.Payload verifyToken(String idTokenString) throws Exception {
		        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
		                GoogleNetHttpTransport.newTrustedTransport(),
		                GsonFactory.getDefaultInstance())  // ✅ use GsonFactory instead of JacksonFactory
		                .setAudience(Collections.singletonList(CLIENT_ID))
		                .build();
		        System.out.println("Incoming token: " + idTokenString);
		        System.out.println("Expected audience (Web client ID): " + CLIENT_ID);
		        GoogleIdToken idToken = verifier.verify(idTokenString);
		        if (idToken != null) {
		            return idToken.getPayload();
		        }
		        throw new RuntimeException("Invalid Google ID token");
		    }
		   
		   
		   public JwtAuthenticationResponse RegisterWithGoogle(String idtoken) {
			   try {
				var payload = verifyToken(idtoken);
				  String email = payload.getEmail();
				  if(CheckEmail(email)){
						return null;
					}
			      String name = (String) payload.get("name");
				String pictureUrl = (String) payload.get("picture");
				byte[] profileImage = downloadImageForGoogle(pictureUrl);
				MultipartFile img=convertBytesToMultipartFile(profileImage,name+"google.jpg");
				String imgname=fileFTPService.uploadImage(img);
				User newuser=new User();
				newuser.setNom(name);
				newuser.setEmail(email);
				newuser.setImage(imgname);
				newuser.setType(UserType.User);
				newuser.setDateofsignup(new Date());
				newuser.setCin("");
				newuser.setPassword(encoder.encode(""));
				newuser= rep.save(newuser);
				return signinwithemail(newuser.getEmail());
				
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return null;
			}
		   }
		   
		   
			public JwtAuthenticationResponse signinWithGoogle(String accesstoken) throws Exception {
				var payload = verifyToken(accesstoken);
				 String email = payload.getEmail();
				return signinwithemail(email);
				
				
			}
		   
		   
		 
		
	


}
