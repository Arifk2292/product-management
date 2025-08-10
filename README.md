# Product Management API

A Quarkus Reactive application for managing products with REST APIs for CRUD operations, stock availability checks, and sorting products by price. The application uses Hibernate Reactive with Panache for database operations and an in-memory H2 database for simplicity.

## Project Overview

This project demonstrates a reactive REST API built with Quarkus, featuring:
- **Product Entity**: Manages products with attributes: `id`, `name`, `description`, `price`, and `quantity`.
- **CRUD Operations**: Create, Read, Update, and Delete products.
- **Additional Features**: Check stock availability and retrieve products sorted by price.
- **Testing**: Comprehensive unit tests using Quarkus Test Framework and REST Assured.
- **Documentation**: OpenAPI/Swagger UI for API exploration.
- **Best Practices**: Input validation, error handling, logging, and DTO pattern.

## Prerequisites

- **Java**: 17 or later
- **Maven**: 3.8.1 or later
- **Quarkus CLI**: Optional, for easier project management
- **Postman**: For testing APIs manually
- **Git**: For cloning the repository
- **Docker**: Optional, for containerized deployment

## Setup Instructions

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/your-username/product-management.git
   cd product-management
   ```

2. **Install Dependencies**:
   Ensure all dependencies are resolved by running:
   ```bash
   mvn clean install
   ```

3. **Configure Environment**:
   The application uses an in-memory H2 database by default. Configuration is provided in `src/main/resources/application.properties`. No additional setup is required for the database.

## Running the Application

To run the application in development mode (with hot reload):

```bash
mvn quarkus:dev
```

- **Base URL**: `http://localhost:8080`
- **Swagger UI URL**: `http://localhost:8080/q/swagger-ui`

The Swagger UI provides interactive documentation for all API endpoints. Access it in your browser to explore and test the APIs.

## Running JUnit Test Cases
First build the project uisng below command

```bash
mvn clean install
```

The project includes comprehensive unit tests for all API endpoints using Quarkus Test Framework and REST Assured. To run the tests:

```bash
mvn test
```

### Test Details
- **Location**: `src/test/java/com/example/ProductResourceTest.java`
- **Coverage**: Tests cover:
  - Creating a product (valid and invalid inputs)
  - Retrieving all products and a specific product by ID
  - Updating a product (existing and non-existing IDs)
  - Deleting a product (existing and non-existing IDs)
  - Checking stock availability (sufficient and insufficient stock, invalid count)
  - Retrieving products sorted by price
- **Output**: Test results are displayed in the console, including pass/fail status and any errors.

To run tests with detailed output:
```bash
mvn test -Dquarkus.log.level=DEBUG
```

## Running the Application for Testing

To test the application manually:

1. **Start the Application**:
   ```bash
   mvn quarkus:dev
   ```

2. **Use Postman**:
   - Import the Postman collection from `src/main/resources/postman/ProductManagementAPI.postman_collection.json`.
   - Set the `baseUrl` variable in Postman to `http://localhost:8080`.
   - Execute the requests to test the APIs (see API Endpoints below).

3. **Use Swagger UI**:
   - Open `http://localhost:8080/q/swagger-ui` in your browser.
   - Use the interactive interface to send requests and view responses.

## API Endpoints

Below is a list of all available API endpoints:

| Method | Endpoint                            | Description                                      | Request Body / Query Params                     | Response                            |
|--------|-------------------------------------|--------------------------------------------------|------------------------------------------------|-------------------------------------|
| **POST**   | `/products`                       | Create a new product                             | JSON: `{ "name": "string", "description": "string", "price": number, "quantity": number }` | 201 Created, Product JSON           |
| **GET**    | `/products`                       | Retrieve all products                            | None                                           | 200 OK, Array of Product JSON      |
| **GET**    | `/products/{id}`                  | Retrieve a product by ID                         | Path: `id` (integer)                           | 200 OK, Product JSON or 404 Not Found |
| **PUT**    | `/products/{id}`                  | Update a product by ID                           | Path: `id` (integer), JSON: `{ "name": "string", "description": "string", "price": number, "quantity": number }` | 200 OK, Product JSON or 404 Not Found |
| **DELETE** | `/products/{id}`                  | Delete a product by ID                           | Path: `id` (integer)                           | 204 No Content or 404 Not Found    |
| **GET**    | `/products/{id}/stock`            | Check stock availability for a product           | Path: `id` (integer), Query: `count` (integer, default=1) | 200 OK, `{ "available": boolean, "availableQuantity": number }` or 404 Not Found |
| **GET**    | `/products/sortedByPrice`       | Retrieve all products sorted by price (ascending) | None                                           | 200 OK, Array of Product JSON      |

