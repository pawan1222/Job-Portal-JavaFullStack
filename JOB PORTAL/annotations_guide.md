# Job Portal: Backend Annotations Dictionary

This guide explains all the Java annotations used across our microservices and what they do in 1-2 clear lines.

---

## Core Spring & Service Layer
| Annotation | Purpose |
| :--- | :--- |
| `@SpringBootApplication` | The main entry point that enables auto-configuration and component scanning. |
| `@Configuration` | Indicates that a class contains `@Bean` definitions for the Spring container. |
| `@Bean` | Used on methods to manually register a return object as a Spring-managed bean. |
| `@Service` | Marks a class as a "Service" where the business logic resides. |
| `@Repository` | Marks a class as a "Data Access Object" (DAO) for database operations. |
| `@Autowired` | Automatically injects a dependency (like a Service or Repository) into a class. |
| `@Value` | Injects values from `application.properties` or `.env` into a variable. |
| `@Slf4j` | (Lombok) Automatically provides a `log` object for printing messages to the console. |

---

## Web & API (REST)
| Annotation | Purpose |
| :--- | :--- |
| `@RestController` | Combines `@Controller` and `@ResponseBody` to create RESTful APIs. |
| `@RequestMapping` | Maps web requests to specific handler classes or methods (e.g., `/api/auth`). |
| `@GetMapping` | Handles HTTP GET requests (retrieving data). |
| `@PostMapping` | Handles HTTP POST requests (creating new data). |
| `@PutMapping` | Handles HTTP PUT requests (updating existing data). |
| `@DeleteMapping` | Handles HTTP DELETE requests (removing data). |
| `@RequestBody` | Converts the incoming JSON body into a Java object. |
| `@PathVariable` | Extracts values directly from the URL path (e.g., `/jobs/{id}`). |
| `@RequestParam` | Extracts values from URL query parameters (e.g., `?page=1`). |
| `@RequestHeader` | Extracts values from HTTP headers (e.g., `X-User-Id`). |

---

## OpenAPI / Swagger (Documentation)
| Annotation | Purpose |
| :--- | :--- |
| `@Tag` | Groups multiple API endpoints into a single named category (e.g., "Jobs"). |
| `@Operation` | Provides a summary and detailed description for a specific API endpoint. |
| `@ApiResponses` | A container for multiple `@ApiResponse` definitions. |
| `@ApiResponse` | Documents a specific HTTP response (e.g., "200 Success" or "404 Not Found"). |
| `@Content` | Describes the format and schema of the data returned by an API. |
| `@Schema` | Defines the specific Java class/model used in the API response. |

---

## Spring Data JPA (Database)
| Annotation | Purpose |
| :--- | :--- |
| `@Entity` | Marks a Java class as a MySQL table. |
| `@Table` | Specifies the exact name of the table in the database. |
| `@Id` | Marks a field as the Primary Key for the table. |
| `@GeneratedValue` | Defines how the Primary Key is generated (e.g., Auto Increment). |
| `@Column` | Maps a Java field to a specific database column and defines constraints (nullable, length). |
| `@Transactional` | Ensures that a method either completes fully or rolls back if an error occurs. |
| `@Enumerated` | Tells JPA to store an Enum as either a String or an Integer in the DB. |
| `@PrePersist` | A "hook" that runs automatically before a new record is saved (e.g., to set timestamps). |
| `@PreUpdate` | A "hook" that runs automatically before an existing record is updated. |
| `@JsonIgnore` | Prevents a sensitive field (like `password`) from being sent in JSON responses. |

---

## Lombok (Boilerplate Reduction)
| Annotation | Purpose |
| :--- | :--- |
| `@Data` | Generates Getters, Setters, toString, equals, and hashCode automatically. |
| `@Getter` / `@Setter` | Generates only Getters or only Setters for specific fields. |
| `@NoArgsConstructor` | Generates a constructor with zero arguments (required by JPA). |
| `@AllArgsConstructor` | Generates a constructor that accepts all fields as arguments. |
| `@Builder` | Implements the Builder pattern, allowing you to create objects like `User.builder().name("X").build()`. |
| `@RequiredArgsConstructor` | Generates a constructor for all `final` fields (used for Dependency Injection). |

