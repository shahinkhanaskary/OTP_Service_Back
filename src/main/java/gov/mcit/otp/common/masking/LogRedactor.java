package gov.mcit.otp.common.masking;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Safety net applied to every log line by the JSON layout (FR-OBS-003). It is NOT the primary control:
 * code, code hash, tokens, secrets and message bodies must never be passed to a logger at all.
 * The redactor catches mistakes: bearer tokens, JWTs, 64-hex hashes, key=value secrets, e-mail addresses and phone numbers.
 */
public final class LogRedactor {

    public static final String REDACTED = "[REDACTED]";

    private static final Pattern BEARER = Pattern.compile("(?i)\\bbearer\\s+[A-Za-z0-9._~+/=-]+");
    private static final Pattern JWT = Pattern.compile("\\beyJ[A-Za-z0-9_-]{5,}\\.[A-Za-z0-9_-]{5,}\\.[A-Za-z0-9_-]*");
    private static final Pattern HEX64 = Pattern.compile("(?<![0-9A-Fa-f])[0-9A-Fa-f]{64}(?![0-9A-Fa-f])");
    private static final Pattern KEY_VALUE = Pattern.compile(
            "(?i)\\b(code|otp|otp_code|code_hash|hash|secret|client_secret|password|passwd|pwd|token|access_token|refresh_token|"
                    + "authorization|api[_-]?key|pepper|message_body|body)([\"']?\\s*[:=]\\s*[\"']?)([^\\s,;\"'}\\]]+)");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile(
            "(?<![\\w.*-])\\+\\d[\\d\\s().-]{6,18}\\d(?!\\d)"
                    + "|(?<![\\w.*+-])93\\d{9}(?!\\w)"
                    + "|(?<![\\w.*+-])0?7\\d{8}(?!\\w)");

    private LogRedactor() {
    }

    public static String redact(String text) {
        if (text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }
        String out = BEARER.matcher(text).replaceAll("Bearer " + REDACTED);
        out = JWT.matcher(out).replaceAll(REDACTED);
        out = HEX64.matcher(out).replaceAll(REDACTED);
        out = KEY_VALUE.matcher(out).replaceAll(m -> Matcher.quoteReplacement(m.group(1) + m.group(2) + REDACTED));
        out = EMAIL.matcher(out).replaceAll(m -> Matcher.quoteReplacement(Masking.maskEmail(m.group())));
        out = PHONE.matcher(out).replaceAll(m -> Matcher.quoteReplacement(maskedPhoneFor(m.group())));
        return out;
    }

    private static String maskedPhoneFor(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 11 && digits.startsWith("93")) {
            return Masking.maskPhone("+" + digits);
        }
        if (digits.length() == 10 && digits.startsWith("07")) {
            return Masking.maskPhone("+93" + digits.substring(1));
        }
        if (digits.length() == 9 && digits.startsWith("7")) {
            return Masking.maskPhone("+93" + digits);
        }
        return REDACTED;
    }
}
