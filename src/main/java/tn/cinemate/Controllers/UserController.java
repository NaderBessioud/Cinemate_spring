package tn.cinemate.Controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import lombok.RequiredArgsConstructor;
import tn.cinemate.DTO.Cinemashowtimes;
import tn.cinemate.DTO.FcmTokenRequest;
import tn.cinemate.DTO.PaymentResponse;
import tn.cinemate.DTO.ReservationDetails;
import tn.cinemate.DTO.SalleAndNbPlaces;
import tn.cinemate.Entities.Chaise;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Film;
import tn.cinemate.Entities.Reservation;
import tn.cinemate.Entities.User;
import tn.cinemate.Services.CinemaService;
import tn.cinemate.Services.FilmService;
import tn.cinemate.Services.NotifTokenService;
import tn.cinemate.Services.PresentationService;
import tn.cinemate.Services.ReservationService;
import tn.cinemate.Services.SalleService;
import tn.cinemate.Services.UserService;

@CrossOrigin(origins="*")
@RequestMapping("/cinemate/user")
@RequiredArgsConstructor
@RestController
public class UserController {
	
	@Autowired
	private final ReservationService reservationService;
	
	@Autowired
	private final FilmService filmservice;
	
	@Autowired
	private final PresentationService presentationService;
	
	@Autowired
	private final SalleService salleService;
	
	@Autowired
	private final UserService userService;
	
	@Autowired
	private final CinemaService cinemaService;
	
	@Autowired
	private final NotifTokenService notifTokenService;
	
	@GetMapping("/CheckRes")
	@ResponseBody
	private List<Chaise> CheckChaiseIfReserve(@RequestParam("idp") long idp) {
		return reservationService.CheckReservation(idp);
	}
	
	@PostMapping("/Reserver")
	private void ReserverChaise(@RequestBody List<Chaise> seats,@RequestParam("idp") long idp,@RequestParam("idu") long idu) {
		reservationService.ReserverChaise(idp, seats, idu);
	}
	
	@GetMapping("/getFilms")
	@ResponseBody
	public List<Film> getAll(){
	
		return filmservice.getAll();
		}
	
	@GetMapping("/getFilmById")
	@ResponseBody
	public Film getFilmById(@RequestParam("id") long id){
		return filmservice.getFilmById(id);
		}
	
	@GetMapping("/getPresByFilm")
	@ResponseBody
	public List<Cinemashowtimes> getPresByFilm(@RequestParam("idf") long idf){
		return presentationService.getPresByFilm(idf);
	}
	

	@GetMapping("/getPresByFilmAndDate")
	@ResponseBody
	public List<Cinemashowtimes> getPresByFilmAndDate(@RequestParam("idf") long idf,@RequestParam("datep") String date){
		return presentationService.getPresByFilmAndDate(idf,date);
	}
	
	@GetMapping("/getSalleByPres")
	@ResponseBody
	public SalleAndNbPlaces getSalleAndNbByPres(@RequestParam("idp") long idp) {
		return salleService.getSallesandNbByPres(idp);
	}
	
	@GetMapping("/ReservationByUser")
	@ResponseBody
	public List<ReservationDetails> getReservationByUser(@RequestParam("idu") long idu){
		return reservationService.getReservationDetailByUser(idu);
		
	}
	
	@DeleteMapping("/CancelRes")
	@ResponseBody
	public boolean CancelReservation(@RequestParam("idr") long idr) {
		return reservationService.CancelRes(idr);
	}

	@GetMapping("/CheckOldPass")
	@ResponseBody
	public boolean CheckOldPass(@RequestParam("idu") long idu,@RequestParam("pass") String pass) {
		return userService.CheckOldPAss(idu, pass);
	}
	
	@PutMapping("/UpdateUserPass")
	@ResponseBody
	public User upddateUserPass(@RequestParam("idu") long idu,@RequestParam("pass") String pass) {
		return userService.updatePass(idu, pass);
	}
	
	@PutMapping("/UpdateUser")
	@ResponseBody
	public User UpdateUser(@RequestBody User user) {
		return userService.updateUser(user);
	}
	
	
    @PostMapping("/create-payment-intent")
     @ResponseBody
    public PaymentResponse  createPaymentIntent(@RequestParam("amount") long amount) throws StripeException {
        

     

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amount)
                .setCurrency("eur")
                .build();

        PaymentIntent intent = PaymentIntent.create(params);

        Map<String, String> response = new HashMap<>();
        response.put("clientSecret", intent.getClientSecret());
        return new PaymentResponse(intent.getClientSecret());
    }
    
    @GetMapping("/getUserById")
    @ResponseBody
    public User getUserById(@RequestParam("idu") long idu) {
    	return userService.getUserById(idu);
    }
    
    
    @GetMapping("/getFilmByIdWithimages")
    @ResponseBody
    public Film getFilmByIdWithimages(@RequestParam("idf") long idf) {
    	return filmservice.getFilmByIdWithimage(idf);
    }
    
    
    @GetMapping("/getAllCinemas")
    @ResponseBody
    public List<Cinema> getAllCinema(){
    	return cinemaService.getAll();
    }
    
    @PostMapping("/sendtokenfirebase")
    public void sendtokenfirebase(@RequestBody FcmTokenRequest token) {
    	notifTokenService.addToken(token);
    }
	
}
