# Contributing to Credit Bureau Platform

Thank you for your interest in contributing to the Credit Bureau Platform! This document outlines our development process, which follows **Spec-Driven Development (SDD)** methodology.

## Development Philosophy

We follow Spec-Driven Development (SDD), which means:

1. **Specifications First**: We write detailed specifications before implementing code
2. **Clear Requirements**: Requirements are documented in `specs/` directory before coding
3. **Predictable Implementation**: Developers implement against known requirements
4. **Traceability**: Every line of code can be traced back to a specification

Read more: [Course: Spec-Driven Development with Coding Agents](https://github.com/https-deeplearning-ai/sc-spec-driven-development-files)

## Project Structure

```
specs/
├── mission.md                    # Project mission and goals
├── tech-stack.md                # Technology decisions
├── roadmap.md                   # Implementation phases
└── 2026-04-DD-phase-name/       # Feature specifications
    ├── requirements.md           # Scope, decisions, assumptions
    ├── plan.md                   # Task groups (executable units)
    └── validation.md             # Success criteria, test cases
```

## Contributing Workflow

### Step 1: Choose a Feature/Phase

1. Check `specs/roadmap.md` for unchecked phases
2. Read the corresponding feature spec in `specs/YYYY-MM-DD-*/`
3. Understand the requirements, plan, and validation criteria

### Step 2: Create a Feature Branch

```bash
# Start from main
git checkout main
git pull origin main

# Create feature branch (use spec date and name)
git checkout -b phase-N-feature-name

# Example:
git checkout -b phase-1-customer-service
```

### Step 3: Implement Against Specification

1. **Read the specification**:
   - `requirements.md` - What and why
   - `plan.md` - How (task groups)
   - `validation.md` - Success criteria

2. **Follow the plan.md task groups**:
   - Implement tasks in order
   - Each task should be independently testable
   - Use clear commit messages

3. **Maintain code quality**:
   - Follow package structure: `com.credit.bureau.[service-name]`
   - Use consistent naming: `*Service`, `*Controller`, `*DTO`, `*Repository`
   - Include Javadoc for public methods
   - Add SLF4J logging with meaningful messages

### Step 4: Update Specifications if Needed

As you implement, you may discover:
- Ambiguities in requirements
- Technical constraints
- Better architectural approaches

**Update the specification to reflect actual decisions**:

1. Modify the relevant spec file
2. Document the rationale
3. Commit with message: "Update spec: describe change"

### Step 5: Write Tests

```java
// Unit tests
src/test/java/.../../../ServiceTest.java

// Integration tests (if complex)
src/test/java/.../../../ControllerIntegrationTest.java

// Test naming: describe what is tested
testCreateCustomerWithValidData()
testCreateCustomerWithInvalidEmail()
testFetchNonExistentCustomer()
```

### Step 6: Update Documentation

1. **Update API documentation**:
   - Add Swagger annotations to controllers
   - Update README.md if new endpoints

2. **Update architecture docs** (if structural changes):
   - Modify ARCHITECTURE.md if patterns change
   - Update SETUP.md if setup changes

3. **Update CHANGELOG.md**:
   - Add feature under current version
   - Document any breaking changes

### Step 7: Create Pull Request

```bash
# Commit your changes
git add .
git commit -m "Implement: phase-name - brief description"

# Push to remote
git push origin phase-N-feature-name

# Create PR on GitHub with:
# - Title: Phase N: Feature Name
# - Description: Link to spec, summary of changes
# - Reference issue: Closes #XXX (if applicable)
```

**PR Description Template**:
```markdown
## Phase
Phase X: [Feature Name]

## Specification
See: specs/YYYY-MM-DD-feature-name/

## Changes
- [ ] Task group 1 complete
- [ ] Task group 2 complete
- [ ] Tests added
- [ ] Documentation updated

## Testing
- Unit tests: ✓
- Integration tests: ✓
- Manual testing: ✓

## Related
Implements spec in specs/YYYY-MM-DD-*/
```

### Step 8: Review and Merge

1. **Code Review**:
   - Implement follows spec requirements
   - Code quality meets standards
   - Tests are comprehensive
   - Documentation is updated

2. **Merge to Main**:
   ```bash
   # After approval, squash and merge
   git checkout main
   git pull origin main
   git merge --squash phase-N-feature-name
   git commit -m "Merge: Phase N - Feature Name"
   git push origin main
   ```

3. **Update Roadmap**:
   - Mark phase as complete `[x]` in `specs/roadmap.md`
   - Update phase start date in next unchecked phase
   - Commit: "Update roadmap: mark Phase X complete"

## Coding Standards

### Package Structure
```
com.credit.bureau.[service-name]
├── controller/        # REST endpoints
├── service/          # Business logic
├── repository/       # Data access
├── entity/          # JPA entities
├── dto/             # Data transfer objects
├── client/          # Feign clients
├── exception/       # Custom exceptions
└── config/          # Configuration classes
```

### Naming Conventions
- Classes: `PascalCase` (e.g., `CustomerService`)
- Variables: `camelCase` (e.g., `customerId`)
- Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_LOAN_AMOUNT`)
- Packages: `lowercase` (e.g., `com.credit.bureau.customer`)

### Code Quality Guidelines

```java
// Use Lombok to reduce boilerplate
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    
    // Use meaningful logging
    public Customer register(CreateCustomerRequest request) {
        log.info("Registering customer with email: {}", request.getEmail());
        
        // Validate early
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new InvalidCustomerException("Email already exists");
        }
        
        // Build entity using builder pattern
        Customer customer = Customer.builder()
                .email(request.getEmail())
                .firstName(request.getFirstName())
                // ... more fields
                .build();
        
        Customer saved = customerRepository.save(customer);
        log.info("Customer registered with ID: {}", saved.getId());
        
        return saved;
    }
}

