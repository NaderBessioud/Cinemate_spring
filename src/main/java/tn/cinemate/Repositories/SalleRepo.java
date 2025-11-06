package tn.cinemate.Repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Salle;


@Repository
public interface SalleRepo extends CrudRepository<Salle, Long> {
	List<Salle> findByCinemas(Cinema cinemas);

}
