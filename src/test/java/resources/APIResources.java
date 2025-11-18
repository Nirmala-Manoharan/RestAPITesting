package resources;

public enum APIResources {
    Auth("/auth"),
    CreateBooking("/booking"),
    GetBookingById("/booking");

    private String resource;

    APIResources(String resource){
        this.resource = resource;
    }

    public String getResource(){
        return this.resource;
    }
}
