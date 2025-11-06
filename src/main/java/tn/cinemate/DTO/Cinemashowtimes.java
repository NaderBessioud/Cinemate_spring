package tn.cinemate.DTO;

import java.util.Date;
import java.util.List;

import lombok.Data;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Salle;
@Data
public class Cinemashowtimes {

  private Cinema cinema;
  private List<Showtime> showtimes;
  
  @Override
  public boolean equals(Object o) {
      if (this == o) return true;
      if (!(o instanceof Cinemashowtimes)) return false;
      Cinemashowtimes cshow = (Cinemashowtimes) o;
      return cshow.getCinema().getId()==this.getCinema().getId();
      
  }

public Cinemashowtimes( Cinema cinema, List<Showtime> showtimes) {
	
	this.cinema = cinema;
	this.showtimes = showtimes;
}
  
  

  
}
