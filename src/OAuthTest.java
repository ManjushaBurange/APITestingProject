import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.testng.Assert;

import POJO.ApiCourses;
import POJO.GetCourses;
import POJO.MobileCourses;
import POJO.WebAutomationCourses;
import io.restassured.path.json.JsonPath;
public class OAuthTest {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String response = given()
		.formParams("client_id","692183103107-p0m7ent2hk7suguv4vq22hjcfhcr43pj.apps.googleusercontent.com")
		.formParams("client_secret","erZOWM9g3UtwNRj340YYaK_W")
		.formParam("grant_type","client_credentials")
		.formParams("scope","trust")
		.when()
		.log().all()
		.post("https://rahulshettyacademy.com/oauthapi/oauth2/resourceOwner/token")
		.then()
		.assertThat()
		.statusCode(200)
		.extract()
		.asString();
		
		System.out.println(response);
		
		JsonPath js =new JsonPath(response);
		String token = js.getString("access_token");
		System.out.println("Access_Token: "+token);
		
		
		GetCourses gc = given()
		.queryParam("access_token", token)
		.when()
		.log().all()
		.get("https://rahulshettyacademy.com/oauthapi/getCourseDetails")
		.as(GetCourses.class);    //deserialization converting byte stream into java object
		
		//get the linkedIn url from the json
		System.out.println(gc.getLinkedIn());
		//get the API course title and price of it
		System.out.println(gc.getCourses().getApi().get(1).getCourseTitle());
		System.out.println(gc.getCourses().getApi().get(1).getPrice());
		
		//get the course price for SoapUI Webservices testing in a dynamic way
		List<ApiCourses> apiCourses = gc.getCourses().getApi();
		
		for(int i=0; i<apiCourses.size();i++) {
			if(apiCourses.get(i).getCourseTitle().equalsIgnoreCase("SoapUI Webservices testing")) {
				System.out.println(apiCourses.get(i).getPrice());
			}
		}
		
		//get the course price for Selenium Webdriver Java in a dynamic way
		List<WebAutomationCourses> webAutomationCourses= gc.getCourses().getWebAutomation();
		for(int i=0; i< webAutomationCourses.size();i++) {
			
			if(webAutomationCourses.get(i).getCourseTitle().equalsIgnoreCase("Selenium Webdriver Java")) {
				System.out.println(webAutomationCourses.get(i).getPrice());
			}
		}
		
		//get the course price for Appium-Mobile Automation using Java in a dynamic way
		List<MobileCourses> mobileCourses= gc.getCourses().getMobile();
		
		for(int i=0;i<mobileCourses.size();i++) {
			if(mobileCourses.get(i).getCourseTitle().equalsIgnoreCase("Appium-Mobile Automation using Java")) {
			System.out.println(mobileCourses.get(i).getPrice());			
			}
		
		}
		
		//get the list of webAutomation courses title  
		List<WebAutomationCourses> webAutomationCourseTitles= gc.getCourses().getWebAutomation();
		
		for(int i=0;i<webAutomationCourseTitles.size();i++) {
			
			System.out.println(webAutomationCourseTitles.get(i).getCourseTitle());
		}
		
		
		//get the list of API courses title  
		List<ApiCourses> apiCourseTitle= gc.getCourses().getApi();
		for(int i=0;i<apiCourseTitle.size();i++) {
			System.out.println(apiCourseTitle.get(i).getCourseTitle());
		}
	
	
		//get the list of Mobile courses title  
	
		List<MobileCourses> mobileCourse= gc.getCourses().getMobile();
		
		for(int i=0;i<mobileCourse.size();i++) 
		{
		 System.out.println(mobileCourse.get(i).getCourseTitle());
		}
	
		//****************compare the actual and expected list of WebAutomation courses****************
		String[] courses = {"Selenium Webdriver Java","Cypress","Protractor"};   //declare a array with course name
		List<String> expectedResults =  Arrays.asList(courses);         //make a courses Array as a list with the help of Arrays.asList() because 
		
		ArrayList<String> actaulResult=new  ArrayList<String>();  //create a arrayList to collect all the acutal courses 
		
		List<WebAutomationCourses> w = gc.getCourses().getWebAutomation();  
		
		for(int j=0;j<w.size();j++) {
			actaulResult.add(w.get(j).getCourseTitle());				//add the courses to the arrayList actualResult 
		}
		
		Assert.assertTrue(expectedResults.equals(actaulResult));
	/*
	 *Why i have used the lists to compare the actual and expected results???. 
	 *Anwer:
	 	1. Easy Comparison
	In Java, arrays (String[]) don’t override equals().
	If you do:
	
	String[] arr1 = {"A", "B"}; 
	String[] arr2 = {"A", "B"};
	System.out.println(arr1.equals(arr2)); // false 
	
	It will compare references, not the contents.
	But for lists, the equals() method is overridden to compare contents (order + values).
	
	List<String> list1 = Arrays.asList("A", "B");
	List<String> list2 = Arrays.asList("A", "B");
	System.out.println(list1.equals(list2)); // true
	
	That’s why you converted the array into a list using Arrays.asList().
	
	2. Flexibility
	Lists (especially ArrayList) allow dynamic size, whereas arrays have fixed length.
	While collecting actual results (actaulResult.add(...)), you don’t know how many courses will come, so an ArrayList is more suitable.
	
	3. Readability in Assertions
	Assert.assertTrue(expectedResults.equals(actaulResult)); is very clean.
	No need for loops or manual element-by-element comparison.
	
	✅ In short:
	You used lists because they provide content-based equality check, dynamic handling of data, and make the assertion straightforward.
		 */
	
	}
 
}