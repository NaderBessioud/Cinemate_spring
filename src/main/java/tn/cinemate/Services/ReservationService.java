package tn.cinemate.Services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tn.cinemate.DTO.ReservationByDay;
import tn.cinemate.DTO.ReservationDetails;
import tn.cinemate.DTO.FilmRevenue;
import tn.cinemate.DTO.MonthRevenue;
import tn.cinemate.DTO.RevenueByDayAndTime;
import tn.cinemate.Entities.Chaise;
import tn.cinemate.Entities.Presentation;
import tn.cinemate.Entities.Reservation;
import tn.cinemate.Entities.Salle;
import tn.cinemate.Entities.User;
import tn.cinemate.Repositories.ChaiseRepo;
import tn.cinemate.Repositories.PresentationRepo;
import tn.cinemate.Repositories.ReservationRepo;
import tn.cinemate.Repositories.SalleRepo;
import tn.cinemate.Repositories.UserRepo;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.*;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.io.image.ImageDataFactory;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import java.io.File;
import com.itextpdf.layout.borders.SolidBorder;




@Service
public class ReservationService {
	
	@Autowired
	private ReservationRepo repo;
	
	@Autowired
	private PresentationRepo presentationRepo;
	@Autowired
	private SalleRepo Srepo;
	
	@Autowired
	private ChaiseRepo chaiseRepo;
	
	@Autowired
	private UserRepo Userrepo;
	
	@Autowired
	private FileFTPService fileFTPService;
	
	@Autowired
	private EmailService emailService;
	public List<Chaise> CheckReservation(long idp) {
		
		List<Chaise> reserved=new ArrayList<Chaise>();
		Presentation pres =presentationRepo.findById(idp).get();
		for (Reservation res : repo.findByPresres(pres)) {
			reserved.addAll(res.getChaiseres());
		}
		
		return reserved;
		
		
	}
	
