package tn.cinemate.DTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import tn.cinemate.Entities.Film;
import tn.cinemate.Entities.Reservation;

@Data
@AllArgsConstructor
public class ReservationByDay {
	private String day;
	private List<Reservation> reservations;

}
