package tn.cinemate.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import tn.cinemate.Entities.FilmCat;

@Data
@AllArgsConstructor
public class FilmCatRevenue {
	private FilmCat film;
	private Long revenue;

}
