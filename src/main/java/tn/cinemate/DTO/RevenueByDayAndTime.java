package tn.cinemate.DTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RevenueByDayAndTime {
	private String day;
	
	private List<Integer> reservations;
	
	  @Override
	    public boolean equals(Object o) {
	        if (this == o) return true;
	        if (o == null || getClass() != o.getClass()) return false;

	        RevenueByDayAndTime rev = (RevenueByDayAndTime) o;

	        return day.equals(rev.getDay()) ;
	    }

}
