package fraol.gmichael.smtptosms;

import jakarta.mail.BodyPart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.springframework.stereotype.Component;
import org.subethamail.smtp.*;

import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.Properties;

@Component
public class SpringMailHandlerFactory implements MessageHandlerFactory {

    @Override
    public MessageHandler create(MessageContext ctx) {
        return new SmtpMessageHandler(ctx);
    }

    private record SmtpMessageHandler(MessageContext context) implements MessageHandler {

        @Override
        public void from(String from) {
            System.out.println("Processing MAIL FROM: " + from);
        }

        @Override
        public void recipient(String recipient) {
            System.out.println("Processing RCPT TO: " + recipient);
        }

        @Override
        public String data(InputStream data) throws IOException {
            System.out.println("Processing DATA stream via Jakarta Mail Parser...");

            try {
                Session session = Session.getDefaultInstance(new Properties());

                MimeMessage message = new MimeMessage(session, data);

                String subject = message.getSubject();
                System.out.println(" Extracted Subject: " + subject);

                String emailContent = getTextFromMessage(message);
                System.out.println(" Extracted Content: \n" + emailContent);

                return "Mail successfully parsed and received by Spring Boot";

            } catch (Exception e) {
                System.err.println("MIME structural parsing failed: " + e.getMessage());
                throw new IOException("Failed parsing raw mail MIME stream", e);
            }
        }

        private String getTextFromMessage(Part part) throws Exception {
            if (part.isMimeType("text/plain")) {
                return (String) part.getContent();
            } else if (part.isMimeType("text/html")) {
                return (String) part.getContent();
            } else if (part.isMimeType("multipart/*")) {
                MimeMultipart mimeMultipart = (MimeMultipart) part.getContent();
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < mimeMultipart.getCount(); i++) {
                    BodyPart bodyPart = mimeMultipart.getBodyPart(i);
                    result.append(getTextFromMessage(bodyPart));
                }
                return result.toString();
            }
            return "";
        }

        @Override
        public void done() {
            System.out.println("SMTP Transaction complete for client: " + context.getRemoteAddress());
        }
    }
}
