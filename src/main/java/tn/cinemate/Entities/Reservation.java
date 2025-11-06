package tn.cinemate.Entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Reservation {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private String ticketurl;
	@ManyToOne
	private User userres;
	@ManyToMany
	private List<Chaise> chaiseres;
	@ManyToOne
	private Presentation presres;
	

}
