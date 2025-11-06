package tn.cinemate.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tn.cinemate.DTO.FilmCatRevenue;
import tn.cinemate.DTO.FilmRevenue;
import tn.cinemate.DTO.MonthRevenue;
import tn.cinemate.DTO.RevenueByDayAndTime;
import tn.cinemate.Entities.Cinema;
import tn.cinemate.Entities.Film;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Salle;
import tn.cinemate.Services.CinemaService;
import tn.cinemate.Services.FilmService;
import tn.cinemate.Services.PresentationService;
import tn.cinemate.Services.ReservationService;
import tn.cinemate.Services.SalleService;
import tn.cinemate.Services.UserService;

@CrossOrigin(origins="*")
@RequestMapping("/cinemate/admin")
@RequiredArgsConstructor
@RestController
public class AdminController {
	
	@Autowired
	private final FilmService filmservice;
	
	@Autowired
	private final CinemaService cinemaService;
	
	@Autowired
	private final PresentationService presentationService;
	
	@Autowired
	private final SalleService salleService;
	
	@Autowired
	private final ReservationService reservationService;
	
	@Autowired
	private final UserService userservice;
	
	@PostMapping("/addFilm")
	@ResponseBody
	public Film AddFilm(@RequestBody Film film) {
		return filmservice.AddFilm(film);
	}
	
	@DeleteMapping("/deleteFilm")
	@ResponseBody
	public boolean DeleteFilm(@RequestParam("id") long id) {
		return filmservice.DeleteFilm(id);
	}
	
	@PutMapping("/updateFilm")
	@ResponseBody
	public Film UpdateFilm(@RequestBody Film film) {
		return filmservice.UpdateFilm(film);
	}
	
	@GetMapping("/getFilms")
	@ResponseBody
	public List<Film> getAll(){
		System.out.println("hheaaarree");
		return filmservice.getAll();
		}
	
	@GetMapping("/getFilmById")
	@ResponseBody
	public Film getFilmById(@RequestParam("id") long id){
		return filmservice.getFilmById(id);
		}
	
	@PostMapping("/addCinema")
	@ResponseBody
	public void addCinema(@RequestBody Cinema cinema) {
		 cinemaService.addCinema(cinema);
	}

	@PutMapping("/updateCinema")
	@ResponseBody
	public void updateCinema(@RequestBody Cinema cinema) {
		 cinemaService.UpdateCinema(cinema);
	}
	
	@GetMapping("/getCinemaById")
	@ResponseBody
	public Cinema getCinemaById(@RequestParam("id") long id){
		return cinemaService.getCinemaById(id);
		}
	
	
	@DeleteMapping("/deleteCinema")
	@ResponseBody
	public boolean DeleteCinema(@RequestParam("id") long id) {
		return cinemaService.deleteCinema(id);
	}
	
	@GetMapping("/getAllCinema")
	@ResponseBody
	public List<Cinema> getAllCinemas(){
		return cinemaService.getAll();
	}
	
	@GetMapping("/avaibleCinema")
	@ResponseBody
	public List<Cinema> getAvaibleCinema(@RequestParam("date") String date,@RequestParam("time") String time){
		return cinemaService.getAvaibleCinemas(date, time);
		
	}
	
	@GetMapping("/getAvaibleSallesByCiname")
	@ResponseBody
	public List<Salle> getAvailbleSalleByCinema(@RequestParam("id") long id,@RequestParam("date") String date,@RequestParam("time") String time){
		return salleService.getAvaibleSalleByCinema(id, date, time);
	}
	
	
	@GetMapping("/avaibleCinemaWithUpdate")
	@ResponseBody
	public List<Cinema> getAvaibleCinemaWithUpdate(@RequestParam("id") long id,@RequestParam("date") String date,@RequestParam("time") String time){
		return cinemaService.getAvaibleCinemasWithUpdate(id,date, time);
		
	}
	
	@GetMapping("/getAvaibleSallesByCinameWithUpdate")
	@ResponseBody
	public List<Salle> getAvailbleSalleByCinema(@RequestParam("idp") long idp,@RequestParam("id") long id,@RequestParam("date") String date,@RequestParam("time") String time){
		return salleService.getAvaibleSalleByCinemaWithUpdate(idp,id, date, time);
	}
	
	@PostMapping("/addPres")
	public void addPres(@RequestBody Presentation pres) {
		presentationService.addPresentation(pres);
	}
	
	@GetMapping("/getSalleById")
	@ResponseBody
	public Salle getSalleById(@RequestParam("id") long id) {
		return salleService.getSalleById(id);
	}
	
	@PostMapping("/addSalle")
	public void addSalle(@RequestBody Salle salle) {
		salleService.addSalle(salle);
	}
	
	@GetMapping("/getAllPres")
	@ResponseBody
	public List<Presentation> getAllPresentations(){
		return presentationService.getAllPresentations();
	}
	
	@PutMapping("/updatePres")
	public void updatePres(@RequestBody Presentation pres) {
		presentationService.updatePres(pres);
	}
	
	@GetMapping("/getPresById")
	@ResponseBody
	public Presentation getPresById(@RequestParam("id") long id) {
		return presentationService.getPresentationById(id);
	}
	
	@DeleteMapping("/deletePres")
	public void deletePres(@RequestParam("id") long id) {
		presentationService.deletePres(id);
	}
	
	
	@GetMapping("/getRevenueByMonth")
	@ResponseBody
	public List<Float> getRevenueByMonth(){
		return reservationService.getRevenueByMonth();
	}
	
	
	@GetMapping("/getTop5FilmRevenue")
	@ResponseBody
	public List<FilmRevenue> getTop5FilmRevenue(){
		return filmservice.getTop5FilmRevenue();
	}
	
	@GetMapping("/getTop5CinemaRevenue")
	@ResponseBody
	public List<FilmRevenue> getTop5CinemaRevenue(){
		return cinemaService.getTop5CinemaRevenue();
	}
	

	@GetMapping("/getRevenueByFilmCat")
	@ResponseBody
	public List<FilmCatRevenue> getRevenueByFilmCat(){
		return filmservice.getRevenuByFilmCat();
	}
	
	@GetMapping("/getRevenueByDayAndTime")
	@ResponseBody
	public List<RevenueByDayAndTime> getRevenueByDayAndTime(){
		return reservationService.getRevenueByDayAndHour();
	}
	
	@GetMapping("/getTodayPres")
	@ResponseBody
	public List<Presentation> getTodayPresentation(){
		return presentationService.getTodayPres();
	}
	
	
	@GetMapping("/getLastMonthRevenue")
	@ResponseBody
	public double getLastMonthRevenue(){
		return reservationService.getLastMonthRevenue();
	}
	
	
	@GetMapping("/getLastMonthNbShows")
	@ResponseBody
	public long getLastMonthNbShows(){
		return presentationService.getLastMonthNbShows();
	}
	
	
	
	@GetMapping("/getLastMonthNbUser")
	@ResponseBody
	public long getLastMonthNbUser(){
		return userservice.getLastMonthNbUser();
	}
	
	
	
}