---

## Validation (User Input)
| Annotation | Purpose |
| :--- | :--- |
| `@Valid` | Tells Spring to check the validation constraints on an object. |
| `@NotBlank` | Ensures a String is not null and has at least one character. |
| `@NotNull` | Ensures a field is not null (used for numbers or objects). |
| `@Email` | Validates that a String follows a proper email format. |
| `@Size` | Ensures a String or list stays within a specific character/item limit. |
| `@Min` / `@Max` | Sets numeric boundaries for Integer or Long fields. |
| `@Pattern` | Uses a Regular Expression (Regex) to validate strict formats (e.g., `@gmail.com`). |

---

## Microservices & Advanced
| Annotation | Purpose |
| :--- | :--- |
| `@EnableDiscoveryClient` | Registers the service with the Eureka Discovery Server. |
| `@RabbitListener` | Marks a method to "listen" for incoming messages from a RabbitMQ queue. |
| `@Cacheable` | Caches the result of a method in Redis to speed up future requests. |
| `@CacheEvict` | Clears the cache when data changes so the next request gets fresh data. |
| `@RestControllerAdvice` | A global catch-all for handling exceptions across all controllers. |
| `@ExceptionHandler` | Defines a specific method to handle an error (e.g., `JobNotFoundException`). |
| `@Component` | The most basic way to tell Spring: "Manage this class and make it available for injection." |

---

## Testing (JUnit & Mockito)
| Annotation | Purpose |
| :--- | :--- |
| `@Test` | Marks a method as a unit test that should be executed by the test runner. |
| `@ExtendWith` | Integrates third-party test tools (like Mockito) with JUnit 5. |
| `@SpringBootTest` | Loads the entire application context for a "real" integration test. |
| `@Mock` | Creates a "fake" object (a mock) to simulate an external service or repository. |
| `@InjectMocks` | Automatically injects your `@Mock` objects into the class you are testing. |

---

## Backend Dependency Guide
Below are the main libraries (dependencies) used in our `pom.xml` files and why they are included.

### 1. Spring Boot Starters
*   **`spring-boot-starter-web`**: The foundation for building REST APIs using Spring MVC.
*   **`spring-boot-starter-data-jpa`**: Connects Java classes to MySQL tables using Hibernate.
*   **`spring-boot-starter-security`**: Handles login, password encryption, and API protection.
*   **`spring-boot-starter-validation`**: Checks if user input (like emails or passwords) is valid.
*   **`spring-boot-starter-actuator`**: Provides the `/health` and `/prometheus` endpoints to monitor the app.
*   **`spring-boot-starter-test`**: All the tools needed to write unit and integration tests.

### 2. Microservice & Cloud
*   **`spring-cloud-starter-netflix-eureka-client`**: Tells the service to register its name and IP with the Eureka server.
*   **`spring-cloud-starter-openfeign`**: Allows one service to call another service like a simple Java method.
*   **`spring-cloud-starter-gateway`**: Used in the API Gateway to route external traffic to internal services.
*   **`spring-boot-starter-amqp`**: Connects the services to RabbitMQ for sending background messages (like emails).
*   **`spring-boot-starter-data-redis`**: Connects to the Redis container for fast data caching.

### 3. Monitoring (Observability)
*   **`micrometer-tracing-bridge-brave`**: Assigns a unique ID to every request so we can track it across services.
*   **`zipkin-reporter-brave`**: Sends that tracking data to the Zipkin dashboard.
*   **`micrometer-registry-prometheus`**: Formats our internal metrics so that Prometheus can "scrape" and understand them.

### 4. Utilities & Helpers
*   **`mysql-connector-j`**: The official driver that allows Java to talk to the MySQL database.
*   **`lombok`**: Automatically generates getters, setters, and constructors so we don't have to write them manually.
*   **`modelmapper`**: Converts data between internal Entities and external DTOs automatically.
*   **`jjwt-api` (Json Web Token)**: Used to generate the secure tokens users get when they login.
*   **`springdoc-openapi-ui`**: Generates the Swagger documentation we use to test APIs in the browser.
*   **`jacoco-maven-plugin`**: Tracks our test coverage percentage (currently set to 50% minimum).

