package com.example.demo.runner;

import com.example.demo.dto.WebHookRequest;
import com.example.demo.dto.WebhookResponce;
import com.example.demo.service.WebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartRunner implements CommandLineRunner {

    private final WebhookService webhookService;

    @Value("${app.name}")
    private String name;

    @Value("${app.regNo}")
    private String regNo;

    @Value("${app.email}")
    private String email;

    public StartRunner(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @Override
    public void run(String... args) {

        System.out.println("🚀 Application Started");

      
        WebHookRequest request =
                new WebHookRequest(name, regNo, email);

        WebhookResponce response =
                webhookService.generateWebhook(request);

        System.out.println("Webhook URL: " + response.getWebhook());
        System.out.println("Access Token: " + response.getAccessToken());
        
        String digitsOnly = regNo.replaceAll("\\D", ""); // REG12347 -> 12347

        int lastTwo = Integer.parseInt(
                digitsOnly.substring(Math.max(0, digitsOnly.length() - 2))
        );

        boolean isOdd = lastTwo % 2 != 0;

        System.out.println("Last two digits: " + lastTwo);
        System.out.println(isOdd ? "Question 1 (ODD)" : "Question 2 (EVEN)");

        String finalSql = """
        		SELECT
        		    d.DEPARTMENT_NAME,
        		    emp_salary.total_salary AS SALARY,
        		    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME,
        		    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE
        		FROM (
        		    SELECT
        		        e.EMP_ID,
        		        e.DEPARTMENT,
        		        SUM(p.AMOUNT) AS total_salary
        		    FROM EMPLOYEE e
        		    JOIN PAYMENTS p
        		        ON e.EMP_ID = p.EMP_ID
        		    WHERE DAY(p.PAYMENT_TIME) <> 1
        		    GROUP BY e.EMP_ID, e.DEPARTMENT
        		) emp_salary
        		JOIN EMPLOYEE e
        		    ON emp_salary.EMP_ID = e.EMP_ID
        		JOIN DEPARTMENT d
        		    ON emp_salary.DEPARTMENT = d.DEPARTMENT_ID
        		WHERE emp_salary.total_salary = (
        		    SELECT MAX(inner_salary.total_salary)
        		    FROM (
        		        SELECT
        		            e2.EMP_ID,
        		            e2.DEPARTMENT,
        		            SUM(p2.AMOUNT) AS total_salary
        		        FROM EMPLOYEE e2
        		        JOIN PAYMENTS p2
        		            ON e2.EMP_ID = p2.EMP_ID
        		        WHERE DAY(p2.PAYMENT_TIME) <> 1
        		        GROUP BY e2.EMP_ID, e2.DEPARTMENT
        		    ) inner_salary
        		    WHERE inner_salary.DEPARTMENT = emp_salary.DEPARTMENT
        		);
        		""";


       
        String submitResponse = webhookService.submitFinalQuery(
                response.getWebhook(),
                response.getAccessToken(),
                finalSql
        );

        System.out.println("Submit Response: " + submitResponse);
    }
}














