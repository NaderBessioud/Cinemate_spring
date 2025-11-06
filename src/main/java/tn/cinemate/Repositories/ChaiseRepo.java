package tn.cinemate.Repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import tn.cinemate.Entities.Chaise;
import tn.cinemate.Entities.Salle;

@Repository
public interface ChaiseRepo extends CrudRepository<Chaise,Long>{
	
	Chaise findByNumAndRangAndSallech(int num,String rang, Salle salle);
	List<Chaise> findBySallech(Salle salle);

}