### Example Request/Response

**Create Product**:
```bash
POST http://localhost:8080/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "High-end laptop",
  "price": 999.99,
  "quantity": 10
}
```
*Response*: `201 Created`
```json
{
  "id": 1,
  "name": "Laptop",
  "description": "High-end laptop",
  "price": 999.99,
  "quantity": 10
}
```

**Check Stock**:
```bash
GET http://localhost:8080/products/1/stock?count=5
```
*Response*: `200 OK`
```json
{
  "available": true,
  "availableQuantity": 10
}
```

## Project Structure

```
product-management/
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── product
│   │   │           ├── entity
│   │   │           │   └── Product.java
│   │   │           ├── resource
│   │   │           │   └── ProductResource.java
│   │   │           └── dto
│   │   │               └── ProductDTO.java
│   │   │           └── model
│   │   │               └── StockResponse.java
│   │   ├── resources
│   │   │   ├── application.properties
│   │   │   └── postman
│   │   │       └── ProductManagementAPI.postman_collection.json
│   ├── test
│   │   ├── java
│   │   │   └── com
│   │   │       └── product
│   │   │           └── ProductResourceIT.java
│   │   │           └── ProductResourceTest.java
├── pom.xml
├── README.md
└── .gitignore
```

## Configuration Details

- **Database**: In-memory H2 database (`vertx-reactive:h2:mem:testdb;DB_CLOSE_DELAY=-1`).
- **Persistence**: Hibernate Reactive with Panache for reactive database operations.
- **Validation**: Jakarta Bean Validation for input validation (`@NotBlank`, `@NotNull`, `@Positive`, etc.).
- **Logging**: JBoss Logging for request tracking and debugging.
- **OpenAPI**: Auto-generated API documentation available via Swagger UI.

### application.properties
```properties
# Datasource configuration
quarkus.datasource.db-kind=h2
quarkus.datasource.username=sa
quarkus.datasource.password=
quarkus.datasource.reactive.url=vertx-reactive:h2:mem:testdb;DB_CLOSE_DELAY=-1

# Hibernate configuration
quarkus.hibernate-orm.datasource=<default>
quarkus.hibernate-orm.database.generation=create
quarkus.hibernate-orm.log.sql=true

# OpenAPI/Swagger configuration
quarkus.smallrye-openapi.info.title=Product Management API
quarkus.smallrye-openapi.info.version=1.0.0
quarkus.smallrye-openapi.info.description=REST API for managing products
quarkus.swagger-ui.always-include=true

# Logging
quarkus.log.level=INFO
```

## Additional Features

- **Input Validation**: Ensures robust data integrity with constraints on `name`, `description`, `price`, and `quantity`.
- **Error Handling**: Proper HTTP status codes (e.g., 400 for invalid input, 404 for not found).
- **Reactive Programming**: Uses Mutiny for non-blocking, reactive REST APIs.
- **DTO Pattern**: Separates API contract (`ProductDTO`) from the database model (`Product`).
- **Logging**: Logs all API requests for debugging and monitoring.
- **Swagger UI**: Interactive API documentation for easy exploration.

## Troubleshooting

- **Application Fails to Start**:
  - Ensure Java 17+ and Maven 3.8.1+ are installed.
  - Verify the `application.properties` file matches the provided configuration.
  - Check for missing dependencies in `pom.xml` (e.g., `quarkus-reactive-h2-client`).
  - Run `mvn clean install` to resolve dependency issues.
- **Tests Fail**:
  - Ensure the application is not running when executing `mvn test`.
  - Check the console output for specific test failures and enable debug logging (`quarkus.log.level=DEBUG`).
- **Database Issues**:
  - The H2 database is in-memory and resets on application restart.
  - Ensure `quarkus.datasource.reactive.url` is correctly configured.

## Deployment (Optional)

To package the application as a JAR:

```bash
mvn package
java -jar target/quarkus-app/quarkus-run.jar
```

To run as a Docker container:

```bash
mvn package -Dquarkus.container-image.build=true
docker run -p 8080:8080 quarkus/product-management
```

## Contributing

1. Fork the repository.
2. Create a feature branch (`git checkout -b feature/new-feature`).
3. Commit changes (`git commit -m "Add new feature"`).
4. Push to the branch (`git push origin feature/new-feature`).
5. Create a pull request.