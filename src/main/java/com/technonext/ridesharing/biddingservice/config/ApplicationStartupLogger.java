package com.technonext.ridesharing.biddingservice.config;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Component
@Log4j2
public class ApplicationStartupLogger {

    @Autowired
    private Environment environment;

    @Value("${spring.application.name:user-service}")
    private String applicationName;

    @EventListener(ApplicationReadyEvent.class)
    public void logApplicationStartup() {
        try {
            String protocol = "http";
            if (environment.getProperty("server.ssl.key-store") != null) {
                protocol = "https";
            }

            String serverPort = environment.getProperty("server.port", "8090");
            String contextPath = environment.getProperty("server.servlet.context-path", "");
            String hostAddress = InetAddress.getLocalHost().getHostAddress();
            String[] activeProfiles = environment.getActiveProfiles();

            String startupMessage = """
                    
                    ----------------------------------------------------------
                    🚀 Application '{}' is running! Access URLs:
                    🏠 Local:      {}://localhost:{}{}
                    🌐 External:   {}://{}:{}{}
                    📋 Profile(s): {}
                    🔧 Config:     server.port={}, context-path={}
                    📅 Started at: {}
                    ----------------------------------------------------------""";

            log.info(startupMessage,
                applicationName,
                protocol, serverPort, contextPath,
                protocol, hostAddress, serverPort, contextPath,
                activeProfiles.length == 0 ? "default" : String.join(", ", activeProfiles),
                serverPort, contextPath.isEmpty() ? "/" : contextPath,
                java.time.LocalDateTime.now()
            );

            // Additional useful information
            log.info("💾 Java Version: {}", System.getProperty("java.version"));
            log.info("🔧 Spring Boot Version: {}", org.springframework.boot.SpringBootVersion.getVersion());
            log.info("📂 Working Directory: {}", System.getProperty("user.dir"));

        } catch (UnknownHostException e) {
            log.warn("⚠️  Could not determine host address", e);
        }
    }

}
