package tn.cinemate.Repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import tn.cinemate.DTO.FilmRevenue;
import tn.cinemate.Entities.Cinema;

@Repository
public interface CinemaRepo extends CrudRepository<Cinema, Long> {
	
	@Query("Select new tn.cinemate.DTO.FilmRevenue(c.libelle,Count(r)) From Cinema c join c.salles s join s.presentations p join p.reservations r GROUP BY c.libelle ORDER BY COUNT(r) DESC")
	List<FilmRevenue> getRevenueByCinema(Pageable pageable);

}
