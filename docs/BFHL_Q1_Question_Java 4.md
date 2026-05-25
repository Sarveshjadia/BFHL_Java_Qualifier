## **Bajaj Finserv Health** _**|**_ **Qualifier 1** _**|**_ **JAVA Duration: 1 Hour** 

## **Task Overview** 

Build a Spring Boot app that: 

- On startup, sends a POST request to generate a webhook. 

- Based on the response, solves a SQL problem and stores the result. 

- Sends the solution (a final SQL query) to the returned webhook URL using a JWT token. 

## **Step-by-Step Instructions** 

1. On app startup, send this POST request: 

```
POSThttps :// bfhldevapigw.healthrx.co.in/hiring/ generateWebhook /JAVA
Body:
{
"name ":"JohnDoe",
"regNo ":"REG12347",
"email ":"john@example.com"
}
```

2. You will receive: 

- A ‘webhook‘ URL to submit your answer. 

- An ‘accessToken‘ to use as JWT in the Authorization header. 

3. The question is assigned based on the **last two digits of your regNo** : 

- **Odd** → [Question 1] 

https://drive.google.com/file/d/1q8F8g0EpyNzd5BWk-voe5CKbsxoskJWY/view?usp=sharing 

- **Even** → [Question 2] 

https://drive.google.com/file/d/1 _P O_ 1 _ZvmDqAZJv_ 77 _XRY sV ben_ 11 _Wp_ 2 _HV b/view_ ? _usp_ = _sharing_ 

4. Submit your solution (the final SQL query) as: 

```
POSThttps :// bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA
```

```
Headers:
Authorization:<accessToken >
Content -Type:application/json
Body:
{
"finalQuery ":" YOUR_SQL_QUERY_HERE "
}
```

1 

## **Requirements** 

- Use ‘RestTemplate‘ or ‘WebClient‘ with Spring Boot. 

- No controller/endpoint should trigger the flow 

- Use JWT in the Authorization header for the second API 

## **Submission Checklist** 

- Submit your work here: `https://forms.office.com/r/QyfTH4qpHQ` Include: 

   - Include the public GitHub repo with: 

      - Code 

      - Final JAR output 

      - RAW downloadable GitHub link to the JAR 

   - Public JAR file link (downloadable) 

Format: 

- GitHub: `https://github.com/your-username/your-repo.git` 

## **Good Luck!** 

2 

