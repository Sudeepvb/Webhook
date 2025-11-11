# JAR File Click Here: 
### https://github.com/Sudeepvb/Webhook/releases/download/v1.0/webhook-0.0.1-SNAPSHOT.jar



# Webhook SQL Challenge - Spring Boot

## Overview
A Spring Boot app that:
1. Sends a POST request to generate a webhook and JWT token.
2. Uses the token to send the final SQL query as a JSON payload.
3. Runs automatically on startup — no controllers used.

##  Problem Statement
The SQL problem is to find, for each employee, how many employees in the same department are younger than them.

### Final SQL Query:
```sql
SELECT 
    e1.EMP_ID,
    e1.FIRST_NAME,
    e1.LAST_NAME,
    d.DEPARTMENT_NAME,
    COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
FROM EMPLOYEE e1
JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
LEFT JOIN EMPLOYEE e2 
    ON e1.DEPARTMENT = e2.DEPARTMENT 
    AND e2.DOB > e1.DOB
GROUP BY 
    e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
ORDER BY e1.EMP_ID DESC;