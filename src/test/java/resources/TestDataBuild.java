package resources;

import pojo.BookingDates;
import pojo.BookingRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TestDataBuild {
    public String loginPayload(String username, String password){
        return "{\n" +
                "    \"username\" : \""+username+"\",\n" +
                "    \"password\" : \""+password+"\"\n" +
                "}";
    }

    public BookingRequest bookingRequestPayLoad(String firstname, String lastname, Integer totalprice, Boolean depositpaid, String checkin, String checkout, String additionalneeds) throws ParseException{
        BookingRequest request = new BookingRequest();
        BookingDates bookingDates = new BookingDates();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date checkinDate = formatter.parse(checkin);
        Date checkOutDate = formatter.parse(checkout);
        request.setFirstname(firstname);
        request.setLastname(lastname);
        request.setTotalprice(totalprice);
        request.setDepositpaid(depositpaid);
        bookingDates.setCheckin(checkinDate);
        bookingDates.setCheckout(checkOutDate);
        request.setBookingDates(bookingDates);
        request.setAdditionalneeds(additionalneeds);
        return request;
    }

}
