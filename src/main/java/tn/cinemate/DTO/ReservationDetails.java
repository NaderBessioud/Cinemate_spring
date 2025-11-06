package tn.cinemate.DTO;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import tn.cinemate.Entities.Chaise;

@Data
@AllArgsConstructor
public class ReservationDetails {
	private long idp;
	private String movietitle;
	private String movieimg;
	private Date date;
	private String time;
	private String cinema;
	private String salle;
	private List<Chaise> seats;

}
