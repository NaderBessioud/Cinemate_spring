package tn.cinemate.DTO;

import java.util.List;

import lombok.Data;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Salle;

@Data
public class CinemaAndSalle {
	private List<Cinema> cinemas;
	private List<Salle> salles;

}
