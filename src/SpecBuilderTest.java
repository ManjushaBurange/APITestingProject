import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.*;

import java.util.ArrayList;
import java.util.List;

import POJO.Location;
import POJO.PlaceDetails;
public class SpecBuilderTest {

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
	
		
		
		RequestSpecification specRequest = new RequestSpecBuilder()
				.setBaseUri("https://rahulshettyacademy.com")
				.addQueryParam("key", "qaclick123")
				.setContentType(ContentType.JSON)
				.build();
		
		ResponseSpecification specResponse  =new ResponseSpecBuilder()
				.expectStatusCode(200)
				.expectContentType(ContentType.JSON)
				.build();
		
		RequestSpecification request = given().spec(specRequest).body(placeDetails);
		
		Response response = request.when().post("/maps/api/place/add/json")
		
		.then().spec(specResponse).extract().response();
		
		
		String response1 = response.asString();
		System.out.println("response:"+response1);
		
		
		
	}}