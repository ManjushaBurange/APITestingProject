import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.testng.Assert;

import POJO.CreateOrderResponse;
import POJO.CreateProductResponse;
import POJO.GetOrderDetails;
import POJO.GetOrderResponse;
import POJO.Login;
import POJO.LoginResponse;
import POJO.OrderDetails;
import POJO.Orders;

public class EcomAPITest {

	public static void main(String[] args) {
		
		RequestSpecification request = new RequestSpecBuilder()
				.setBaseUri("https://rahulshettyacademy.com")
				.setContentType(ContentType.JSON).build();
		//Login 
		Login login=new Login();
		login.setUserEmail("omkarraut@gmail.com");
		login.setUserPassword("Omkar@123");
		
		RequestSpecification requestLogin = given().log().all().spec(request).body(login);
		
		  LoginResponse loginResponse = requestLogin.when().post("/api/ecom/auth/Login")
				.then().log().all().assertThat().statusCode(200).extract().response().as(LoginResponse.class);
		
		  //get Token and UserId from the response
		 String token = loginResponse.getToken();
		 String userId = loginResponse.getUserId();
		 System.out.println("Token: "+token +"\n userId: "+userId);
		 
		 //create product
		 RequestSpecification createProductBaseRequest = new RequestSpecBuilder()
					.setBaseUri("https://rahulshettyacademy.com").addHeader("Authorization", token).setContentType("multipart/form-data")
					.build();
		 
		 
		 RequestSpecification createProdReq = given().spec(createProductBaseRequest)
		 .param("productName", "qwerty").param("productAddedBy",userId)
		 .param("productCategory", "fashion")
		 .param("productSubCategory", "shirts")
		 .param("productPrice", 11500)
		 .param("productDescription", "Addias Originals")
		 .param("productFor", "Women")
		 .multiPart("productImage", new File("C:\\Users\\ranja\\Downloads\\image.jpeg"));
		 
		 CreateProductResponse createProd=  createProdReq.when().post("/api/ecom/product/add-product")
		 .then().log().all().assertThat()
		 .statusCode(201).extract().response()
		 .as(CreateProductResponse.class);
		
		 String productID = createProd.getProductId();
		 
		 //Create a order for added product
		 RequestSpecification createOrderBaseReq = new RequestSpecBuilder()
					.setBaseUri("https://rahulshettyacademy.com").addHeader("Authorization", token)
					.setContentType(ContentType.JSON).build();
		 
		 OrderDetails orderDetails = new OrderDetails();
		 orderDetails.setCountry("India");
		 orderDetails.setProductOrderedId(productID);
		 
		 List<OrderDetails> orderDeatilsList = new ArrayList<OrderDetails>();
		 orderDeatilsList.add(orderDetails);
		 
		 Orders orders=new Orders();
		 orders.setOrders(orderDeatilsList);
		 
		 RequestSpecification createOrderRequest =given().log().all().spec(createOrderBaseReq).body(orders);
		 
		 CreateOrderResponse  responseCreateOrder = 
				 createOrderRequest.when().post("/api/ecom/order/create-order")
				 .then().log().all()
				 .extract().response()
				 .as(CreateOrderResponse.class);
		 
		String order=  responseCreateOrder.getOrders().get(0);
		System.out.println("order: "+order);
		
		String productOrderId =responseCreateOrder.getProductOrderId().get(0);
		System.out.println("productOrderId: "+productOrderId);
		 
		String message =responseCreateOrder.getMessage();
		System.out.println("message: "+message);
		
		 
		 //Get order details
		 RequestSpecification getOrderBaseReq = new RequestSpecBuilder()
					.setBaseUri("https://rahulshettyacademy.com").addHeader("Authorization", token)
					.addQueryParam("id",order).build();
		 
		 RequestSpecification getOrderDetailsReq = given().log().all().spec(getOrderBaseReq);
		 
		 GetOrderResponse getOrderDetails = getOrderDetailsReq .when().get("/api/ecom/order/get-orders-details")
				 .then().log().all().extract().response().as(GetOrderResponse.class);
		 
		System.out.println(getOrderDetails.getMessage());
		System.out.println(getOrderDetails.getData().getOrderBy());
		 
		
		//Delete the created Product/added product
		RequestSpecification deleteCreatedProductBaseReq = new RequestSpecBuilder()
				.setBaseUri("https://rahulshettyacademy.com").addHeader("Authorization", token)
				.build();
	 
		RequestSpecification deleteCreatedProductReq = given().log().all().spec(deleteCreatedProductBaseReq).pathParam("productId",productID );
		 
		//String response = deleteCreatedProductReq.when().delete("/api/ecom/product/delete-product/"+productID+"").then().assertThat().statusCode(200).extract().asString();
		String response = deleteCreatedProductReq.when().delete("/api/ecom/product/delete-product/{productId}")
				.then().assertThat().statusCode(200).extract().asString();
		
		System.out.println("Deleted response"+ response);
		JsonPath js = new JsonPath(response);
		String message1 = js.getString("message");
		
		Assert.assertEquals(message1,"Product Deleted Successfully" );
		 
		
		//delete order by orderid
		
		String orderID = getOrderDetails.getData().get_id();
		 
		System.out.println("orderID: "+orderID);
		
		RequestSpecification deleteOrderByIdBaseReq  = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com")
				.addHeader("Authorization", token)
				.build();
		
		RequestSpecification deleteOrderByIdRequest = given().log().all().spec(deleteOrderByIdBaseReq).pathParam("orderId",orderID );
		
		String OrderDeletedResponse = deleteOrderByIdRequest.when().delete("/api/ecom/order/delete-order/{orderId}")
				.then().assertThat().statusCode(200).extract().asString();
		
		System.out.println("Deleted response"+ OrderDeletedResponse);
		JsonPath js1 = new JsonPath(OrderDeletedResponse);
		String messageRes = js1.getString("message");
		
		Assert.assertEquals(messageRes,"Orders Deleted Successfully" );
		
		
		
		
	}
}
