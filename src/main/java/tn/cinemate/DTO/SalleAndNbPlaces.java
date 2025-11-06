package tn.cinemate.DTO;

import lombok.Data;
import tn.cinemate.Entities.Salle;

@Data
public class SalleAndNbPlaces {
	private Salle salle;
    private int nb;

}
