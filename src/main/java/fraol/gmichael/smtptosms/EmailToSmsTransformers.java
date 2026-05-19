package fraol.gmichael.smtptosms;

import java.util.HashMap;
import java.util.Map;

public class EmailToSmsTransformers {

    public interface EmailToSmsTransformer {

        String transform(String subject, String content);
    }

    public static final Map<String, EmailToSmsTransformer> TRANSFORMERS = new HashMap<>();

    static {

        TRANSFORMERS.put("reset-password", new ResetPasswordTransformer());

        TRANSFORMERS.put("otp", new OtpTransformer());
    }

    public static EmailToSmsTransformer resolve(String subject) {

        String normalized = subject.toLowerCase();

        if (normalized.contains("reset") || normalized.contains("credential")) {

            return TRANSFORMERS.get("reset-password");
        }

        if (normalized.contains("otp") || normalized.contains("verification") || normalized.contains("code")) {

            return TRANSFORMERS.get("otp");
        }

        return null;
    }

    public static class ResetPasswordTransformer implements EmailToSmsTransformer {

        @Override
        public String transform(String subject, String content) {

            String url = UrlExtractor.extractFirstUrl(content);

            String shortUrl = UrlShortener.shorten(url);

            return """
                    MEDRAFA:
                    Password reset requested.
                    
                    Reset password:
                    %s
                    
                    Expires in 5 minutes.
                    Ignore if this wasn't you.
                    """.formatted(shortUrl).trim();
        }
    }

    public static class OtpTransformer implements EmailToSmsTransformer {

        @Override
        public String transform(String subject, String content) {

            String otp = OtpExtractor.extractOtp(content);

            return """
                    MEDRAFA:
                    Your verification code is:
                    
                    %s
                    
                    Expires in 5 minutes.
                    """.formatted(otp).trim();
        }
    }

    public static class UrlExtractor {

        public static String extractFirstUrl(String text) {

            if (text == null) {
                return null;
            }

            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(https?://\\S+)");

            java.util.regex.Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {

                return matcher.group(1).replace("\"", "").trim();
            }

            return null;
        }
    }

    public static class OtpExtractor {

        public static String extractOtp(String text) {

            if (text == null) {
                return "UNKNOWN";
            }

            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b\\d{4,8}\\b");

            java.util.regex.Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                return matcher.group();
            }

            return "UNKNOWN";
        }
    }


    public static class UrlShortener {

        public static String shorten(String originalUrl) {

            if (originalUrl == null || originalUrl.isBlank()) {

                return "URL_NOT_FOUND";
            }

            String id = java.util.UUID.randomUUID().toString().substring(0, 6);

            return "https://mrf.et/" + id;
        }
    }
}