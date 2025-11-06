package tn.cinemate.Controllers;

import java.io.ByteArrayOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tn.cinemate.Entities.Reservation;
import tn.cinemate.Services.AuthenticationService;
import tn.cinemate.Services.FileFTPService;
import tn.cinemate.Services.ReservationService;

@CrossOrigin(origins="*")
@RequestMapping("/cinemate/ticketgeneration")
@RequiredArgsConstructor
@RestController
public class TicketController {
	
	@Autowired
	private final ReservationService reservationService;
	
	@GetMapping("/generateticket")
	@ResponseBody
	public ResponseEntity<byte[]> generateTicket(@RequestParam("url") String url,@RequestParam("seat") String seat) {
	    try {
	    	ByteArrayOutputStream baos = new ByteArrayOutputStream();
	    	 reservationService.generateTicket(url,seat, baos);

	    	 byte[] pdfBytes = baos.toByteArray();
	    	   HttpHeaders headers = new HttpHeaders();
	           headers.setContentType(MediaType.APPLICATION_PDF);
	           headers.setContentDisposition(ContentDisposition.inline().filename("Cinemate_ticket.pdf").build());

	           return ResponseEntity.ok()
	                   .headers(headers)
	                   .body(pdfBytes);
	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	    }
	}
	
	@GetMapping("/getReservationByUrl")
	@ResponseBody
	public Reservation getReservationByUrl(@RequestParam("url") String url) {
		return reservationService.getReservationByTicketUrl(url);
	}
	
	

}
