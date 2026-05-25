package com.bfhl.qualifier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class SqlQueryVerificationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${bfhl.sql-query}")
    private String sqlQuery;

    @BeforeEach
    public void setUp() {
        // Drop existing tables
        jdbcTemplate.execute("DROP TABLE IF EXISTS PAYMENTS");
        jdbcTemplate.execute("DROP TABLE IF EXISTS EMPLOYEE");
        jdbcTemplate.execute("DROP TABLE IF EXISTS DEPARTMENT");

        // Create tables
        jdbcTemplate.execute("CREATE TABLE DEPARTMENT (" +
                "DEPARTMENT_ID INT PRIMARY KEY, " +
                "DEPARTMENT_NAME VARCHAR(50)" +
                ")");

        jdbcTemplate.execute("CREATE TABLE EMPLOYEE (" +
                "EMP_ID INT PRIMARY KEY, " +
                "FIRST_NAME VARCHAR(50), " +
                "LAST_NAME VARCHAR(50), " +
                "DOB DATE, " +
                "GENDER VARCHAR(10), " +
                "DEPARTMENT INT, " +
                "FOREIGN KEY (DEPARTMENT) REFERENCES DEPARTMENT(DEPARTMENT_ID)" +
                ")");

        jdbcTemplate.execute("CREATE TABLE PAYMENTS (" +
                "PAYMENT_ID INT PRIMARY KEY, " +
                "EMP_ID INT, " +
                "AMOUNT DECIMAL(15, 2), " +
                "PAYMENT_TIME TIMESTAMP, " +
                "FOREIGN KEY (EMP_ID) REFERENCES EMPLOYEE(EMP_ID)" +
                ")");

        // Insert Department data
        jdbcTemplate.execute("INSERT INTO DEPARTMENT VALUES (1, 'HR')");
        jdbcTemplate.execute("INSERT INTO DEPARTMENT VALUES (2, 'Finance')");
        jdbcTemplate.execute("INSERT INTO DEPARTMENT VALUES (3, 'Engineering')");
        jdbcTemplate.execute("INSERT INTO DEPARTMENT VALUES (4, 'Sales')");
        jdbcTemplate.execute("INSERT INTO DEPARTMENT VALUES (5, 'Marketing')");
        jdbcTemplate.execute("INSERT INTO DEPARTMENT VALUES (6, 'IT')");

        // Insert Employee data
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (1, 'John', 'Williams', '1980-05-15', 'Male', 3)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (2, 'Sarah', 'Johnson', '1990-07-20', 'Female', 2)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (3, 'Michael', 'Smith', '1985-02-10', 'Male', 3)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (4, 'Emily', 'Brown', '1992-11-30', 'Female', 4)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (5, 'David', 'Jones', '1988-09-05', 'Male', 5)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (6, 'Olivia', 'Davis', '1995-04-12', 'Female', 1)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (7, 'James', 'Wilson', '1983-03-25', 'Male', 6)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (8, 'Sophia', 'Anderson', '1991-08-17', 'Female', 4)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (9, 'Liam', 'Miller', '1979-12-01', 'Male', 1)");
        jdbcTemplate.execute("INSERT INTO EMPLOYEE VALUES (10, 'Emma', 'Taylor', '1993-06-28', 'Female', 5)");

        // Insert Payments data
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (1, 2, 65784.00, '2025-01-01 13:44:12.824')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (2, 4, 62736.00, '2025-01-06 18:36:37.892')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (3, 1, 69437.00, '2025-01-01 10:19:21.563')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (4, 3, 67183.00, '2025-01-02 17:21:57.341')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (5, 2, 66273.00, '2025-02-01 11:49:15.764')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (6, 5, 71475.00, '2025-01-01 07:24:14.453')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (7, 1, 70837.00, '2025-02-03 19:11:31.553')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (8, 6, 69628.00, '2025-01-02 10:41:15.113')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (9, 4, 71876.00, '2025-02-01 12:16:47.807')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (10, 3, 70098.00, '2025-02-03 10:11:17.341')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (11, 6, 67827.00, '2025-02-02 19:21:27.753')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (12, 5, 69871.00, '2025-02-05 17:54:17.453')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (13, 2, 72984.00, '2025-03-05 09:37:35.974')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (14, 1, 67982.00, '2025-03-01 06:09:51.983')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (15, 6, 70198.00, '2025-03-02 10:34:35.753')");
        jdbcTemplate.execute("INSERT INTO PAYMENTS VALUES (16, 4, 74998.00, '2025-03-02 09:27:26.162')");
    }

    @Test
    public void testSqlQueryExecution() {
        assertNotNull(sqlQuery, "SQL Query must be configured in application.properties");

        // Execute query on the H2 database containing the test data
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sqlQuery);

        assertFalse(results.isEmpty(), "Query should return exactly 1 record");
        assertEquals(1, results.size(), "Query should return exactly 1 record due to LIMIT 1");

        Map<String, Object> record = results.get(0);

        // SALARY must be the highest amount (74998.00)
        Number salaryVal = (Number) record.get("SALARY");
        assertNotNull(salaryVal);
        assertEquals(74998.00, salaryVal.doubleValue(), 0.001);

        // NAME must be concatenated correctly
        String nameVal = (String) record.get("NAME");
        assertEquals("Emily Brown", nameVal);

        // DEPARTMENT_NAME must match the department name
        String deptNameVal = (String) record.get("DEPARTMENT_NAME");
        assertEquals("Sales", deptNameVal);

        // AGE must be calculated correctly from DOB 1992-11-30
        Number ageVal = (Number) record.get("AGE");
        assertNotNull(ageVal);
        int expectedAge = java.time.LocalDate.now().getYear() - 1992;
        int age = ageVal.intValue();
        assertTrue(age == expectedAge || age == expectedAge - 1, "Calculated age should match birth year diff");
    }
}
