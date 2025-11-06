package tn.cinemate.Services;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.Year;
import java.util.Base64;

import javax.sql.rowset.serial.SerialException;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileFTPService {
	
	 @Value("${ftp.private-pass}")
	    private String privateKey;
	
	public String uploadImage(MultipartFile uploadFile) {
    	
   	 FTPClient ftpClient = new FTPClient();
		  
		     try {
		         ftpClient.connect("ftp-cinemate.alwaysdata.net", 21);
		         ftpClient.login("cinemate_ftp", privateKey);
		         ftpClient.enterLocalPassiveMode();
		         ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
		         InputStream inputStream = uploadFile.getInputStream();
		         String extension = FilenameUtils.getExtension(uploadFile.getOriginalFilename());
		         System.out.println("Start uploading first file");		         
		         boolean done = ftpClient.storeFile(uploadFile.getOriginalFilename(), inputStream);
		         inputStream.close();
		         if (done) {
		             System.out.println("The first file is uploaded successfully.");
		         }

		     } catch (IOException ex) {
		         System.out.println("Error: " + ex.getMessage());
		         ex.printStackTrace();
		     } finally {
		         try {
		             if (ftpClient.isConnected()) {
		                 ftpClient.logout();
		                 ftpClient.disconnect();
		             }
		         } catch (IOException ex) {
		             ex.printStackTrace();
		         }
		     }
		     return uploadFile.getOriginalFilename();

		}
	 
	public String downloadImage( String name) throws IOException {
		 FTPClient ftpClient = new FTPClient();
		 String encodidImage="";
		 byte[] data;
		  try {
    		
     	
			  ftpClient.connect("ftp-cinemate.alwaysdata.net", 21);
		         ftpClient.login("cinemate_ftp", privateKey);
         ftpClient.enterLocalPassiveMode();
         ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
         String remoteFile2 = name;
         InputStream inputStream = ftpClient.retrieveFileStream(remoteFile2);
         ByteArrayOutputStream buffer = new ByteArrayOutputStream();
         data = IOUtils.toByteArray(inputStream);
         boolean success = ftpClient.completePendingCommand();
         if (success) {
             System.out.println("File #2 has been downloaded successfully.");
         }
        // outputStream2.close();
         inputStream.close();
        
         
       
          encodidImage=Base64.getEncoder().encodeToString(data);
         encodidImage="data:image/png;base64,"+encodidImage;
         
     } catch (IOException ex) {
         System.out.println("Error: " + ex.getMessage());
         ex.printStackTrace();
        
     }
		  
		  finally {
         try {
             if (ftpClient.isConnected()) {
                 ftpClient.logout();
                 ftpClient.disconnect();
                 
             }
         } catch (IOException ex) {
             ex.printStackTrace();
         }
         
         return encodidImage; 
        
     }
	 }

}
