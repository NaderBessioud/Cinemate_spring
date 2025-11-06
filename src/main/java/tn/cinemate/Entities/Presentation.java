package tn.cinemate.Entities;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Presentation {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	 @Temporal(TemporalType.DATE)
	    private Date date;
	    private String heure;
	    private int nbpdispo;
	   
	    @ManyToOne
	    private Salle sallepres;
	    
	  
	    @ManyToOne
	    private Film filmpres;
	    
	    
	    
	    @JsonIgnore
	    @OneToMany(mappedBy = "presres")
	    private List<Reservation> reservations;
	    
	    @Override
	    public String toString() {
	    	return "hadhha id mtaa film==="+filmpres;
	    }
	

}
