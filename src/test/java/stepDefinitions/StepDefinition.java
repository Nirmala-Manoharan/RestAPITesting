package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apiguardian.api.API;
import org.junit.Assert;
import pojo.BookingRequest;
import pojo.BookingResponse;
import resources.APIResources;
import resources.TestDataBuild;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static io.restassured.RestAssured.*;
import static resources.Utils.getProperty;
import static resources.Utils.getValueFromJson;

public class StepDefinition {
    RequestSpecification request;
    Response response;
    TestDataBuild testDataBuild = new TestDataBuild();
    static BookingRequest bookingRequest;
    static int bookingId;
    static String token;

    @Given("User must be registered with {string} and {string}")
    public void user_must_be_registered_with_and(String username, String password) throws IOException {
        request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON)
                  .body(testDataBuild.loginPayload(username, password));
    }

    @When("call post API")
    public void call_post_api() {
        APIResources resource = APIResources.valueOf("Auth");
         response = request.when().post(resource.getResource());
    }

    @Then("Verify that response has token key")
    public void verify_that_response_has_token_key() {
        //System.out.println(response.asString());
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertNotNull(getValueFromJson(response.asString(), "token"));
        token = getValueFromJson(response.asString(), "token");
    }

    @Given("User has booking details {string}, {string}, {int}, {string}, {string}, {string}, {string}")
    public void user_has_booking_details(String firstname, String lastname, Integer totalprice, String depositpaid, String checkin, String checkout, String additionalneeds) throws ParseException, IOException {
        bookingRequest = testDataBuild.bookingRequestPayLoad(firstname, lastname, totalprice, Boolean.valueOf(depositpaid), checkin, checkout, additionalneeds);
        //System.out.println(bookingRequest.getBookingDates().getCheckin());
        request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON).body(bookingRequest);
    }

    @When("User has been booking room with given details")
    public void user_has_been_booking_room_with_given_details() {
        APIResources resources = APIResources.CreateBooking;
        response = request.when().post(resources.getResource());
    }

    @Then("Validate statuscode and other fields")
    public void validate_statuscode_and_other_fields() {
        System.out.println(response.asString());
        //System.out.println(response.getStatusCode());
        Assert.assertEquals(200, response.getStatusCode());
        BookingResponse bookingResponse = response.as(BookingResponse.class);
        Assert.assertTrue(bookingResponse.getBookingid() > 0);
        Assert.assertEquals(bookingResponse.getBooking().getFirstname(), bookingRequest.getFirstname());
        Assert.assertEquals(bookingResponse.getBooking().getLastname(), bookingRequest.getLastname());
        Assert.assertEquals(bookingResponse.getBooking().getTotalprice(), bookingRequest.getTotalprice());
        Assert.assertEquals(bookingResponse.getBooking().getBookingDates().getCheckin(), bookingRequest.getBookingDates().getCheckin());
        Assert.assertEquals(bookingResponse.getBooking().getBookingDates().getCheckout(), bookingRequest.getBookingDates().getCheckout());
        bookingId = bookingResponse.getBookingid();
    }

    @Given("User must register booking")
    public void user_must_register_booking() throws IOException{
       request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON).pathParams("bookingId",bookingId);
    }
    @When("Get details of booking by id")
    public void get_details_of_booking_by_id() {
        APIResources resources = APIResources.GetBookingById;
        response = request.when().get(resources.getResource()+"/{bookingId}");
    }
    @Then("Validate booking details")
    public void validate_booking_details() {
        System.out.println(response.asPrettyString());
        Assert.assertEquals(response.getStatusCode(), 200);
        BookingRequest bookingResponse = response.as(BookingRequest.class);
        Assert.assertEquals(bookingResponse.getFirstname(), bookingRequest.getFirstname());
        Assert.assertEquals(bookingResponse.getLastname(), bookingRequest.getLastname());
        Assert.assertEquals(bookingResponse.getTotalprice(), bookingRequest.getTotalprice());
        Assert.assertEquals(bookingResponse.getBookingDates().getCheckin(), bookingRequest.getBookingDates().getCheckin());
        Assert.assertEquals(bookingResponse.getBookingDates().getCheckout(), bookingRequest.getBookingDates().getCheckout());
    }

    @Given("User should not do booking")
    public void user_should_not_do_booking() throws IOException {
        request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON).pathParams("bookingId",12345);
    }

    @When("Get details of booking for invalid booking id")
    public void get_details_of_booking_for_invalid_booking_id() {
        APIResources resources = APIResources.GetBookingById;
        response = request.when().get(resources.getResource()+"/{bookingId}");
    }

    @Then("Validate statuscode as {int}")
    public void validate_statuscode_as(Integer statusCode) {
        Assert.assertEquals(Integer.valueOf(response.getStatusCode()), statusCode);
    }

    @Given("Update user details for booked room")
    public void update_user_details_for_booked_room() throws IOException, ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date checkOutDate = formatter.parse("2025-01-11");
        bookingRequest.getBookingDates().setCheckout(checkOutDate);
        bookingRequest.setAdditionalneeds("lunch");
        request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON).pathParams("bookingId",bookingId)
                  .body(bookingRequest).cookie("token", token);
    }

    @When("update user details checkout, additionalneeds")
    public void update_user_details_checkout_additionalneeds() {
        APIResources resources = APIResources.GetBookingById;
        response = request.when().put(resources.getResource()+"/{bookingId}");
    }

    @Then("validate details are updated properly")
    public void validate_details_are_updated_properly() {
        System.out.println(response.asPrettyString());
        Assert.assertEquals(response.getStatusCode(), 200);
        BookingRequest updateResponse = response.as(BookingRequest.class);
        Assert.assertEquals("First name matched", updateResponse.getFirstname(), bookingRequest.getFirstname());
        Assert.assertEquals("last name matched", updateResponse.getLastname(), bookingRequest.getLastname());
        Assert.assertEquals("Additional needs updated", updateResponse.getAdditionalneeds(), bookingRequest.getAdditionalneeds());
        Assert.assertEquals("checkout date updated", updateResponse.getBookingDates().getCheckout(), bookingRequest.getBookingDates().getCheckout());
    }

    @Given("Update partial user details for booked room")
    public void update_partial_user_details_for_booked_room() throws IOException {
        String update = "{\n" +
                "    \"totalprice\":2500\n" +
                "}";
        bookingRequest.setTotalprice(2500);
        request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON).cookie("token", token).pathParams("bookingId",bookingId).body(update);
    }

    @When("update deposit paid using partial update api")
    public void update_deposit_paid_using_partial_update_api() {
        APIResources resources = APIResources.GetBookingById;
        response = request.when().patch(resources.getResource()+"/{bookingId}");
    }

    @Then("Validate api call is succeed and depoist paid got updated")
    public void validate_api_call_is_succeed_and_depoist_paid_got_updated() {
        Assert.assertEquals(response.getStatusCode(), 200);
        BookingRequest updatedResponse = response.as(BookingRequest.class);
        Assert.assertEquals("depoist amount modified", updatedResponse.getTotalprice(), bookingRequest.getTotalprice());
    }

    @Given("User must be register booking")
    public void user_must_be_register_booking() throws IOException{
        request = given().log().all().baseUri(getProperty("baseURI")).contentType(ContentType.JSON).cookie("token", token).pathParams("bookingId",bookingId);
    }

    @When("User delete booking")
    public void user_delete_booking() {
        APIResources resources = APIResources.GetBookingById;
        response = request.when().delete(resources.getResource()+"/{bookingId}");
    }

    @Then("Validate api call is succeed")
    public void validate_api_call_is_succeed() {
        Assert.assertEquals(response.getStatusCode(), 201);
    }
}
