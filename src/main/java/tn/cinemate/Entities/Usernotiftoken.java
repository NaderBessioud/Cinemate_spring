package tn.cinemate.Entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class Usernotiftoken {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private long idun;
	private String token;
	private boolean active;
	
	@ManyToOne
	private User useridn;
	
	
	

}
