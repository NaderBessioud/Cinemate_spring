package tn.cinemate.Entities;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class Cinema {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private String libelle;
	private String description;
	private String addresse;
	private String lang;
	private String lat;
	private String image;
	
	@JsonIgnore
	@OneToMany(mappedBy = "cinemas")
	private List<Salle> salles;
	

}