// Always use DTOs for API boundaries
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDTO {
    private Long id;
    private String email;
    @NotBlank(message = "First name is required")
    private String firstName;
    // ... more fields with validation
}
```

### Exception Handling

```java
// Use custom exceptions from commons
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNotFound(
            CustomerNotFoundException ex, WebRequest request) {
        log.error("Customer not found: {}", ex.getMessage());
        
        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .status(HttpStatus.NOT_FOUND.value())
                .error("Customer Not Found")
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
}
```

### Logging Levels

- **DEBUG**: Detailed diagnostic information (use in development)
- **INFO**: General informational messages (successful operations)
- **WARN**: Warning messages (recovery possible)
- **ERROR**: Error conditions (immediate attention needed)

```java
log.debug("Processing customer: {}", customerId);  // Detailed info
log.info("Customer registered successfully");        // Success
log.warn("Retry attempt {} for service call", retry); // Warning
log.error("Failed to save customer", exception);     // Error
```

## Testing Requirements

### Unit Tests
- Test business logic in isolation
- Mock external dependencies
- Use meaningful test names

```java
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    
    @Mock
    private CustomerRepository customerRepository;
    
    @InjectMocks
    private CustomerService customerService;
    
    @Test
    void testCreateCustomerWithValidData() {
        // Arrange
        CreateCustomerRequest request = CreateCustomerRequest.builder()
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                // ... more fields
                .build();
        
        Customer expected = Customer.builder()
                .id(1L)
                // ... more fields
                .build();
        
        when(customerRepository.save(any())).thenReturn(expected);
        
        // Act
        CustomerResponseDTO result = customerService.registerCustomer(request);
        
        // Assert
        assertEquals("test@example.com", result.getEmail());
        verify(customerRepository, times(1)).save(any());
    }
}
```

### Integration Tests
- Test service endpoints end-to-end
- Use TestRestTemplate or WebTestClient
- Use embedded database for isolation

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomerControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void testRegisterCustomerEndpoint() {
        CreateCustomerRequest request = CreateCustomerRequest.builder()
                // ... fields
                .build();
        
        ResponseEntity<ApiResponse<CustomerResponseDTO>> response =
                restTemplate.postForEntity("/api/v1/customers/register", request, 
                        new ParameterizedTypeReference<>(){});
        
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
    }
}
```

