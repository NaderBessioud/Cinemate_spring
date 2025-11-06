package tn.cinemate.Services;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tn.cinemate.DTO.Cinemashowtimes;
import tn.cinemate.DTO.Showtime;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Film;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Salle;
import tn.cinemate.Repositories.FilmRepo;
import tn.cinemate.Repositories.PresentationRepo;
import tn.cinemate.Repositories.SalleRepo;

@Service
public class PresentationService {
	@Autowired
	private PresentationRepo presentationRepo;
	
	@Autowired
	private FilmRepo filmRepo;
	
	@Autowired
	private SalleRepo srepo;
	
	@Autowired
	private FileFTPService fileFTPService;
	
	@Autowired
	private NotifTokenService notifTokenService;
	
	@Transactional
	public void addPresentation(Presentation pres) {

		Film film=filmRepo.findById(pres.getFilmpres().getId()).get();
		Salle salle=srepo.findById(pres.getSallepres().getId()).get();
		pres.setFilmpres(film);
		pres.setSallepres(salle);
		pres.setNbpdispo(pres.getSallepres().getNbplaces());
		Presentation present= presentationRepo.save(pres);
		
		film.getPresentations().add(present);
		filmRepo.save(film);
		salle.getPresentations().add(present);
		srepo.save(salle);
		
		notifTokenService.sendNotificationToAllUserd("new Show", "a new show of "+film.getTitre()+" is now available");

		
	}
	
	public List<Presentation> getAllPresentations(){
		return (List<Presentation>) presentationRepo.findAll();
	}
	
	public void updatePres(Presentation pres) {
		Presentation p=presentationRepo.findById(pres.getId()).get();
		if(pres.getSallepres().getId() != p.getSallepres().getId()) {
			pres=presentationRepo.save(pres);
			Salle s=srepo.findById(p.getSallepres().getId()).get();
			s.getPresentations().remove(pres);
			Salle news=srepo.findById(pres.getSallepres().getId()).get();
			news.getPresentations().add(pres);
			srepo.save(s);
			srepo.save(news);
			
		}
		else {
			presentationRepo.save(pres);
		}
		
	}
	
	public Presentation getPresentationById(long id) {
		return presentationRepo.findById(id).get();
	}
	
	@Transactional
	public void deletePres(long id) {
		Presentation pres=presentationRepo.findById(id).get();
		Salle s=srepo.findById(pres.getSallepres().getId()).get();
		Film film=filmRepo.findById(pres.getFilmpres().getId()).get();
		presentationRepo.delete(pres);
		film.getPresentations().remove(pres);
		filmRepo.save(film);
		s.getPresentations().remove(pres);
		srepo.save(s);
		
	}
	
	
	public List<Cinemashowtimes> getPresByFilm(long idf){
		List<Cinemashowtimes> result = new ArrayList<Cinemashowtimes>();
		Film film=filmRepo.findById(idf).get();
		for (Presentation pres : presentationRepo.findByFilmpres(film)) {
			Showtime showtime=new Showtime(pres.getId(), pres.getDate(),pres.getHeure());
			Cinemashowtimes cinemashowtimes=new Cinemashowtimes(pres.getSallepres().getCinemas(),new ArrayList<Showtime>());
			if(result.contains(cinemashowtimes)) {
				result.get(result.indexOf(cinemashowtimes)).getShowtimes().add(showtime);
			}
			else {
				try {
					cinemashowtimes.getCinema().setImage(fileFTPService.downloadImage(cinemashowtimes.getCinema().getImage()));
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				cinemashowtimes.getShowtimes().add(showtime);
				result.add(cinemashowtimes);
			}
		}
		return result;
		
	}
	
	
	
	public List<Cinemashowtimes> getPresByFilmAndDate(long idf,String datep){
		List<Cinemashowtimes> result = new ArrayList<Cinemashowtimes>();
		Film film=filmRepo.findById(idf).get();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
	     Date date=new Date();
		try {
			date = sdf.parse(datep);
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		for (Presentation pres : presentationRepo.findByFilmpresAndDate(film,date)) {
			Showtime showtime=new Showtime(pres.getId(), pres.getDate(),pres.getHeure());
			Cinema c = pres.getSallepres().getCinemas();
			String imageName = c.getImage(); // just the file name
			String base64Image = "";
		
			try {
			    base64Image = fileFTPService.downloadImage(imageName);
			} catch (IOException e) {
			    e.printStackTrace();
			}
			c.setImage(base64Image);

			Cinemashowtimes cinemashowtimes=new Cinemashowtimes(c,new ArrayList<Showtime>());
			if(result.contains(cinemashowtimes)) {
				result.get(result.indexOf(cinemashowtimes)).getShowtimes().add(showtime);
			}
			else {
				cinemashowtimes.getShowtimes().add(showtime);
				result.add(cinemashowtimes);
			}
		}
		return result;
		
	}
	
	public List<Presentation> getTodayPres(){
	    LocalDate today = LocalDate.now();
	    Date todayDate = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
	    return presentationRepo.findByDate(todayDate);
	}
	
	   public long getLastMonthNbShows() {
    	   Calendar cal = Calendar.getInstance();

    	    
    	    cal.add(Calendar.MONTH, -1); // go to last month
    	    cal.set(Calendar.DAY_OF_MONTH, 1);
    	    cal.set(Calendar.HOUR_OF_DAY, 0);
    	    cal.set(Calendar.MINUTE, 0);
    	    cal.set(Calendar.SECOND, 0);
    	    cal.set(Calendar.MILLISECOND, 0);
    	    Date startOfLastMonth = cal.getTime();
    	    
    	    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
    	    // Optional: set to end of day, but if you store only date, it's not necessary
    	    cal.set(Calendar.HOUR_OF_DAY, 0);
    	    cal.set(Calendar.MINUTE, 0);
    	    cal.set(Calendar.SECOND, 0);
    	    cal.set(Calendar.MILLISECOND, 0);
    	    Date endOfLastMonth = cal.getTime();
    	    return presentationRepo.countPresentaionForPeriod(startOfLastMonth, endOfLastMonth);

    }

}
