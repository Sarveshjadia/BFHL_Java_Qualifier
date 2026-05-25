package com.bfhl.qualifier.runner;

import com.bfhl.qualifier.service.BfhlIntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@org.springframework.context.annotation.Profile("!test")
@RequiredArgsConstructor
public class AppStartupRunner implements CommandLineRunner {

    private final BfhlIntegrationService integrationService;
    private final ApplicationContext context;

    @Override
    public void run(String... args) {
        log.info("AppStartupRunner triggered execution.");
        int exitCode = 0;
        try {
            integrationService.executeWorkflow();
            log.info("AppStartupRunner completed execution successfully.");
        } catch (Exception e) {
            log.error("AppStartupRunner caught an error: {}", e.getMessage(), e);
            exitCode = 1;
        } finally {
            log.info("Shutting down Spring Boot application context with exit code: {}", exitCode);
            final int finalExitCode = exitCode;
            SpringApplication.exit(context, () -> finalExitCode);
            // System.exit is called to ensure the JVM terminates when running as a console/CI-CD runner
            System.exit(finalExitCode);
        }
    }
}