## Documentation

### Javadoc Comments
```java
/**
 * Registers a new customer with the system.
 *
 * @param requestDTO the customer registration request containing KYC details
 * @return the registered customer as a response DTO
 * @throws InvalidCustomerException if customer data is invalid or duplicate exists
 * @throws CreditScoreCalculationException if score calculation fails
 */
public CustomerResponseDTO registerCustomer(CreateCustomerRequestDTO requestDTO) {
    // ...
}
```

### Swagger Annotations
```java
@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customer Management", description = "APIs for customer registration and management")
public class CustomerController {
    
    @PostMapping("/register")
    @Operation(summary = "Register a new customer", 
               description = "Creates a new customer with KYC details")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> registerCustomer(
            @Valid @RequestBody CreateCustomerRequestDTO requestDTO) {
        // ...
    }
}
```

## Performance Considerations

- Use database indexes for frequently queried columns
- Batch operations when possible
- Use pagination for list endpoints
- Cache when appropriate (consider Redis for distributed cache)
- Use connection pooling (HikariCP)

```java
// Example: Paginated response
@GetMapping
public ResponseEntity<Page<CustomerResponseDTO>> getAllCustomers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "id") String sort) {
    
    Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
    Page<Customer> customers = customerRepository.findAll(pageable);
    
    Page<CustomerResponseDTO> response = customers
            .map(this::mapToResponseDTO);
    
    return ResponseEntity.ok(response);
}
```

## Dependency Management

- Only add dependencies that are necessary
- Use versions defined in parent pom.xml
- Document why each dependency is needed
- Keep dependencies up to date (security patches)

```xml
<!-- In commons/pom.xml, inherit from parent -->
<dependencyManagement>
    <!-- Handled by parent pom.xml -->
</dependencyManagement>

<dependencies>
    <!-- Use already-managed versions -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <!-- Version inherited from parent -->
    </dependency>
</dependencies>
```

## Monitoring & Observability

Every service must:
1. Expose metrics via `/actuator/prometheus`
2. Include health check at `/actuator/health`
3. Log important events with SLF4J
4. Track custom business metrics

```java
@Component
public class CustomerMetrics {
    
    private final AtomicInteger customersRegistered = new AtomicInteger(0);
    
    @Autowired
    public CustomerMetrics(MeterRegistry meterRegistry) {
        meterRegistry.gauge("customers.registered", customersRegistered);
    }
    
    public void recordCustomerRegistration() {
        customersRegistered.incrementAndGet();
    }
}
```

## Release Process

1. **Update Version**:
   - Update version in parent pom.xml
   - Update version in specs

2. **Update Changelog**:
   - Add new version header
   - List all features added

3. **Tag Release**:
   ```bash
   git tag -a v1.0.0 -m "Release version 1.0.0"
   git push origin v1.0.0
   ```

4. **Docker Build** (for release):
   ```bash
   docker build -t credit-bureau:1.0.0 .
   docker tag credit-bureau:1.0.0 credit-bureau:latest
   docker push credit-bureau:1.0.0
   ```

## Getting Help

- **Architecture Questions**: Check ARCHITECTURE.md
- **Setup Issues**: See SETUP.md
- **API Questions**: Review Swagger UI or README.md
- **Code Questions**: Check existing implementation patterns
- **Specification Clarification**: Review specs/YYYY-MM-DD-*/requirements.md

## Questions?

For detailed project information:
- Architecture: `ARCHITECTURE.md`
- Setup: `SETUP.md`
- API: `README.md` and Swagger UI
- Specifications: `specs/` directory

---

**Thank you for contributing to Credit Bureau Platform! 🙏**

Your work helps make this project better for everyone.