	@Transactional
	public void ReserverChaise(long idp,List<Chaise> seats, long idu) {
		Reservation res = new Reservation();
		res.setChaiseres(new ArrayList<Chaise>());
		Presentation pres =presentationRepo.findById(idp).get();
		Salle s=Srepo.findById(pres.getSallepres().getId()).get();
		for (Chaise chaise : seats) {
			
			Chaise c =chaiseRepo.findByNumAndRangAndSallech(chaise.getNum(), chaise.getRang(), s);
			res.getChaiseres().add(c);
			
		}
		User user=Userrepo.findById(idu).get();
		
		res.setPresres(pres);
		res.setUserres(user);
		 
		res=repo.save(res);
		 String URL ="http://192.168.137.1:4200/cinemate/ticket/";
		  String hashed=hashString("generateticketforres/"+res.getId());
		  res.setTicketurl(URL+hashed);
		  res=repo.save(res);
		  
		pres.setNbpdispo(pres.getNbpdispo()-1);
		pres.getReservations().add(res);
		presentationRepo.save(pres);
		for (Chaise chaise : seats) {
			Chaise ch =chaiseRepo.findByNumAndRangAndSallech(chaise.getNum(), chaise.getRang(), s);
			ch.getReservations().add(res);
			chaiseRepo.save(ch);
			
		}
	
		
		user.getReservations().add(res);
		Userrepo.save(user);
		 try {
			byte[] qrBytes = generateQRCodeBytes(res.getTicketurl(), 100, 100);
			emailService.sendEmailWithAttachment(user.getEmail(), pres.getFilmpres().getTitre(), pres.getDate(), pres.getHeure(), qrBytes);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
	}
	
	public List<Reservation> getReservationsByUser(long idu){
		User user= Userrepo.findById(idu).get();
		List<Reservation> result = new ArrayList<Reservation>();
		if(repo.existsByUserres(user)) {
			result=repo.findByUserres(user);
			result.sort(Comparator.comparing(r -> r.getPresres().getDate()));
			
		}
		return result;
	}
	
	@Transactional
	public boolean CancelRes(long idr) {
		Reservation res=repo.findById(idr).get();
		User user = Userrepo.findById(res.getUserres().getId()).get();
		Presentation pre=presentationRepo.findById(res.getPresres().getId()).get();
		List<Chaise> chaises=new ArrayList<Chaise>();
	
		for(Chaise c:res.getChaiseres()){
			chaises.add(c);
		}
		repo.delete(res);
		user.getReservations().remove(res);
		Userrepo.save(user);
		pre.getReservations().remove(res);
		presentationRepo.save(pre);
		for (Chaise chaise : chaises) {
			chaise.getReservations().remove(res);
			chaiseRepo.save(chaise);
		}
		return true;
	}
	
	public List<Float> getRevenueByMonth(){
		List<Float> result= new ArrayList<Float>();
		int currentYear = LocalDate.now().getYear();
		for(int i=1;i<=12;i++) {
			float revenue=repo.CountByYearAndMonth(i, currentYear) *20;
			result.add(revenue);
		}
		return result;
	}
	
	public List<RevenueByDayAndTime> getRevenueByDayAndHour(){
		List<ReservationByDay> dayfilms = new ArrayList<ReservationByDay>();
		List<RevenueByDayAndTime> result = new ArrayList<RevenueByDayAndTime>();
		for(int i=1;i<=7;i++) {
			List<Integer> ress=new ArrayList<Integer>();
			for(int j=0;j<5;j++) {
				ress.add(0);
			}
			result.add(new RevenueByDayAndTime(DayOfWeek.of(i).toString(),ress));
			dayfilms.add(new ReservationByDay(DayOfWeek.of(i).toString(), repo.ReservationByDay(i)));
		}
		
		for (ReservationByDay resbyday : dayfilms) {
			for (Reservation res : resbyday.getReservations()) {
				String time=res.getPresres().getHeure().replace(":", "");
				int timeint=Integer.valueOf(time);
				RevenueByDayAndTime newrev= new RevenueByDayAndTime();
				if(timeint<=500) {
					 newrev= new RevenueByDayAndTime(resbyday.getDay(),null);
					 int oldvalue =result.get(result.indexOf(newrev)).getReservations().get(0);
					 result.get(result.indexOf(newrev)).getReservations().add(0, oldvalue+1);
				}
				else if(timeint > 500 && timeint <= 1000) {
					newrev= new RevenueByDayAndTime(resbyday.getDay(),null);
					int oldvalue =result.get(result.indexOf(newrev)).getReservations().get(1);
					 result.get(result.indexOf(newrev)).getReservations().add(1, oldvalue+1);
				}
				else if(timeint > 1000 && timeint <= 1500) {
					newrev= new RevenueByDayAndTime(resbyday.getDay(),null);
					int oldvalue =result.get(result.indexOf(newrev)).getReservations().get(2);
					 result.get(result.indexOf(newrev)).getReservations().add(2, oldvalue+1);
				}
				
				else if(timeint > 1500 && timeint <= 2000) {
					newrev= new RevenueByDayAndTime(resbyday.getDay(),null);
					int oldvalue =result.get(result.indexOf(newrev)).getReservations().get(3);
					 result.get(result.indexOf(newrev)).getReservations().add(3, oldvalue+1);
				}
				
				else if(timeint > 2000) {
					newrev= new RevenueByDayAndTime(resbyday.getDay(),null);
					int oldvalue =result.get(result.indexOf(newrev)).getReservations().get(4);
					 result.get(result.indexOf(newrev)).getReservations().add(4, oldvalue+1);
				}
				
				
			
				
			}
		}
		return result;
		
		
	}
	

    public double getLastMonthRevenue() {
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
    	    return (repo.countReservationsForPeriod(startOfLastMonth, endOfLastMonth)*20);

    }
	
    public List<ReservationDetails> getReservationDetailByUser(long idu){
    	List<ReservationDetails> result= new ArrayList<ReservationDetails>();
    	User user= Userrepo.findById(idu).get();
    	if(repo.existsByUserres(user)) {
			List<Reservation> reservations=repo.findByUserres(user);
			for (Reservation res : reservations) {
				String img="";
				try {
					img = fileFTPService.downloadImage(res.getPresres().getFilmpres().getAffiche());
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				result.add(new ReservationDetails(res.getId(), res.getPresres().getFilmpres().getTitre(), img,res.getPresres().getDate(), res.getPresres().getHeure(), res.getPresres().getSallepres().getCinemas().getLibelle(), res.getPresres().getSallepres().getLibelle(), res.getChaiseres()));
			}
			result.sort(Comparator.comparing(r -> r.getDate()));
			
		}
		
 
		return result;
    }
    
    public Image generateQRCodeImage(String data, int width, int height) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, width, height);

        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bufferedImage.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "PNG", baos);
        return new Image(ImageDataFactory.create(baos.toByteArray()));
    }
    
    public byte[] generateQRCodeBytes(String data, int width, int height) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, width, height);

        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bufferedImage.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "PNG", baos);
        return baos.toByteArray();
    }
    
    
    public void generateTicket(String resticketurl,String seat, OutputStream outputStream) throws Exception {
        PdfWriter writer = new PdfWriter(outputStream);
        PageSize ticketSize = new PageSize(200, 250);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, ticketSize);
        document.setMargins(10, 10, 10, 10); // small margin
        Reservation res=repo.findByTicketurl(resticketurl);
        // Logo
        Image logo = new Image(ImageDataFactory.create("src/main/resources/static/logo.png"));
        logo.scaleToFit(30, 30); // scale to fit small page

        // QR Code
       

        // Header table (logo + title + QR)
        Table header = new Table(UnitValue.createPercentArray(new float[]{1, 5}))
                .useAllAvailableWidth()
                .setMarginBottom(5);
        header.addCell(new Cell().add(logo)
                .setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setTextAlignment(TextAlignment.LEFT));
        header.addCell(new Cell().add(new Paragraph(res.getPresres().getFilmpres().getTitre())
                .setFontSize(12)
                .setBold()
                .setFontColor(ColorConstants.BLACK)
                .setTextAlignment(TextAlignment.CENTER)) // ← Left-align within cell
                .setBorder(Border.NO_BORDER)
                .setPaddingLeft(-20)); 
        document.add(header);
        Paragraph p = new Paragraph("Cinevog salle1")
                .setFontSize(12)
                
                .setFontColor(ColorConstants.BLACK)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(p);
        
        
        Paragraph ps = new Paragraph(seat)
                .setFontSize(20)
                .setBold()
                .setFontColor(ColorConstants.BLACK)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(ps);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH);
        String formattedDate = sdf.format(res.getPresres().getDate());
        
        Paragraph pdate = new Paragraph(formattedDate)
                .setFontSize(12)
                
                .setFontColor(ColorConstants.BLACK)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(pdate);
        
        Paragraph phour = new Paragraph(res.getPresres().getHeure())
                .setFontSize(12)
                
                .setFontColor(ColorConstants.BLACK)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(phour);
        
        
        
        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 1})) // wider left column
                .useAllAvailableWidth();
        table.setMarginTop(10);
        
        Paragraph penjoy = new Paragraph("Enjoy your movie")
                .setFontSize(12)
                
                .setFontColor(ColorConstants.BLACK);
        Cell textCell = new Cell();
        textCell.add(penjoy.setBorder(Border.NO_BORDER));
        textCell.setBorder(Border.NO_BORDER);
        textCell.setVerticalAlignment(VerticalAlignment.MIDDLE);
        table.addCell(textCell);

      

        Image qrCode = generateQRCodeImage("Movie: " + res.getPresres().getFilmpres().getTitre() + ", Seat: " + seat, 30, 30);
        qrCode.scaleToFit(30, 30);

        Div qrDiv = new Div()
                .add(qrCode)
                .setTextAlignment(TextAlignment.RIGHT); // align image to right inside Div

        Cell imageCell = new Cell()
                .add(qrDiv)
                .setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.TOP)
                .setPadding(0);
        
        table.addCell(imageCell);


        // Add div to the document
        document.add(table);

        

     

       

        // Optional: solid line for separation
        SolidLine lineDrawer = new SolidLine(1f);
        lineDrawer.setColor(ColorConstants.BLACK);
        LineSeparator line = new LineSeparator(lineDrawer);
        line.setMarginTop(15f);
        document.add(line);

        document.close();
    }
    
    
    
    
    public Reservation getReservationByTicketUrl(String url) {
    	return repo.findByTicketurl(url);
    }
    
    public String hashString(String text) {
    	
        
        try {
       
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(text.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

        
           
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }

    
     


}
