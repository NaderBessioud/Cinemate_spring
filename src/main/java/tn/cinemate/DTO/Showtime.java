package tn.cinemate.DTO;

import java.util.Date;
import java.util.List;

import lombok.Data;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Salle;
@Data
public class Showtime {
		private long idp;
	  private Date date;
	  private String time;
	public Showtime(long idp, Date date, String time) {
		this.idp = idp;
		this.date = date;
		this.time = time;
	}
	  
	  
}
