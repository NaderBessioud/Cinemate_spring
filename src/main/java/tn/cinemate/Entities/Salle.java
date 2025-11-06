package tn.cinemate.Entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Salle {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private String libelle;
	private int nbplaces;
	
	@ManyToOne
	private Cinema cinemas;
	
	@JsonIgnore
	@OneToMany(mappedBy = "sallepres")
	private List<Presentation> presentations;
	
	@JsonIgnore
	@OneToMany(mappedBy = "sallech")
	private List<Chaise> chaises;
}
