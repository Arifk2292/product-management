package com.product;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import com.product.dto.ProductDTO;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
public class ProductResourceTest {

    @Test
    public void testCreateProduct() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Laptop");
        productDTO.setDescription("High-end laptop");
        productDTO.setPrice(999.99);
        productDTO.setQuantity(10);

        given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .when()
                .post("/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Laptop"))
                .body("id", notNullValue());
    }

    @Test
    public void testCreateProductInvalid() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName(""); // Invalid name
        productDTO.setDescription("Invalid product");
        productDTO.setPrice(-10.0); // Invalid price
        productDTO.setQuantity(-5); // Invalid quantity

        given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .when()
                .post("/products")
                .then()
                .statusCode(400);
    }

    @Test
    public void testGetAllProducts() {
        // Create a product first
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Phone");
        productDTO.setDescription("Smartphone");
        productDTO.setPrice(499.99);
        productDTO.setQuantity(20);

        given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products");

        given()
                .when()
                .get("/products")
                .then()
                .statusCode(200)
                .body("", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    public void testGetProductById() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Tablet");
        productDTO.setDescription("Portable tablet");
        productDTO.setPrice(299.99);
        productDTO.setQuantity(15);

        int id = given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products")
                .then()
                //.extract().path("id");
                .extract().jsonPath().getInt("id");

        given()
                .when()
                .get("/products/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Tablet"));
    }

    @Test
    public void testGetProductByIdNotFound() {
        given()
                .when()
                .get("/products/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testUpdateProduct() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Camera");
        productDTO.setDescription("Digital camera");
        productDTO.setPrice(199.99);
        productDTO.setQuantity(5);

        int id = given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products")
                .then()
                //.extract().path("id");
                .extract().jsonPath().getInt("id");


        productDTO.setPrice(249.99);
        given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .when()
                .put("/products/" + id)
                .then()
                .statusCode(200)
                .body("price", equalTo(249.99f));
    }

    @Test
    public void testUpdateProductNotFound() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Invalid");
        productDTO.setDescription("Invalid product");
        productDTO.setPrice(100.0);
        productDTO.setQuantity(10);

        given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .when()
                .put("/products/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteProduct() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Headphones");
        productDTO.setDescription("Wireless headphones");
        productDTO.setPrice(89.99);
        productDTO.setQuantity(25);

        int id = given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products")
                .then()
                //.extract().path("id");
                .extract().jsonPath().getInt("id");

        given()
                .when()
                .delete("/products/" + id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/products/" + id)
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteProductNotFound() {
        given()
                .when()
                .delete("/products/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCheckStock() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Mouse");
        productDTO.setDescription("Wireless mouse");
        productDTO.setPrice(29.99);
        productDTO.setQuantity(10);

        int id = given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products")
                .then()
               // .extract().path("id");
        .extract().jsonPath().getInt("id");

        given()
                .queryParam("count", 5)
                .when()
                .get("/products/" + id + "/stock")
                .then()
                .statusCode(200)
                .body("available", equalTo(true))
                .body("availableQuantity", equalTo(10));
    }

    @Test
    public void testCheckStockNotAvailable() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Keyboard");
        productDTO.setDescription("Mechanical keyboard");
        productDTO.setPrice(79.99);
        productDTO.setQuantity(3);

        int id = given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products")
                .then()
                //.extract().path("id");
                .extract().jsonPath().getInt("id");

        given()
                .queryParam("count", 5)
                .when()
                .get("/products/" + id + "/stock")
                .then()
                .statusCode(200)
                .body("available", equalTo(false))
                .body("availableQuantity", equalTo(3));
    }

    @Test
    public void testCheckStockInvalidCount() {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Monitor");
        productDTO.setDescription("4K monitor");
        productDTO.setPrice(399.99);
        productDTO.setQuantity(7);

        int id = given()
                .contentType(ContentType.JSON)
                .body(productDTO)
                .post("/products")
                .then()
                //.extract().path("id");
                .extract().jsonPath().getInt("id");

        given()
                .queryParam("count", -1)
                .when()
                .get("/products/" + id + "/stock")
                .then()
                .statusCode(400);
    }

    @Test
    public void testGetProductsSortedByPrice() {
        ProductDTO product1 = new ProductDTO();
        product1.setName("Cheap Item");
        product1.setDescription("Low cost item");
        product1.setPrice(29.99);
        product1.setQuantity(50);

        ProductDTO product2 = new ProductDTO();
        product2.setName("Expensive Item");
        product2.setDescription("High cost item");
        product2.setPrice(19.99);
        product2.setQuantity(30);

        given().contentType(ContentType.JSON).body(product1).post("/products");
        given().contentType(ContentType.JSON).body(product2).post("/products");

        given()
                .when()
                .get("/products/sortedByPrice")
                .then()
                .statusCode(200)
                .body("[0].price", equalTo(19.99f))
                .body("[1].price", equalTo(29.99f));
    }
}