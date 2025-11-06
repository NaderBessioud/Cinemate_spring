package tn.cinemate.DTO;

public class PaymentResponse {
	
	 private String clientSecret;

	    public PaymentResponse() {} // default constructor

	    public PaymentResponse(String clientSecret) {
	        this.clientSecret = clientSecret;
	    }

	    public String getClientSecret() {
	        return clientSecret;
	    }

	    public void setClientSecret(String clientSecret) {
	        this.clientSecret = clientSecret;
	    }

}
