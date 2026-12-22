package com.revature.utility;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.TimeUnit;

/** Starts, waits for, and stops the bundled Planetarium application. */
public final class ApplicationLifecycle {
    private static final String BASE_URL = "http://localhost:8080";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static Process appProcess;

    private ApplicationLifecycle() {
    }

    public static void start() {
        try {
            ProcessBuilder process = new ProcessBuilder("java", "-jar", "application/Planetarium.jar");
            process.environment().put("ENVIRONMENT", "test");
            process.inheritIO();
            appProcess = process.start();
        } catch (IOException e) {
            throw new RuntimeException("Error starting application. " + e.getMessage());
        }
    }

    public static void waitUntilReady() {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL)).GET().build();
        long timeout = System.currentTimeMillis() + 30_000;
        while (System.currentTimeMillis() < timeout) {
            if (appProcess == null || !appProcess.isAlive()) {
                throw new RuntimeException("Application process terminated unexpectedly.");
            }
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() < 500) {
                    return;
                }
            } catch (IOException e) {
                // Server isn't ready yet, trying again
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for application startup.", e);
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for application startup.", e);
            }
        }
        throw new RuntimeException("Application failed to start within 30 seconds");
    }

    public static void stop() {
        if (appProcess == null) {
            return;
        }
        if (appProcess.isAlive()) {
            appProcess.destroy(); // stops the app

            try {
                if (!appProcess.waitFor(5, TimeUnit.SECONDS)) { // if app takes over 5 seconds to gracefully stop
                    appProcess.destroyForcibly(); // stop it forcibly
                }
            } catch (InterruptedException e) { // if the waiting process is interrupted
                appProcess.destroyForcibly(); // stop it forcibly
                Thread.currentThread().interrupt(); // end the thread
            }
        }
        appProcess = null;
    }
}
