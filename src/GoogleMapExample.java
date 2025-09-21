import io.restassured.RestAssured;
import static io.restassured.RestAssured.*;

import java.util.ArrayList;
import java.util.List;

import POJO.Location;
import POJO.PlaceDetails;
public class GoogleMapExample {

	public static void main(String[] args) {
		//seialiaztion example test case
		PlaceDetails placeDetails = new PlaceDetails();
		placeDetails.setAccuracy(50);
		placeDetails.setAddress("29, side layout, cohen 09");
		placeDetails.setLanguage("French-IN");
		placeDetails.setName("Rahul Shetty");
		placeDetails.setWebsite("https://rahulshettyacademy.com");
		placeDetails.setPhone_number("(+91) 983 893 3937");
		
		List<String> myList = new ArrayList<String>(); 
		myList.add("shoe park");
		myList.add("shop");
		placeDetails.setTypes(myList); 
		 
		Location l = new Location();
		l.setLat(-38.383494);
		l.setLng(33.427362);
		placeDetails.setLocation(l);
	
		RestAssured.baseURI="https://rahulshettyacademy.com";
		
		String response = given().log().all()
		.queryParam("key", "qaclick123").body(placeDetails)
		.when()
		.post("/maps/api/place/add/json")
		.then()
		.assertThat()
		.statusCode(200)
		.extract().response()
		.asString();
		System.out.println("Response:" +response);
		
	}}