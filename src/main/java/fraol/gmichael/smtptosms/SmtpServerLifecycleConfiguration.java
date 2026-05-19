package fraol.gmichael.smtptosms;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.subethamail.smtp.server.SMTPServer;

import java.net.UnknownHostException;

@Configuration
public class SmtpServerLifecycleConfiguration {

    private final SpringMailHandlerFactory handlerFactory;
    private SMTPServer smtpServer;

    @Value("${smtp.port}")
    private int port;

    @Value("${smtp.bind-address}")
    private String bindAddress;

    public SmtpServerLifecycleConfiguration(SpringMailHandlerFactory handlerFactory) {
        this.handlerFactory = handlerFactory;
    }

    @PostConstruct
    public void startServer() throws UnknownHostException {

        this.smtpServer = SMTPServer
                .port(port)
                .bindAddress(java.net.InetAddress.getByName(bindAddress))
                .messageHandlerFactory(handlerFactory)
                .build();

        System.out.println("Starting Embedded SMTP Server on " + bindAddress + ":" + port);
        this.smtpServer.start();
    }

    @PreDestroy
    public void stopServer() {
        if (this.smtpServer != null && this.smtpServer.isRunning()) {
            System.out.println("Shutting down Embedded SMTP Server gracefully...");
            this.smtpServer.stop();
        }
    }
}
