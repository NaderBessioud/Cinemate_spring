package tn.cinemate.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FilmRevenue {
	private String film;
	private Long  revenue;

}
