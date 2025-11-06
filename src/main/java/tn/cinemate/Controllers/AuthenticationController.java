package tn.cinemate.Controllers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tn.cinemate.DTO.Imgresponse;
import tn.cinemate.DTO.JwtAuthenticationResponse;
import tn.cinemate.Entities.User;
import tn.cinemate.Services.AuthenticationService;
import tn.cinemate.Services.FileFTPService;
import tn.cinemate.Services.NotifTokenService;
import tn.cinemate.Services.ReservationService;

@CrossOrigin(origins="*")
@RequestMapping("/cinemate/auth")
@RequiredArgsConstructor
@RestController
public class AuthenticationController {

	@Autowired
	private final AuthenticationService authenticationService;
	
	@Autowired
	private final FileFTPService fileFTPService;
	
	@Autowired
	private final ReservationService reservationService;

	@Autowired
	private NotifTokenService notifTokenService;
	
	@PostMapping("/signup")
	@ResponseBody
	public User signup(@RequestBody User user){
		return authenticationService.singup(user);
	}
	
	@PostMapping("/signupUser")
	@ResponseBody
	public User singupUser(@RequestBody User user){
		return authenticationService.singupUser(user);
	}
	
	@GetMapping("/signin")
	@ResponseBody
	public JwtAuthenticationResponse signin(@RequestParam("email") String email, @RequestParam("password") String password) {
		return authenticationService.signin(email, password);
	}
	
	@GetMapping("/CheckEmail")
	@ResponseBody
	public boolean CheckEmail(@RequestParam("email") String email) {
		return authenticationService.CheckEmail(email);
	}
	
	@GetMapping("/CheckCin")
	@ResponseBody
	public boolean CheckCin(@RequestParam("cin") String cin) {
		return authenticationService.CheckCin(cin);
	}
	

	

	 @PostMapping("/uploadImage")
	 @ResponseBody
	 public String uploadImage(@RequestParam(value = "imageFile", required = true) MultipartFile  uploadFile) {
		 String img=fileFTPService.uploadImage(uploadFile);
		 System.out.println("hay iml image "+img);
		 return img;
	 }
	 
	 @PostMapping("/uploadImageForMobile")
	 @ResponseBody
	 public Imgresponse uploadImageForMobile(@RequestParam(value = "imageFile", required = true) MultipartFile  uploadFile) {
		 String img=fileFTPService.uploadImage(uploadFile);
		 System.out.println("hay iml image "+img);
		 return new Imgresponse(img);
	 }
	 
	 @GetMapping("/downloadImage")
		@ResponseBody
		public String downloadImage(@RequestParam("name") String name) throws IOException  {
		 
			return fileFTPService.downloadImage(name);
		}
	 
	 @PostMapping("/registerWithFb")
	 @ResponseBody
	 public JwtAuthenticationResponse registerWithFb(@RequestParam("accesstoken") String accesstoken) {
		 return authenticationService.RegisterWithFB(accesstoken);
		 
	 }
	 
	 
		@GetMapping("/signinWithFb")
		@ResponseBody
		public JwtAuthenticationResponse signinWithFb(@RequestParam("accesstoken") String accesstoken) {
			return authenticationService.signinWithFb(accesstoken);
		}
		
		
		 @PostMapping("/registerWithGoogle")
		 @ResponseBody
		 public JwtAuthenticationResponse registerWithGoogle(@RequestParam("accesstoken") String accesstoken) {
			 return authenticationService.RegisterWithGoogle(accesstoken);
			 
		 }
		 
		 
			@GetMapping("/signinWithGoogle")
			@ResponseBody
			public JwtAuthenticationResponse signinWithGoogle(@RequestParam("accesstoken") String accesstoken) throws Exception {
				return authenticationService.signinWithGoogle(accesstoken);
			}
			
			
			@GetMapping("/testnotif")
			public void testNotif() {
				notifTokenService.TestNotif();
			}
			
			
			
	

		
	 
	
}
