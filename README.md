# BFHL Java Qualifier Spring Boot Solution

This repository contains the complete, production-ready Spring Boot solution for the Bajaj Finserv Health (BFHL) Java Qualifier 1. 

## Workflow Description
On application startup, this application automatically executes the following steps:
1. **Webhook Generation:** Sends a `POST` request to `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA` with candidate details.
2. **Configuration Extraction:** Extracts the `webhook` URL and the JWT `accessToken` from the JSON response.
3. **Solution Submission:** Submits the resolved SQL query for Question 1 to the generated webhook URL, passing the access token directly in the `Authorization` header.
4. **Graceful Shutdown:** Logs the response status and body, closes the Spring Boot context, and exits the JVM with status code `0` (success) or `1` (error).

---

## Candidate Information
* **Name:** Sarvesh Jadia
* **Registration Number:** REG12347 (Ends in odd digit, selecting Question 1)
* **Email:** sarveshjadia0@gmail.com

---

## SQL Challenge - Question 1 (`docs/Acropolis-Q1.md`)

### Problem Statement
Find the highest salary that was credited to an employee, but only for transactions that were not made on the 1st day of any month. Along with the salary, extract the employee name (format: `<first name> <last name>`), age, and department.

### Output Format
1. **`SALARY`:** The highest salary credited not on the 1st day of the month.
2. **`NAME`:** The combined name as `FIRST_NAME LAST_NAME`.
3. **`AGE`:** The age of the employee who received that salary.
4. **`DEPARTMENT_NAME`:** The name of the department of the employee.

### Resolved SQL Query
```sql
SELECT 
    p.AMOUNT AS SALARY,
    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
    d.DEPARTMENT_NAME
FROM PAYMENTS p
JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
WHERE DAY(p.PAYMENT_TIME) != 1
ORDER BY p.AMOUNT DESC
LIMIT 1
```

---

## Project Structure
* **[`pom.xml`](pom.xml):** Configures Maven dependencies including Spring Boot Web, Spring Data JPA, Lombok, and H2 database.
* **[`application.properties`](src/main/resources/application.properties):** Externalizes candidate metadata, target endpoint, and the SQL query.
* **[`BfhlIntegrationService.java`](src/main/java/com/bfhl/qualifier/service/BfhlIntegrationService.java):** Contains the REST client integration using `RestTemplate`.
* **[`AppStartupRunner.java`](src/main/java/com/bfhl/qualifier/runner/AppStartupRunner.java):** A `CommandLineRunner` triggering the workflow and exiting the JVM cleanly on completion.
* **[`SqlQueryVerificationTest.java`](src/test/java/com/bfhl/qualifier/SqlQueryVerificationTest.java):** Sets up an in-memory H2 database, populates it with the exact test data from the PDF, and verifies that the SQL query outputs the correct row.
* **[`BfhlIntegrationServiceTest.java`](src/test/java/com/bfhl/qualifier/BfhlIntegrationServiceTest.java):** Mocks the remote servers using `MockRestServiceServer` to test successful HTTP handshakes and payload verification.

---

## How to Run

### Prerequisites
* Java 21 or higher
* Maven (or use the included Maven wrapper `mvnw`)

### Build and Test
To build the project and run all validation tests:
```bash
# Windows
.\mvnw.cmd clean package

# Linux/macOS
./mvnw clean package
```

### Run Executable JAR
To execute the application:
```bash
java -jar target/qualifier-1.0.0.jar
```
This triggers the startup runner, logs the request, and displays the success body:
```text
Solution submission response status: 200 OK
Solution submission response body: {"success":true,"message":"Webhook processed successfully"}
BFHL Java Qualifier workflow completed successfully!
```
