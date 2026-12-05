package gov.mcit.otp.common.masking;

/**
 * Masks recipients for logs, audit and API responses (FR-REQ-013 / FR-OBS-003).
 * Pure Java. Phone masking is exact for Afghan numbers (+93, 9 national digits); other countries use a
 * conservative fallback until the phone-number library arrives (D-07, M2).
 */
public final class Masking {

    private static final String MASKED = "[MASKED]";

    private Masking() {
    }

    /** "+93701234456" becomes "+93 70* *** 456". */
    public static String maskPhone(String e164) {
        if (e164 == null || e164.isBlank()) {
            return "";
        }
        String digits = e164.replaceAll("\\D", "");
        if (digits.length() == 11 && digits.startsWith("93")) {
            String national = digits.substring(2);
            return "+93 " + national.substring(0, 2) + "* *** " + national.substring(6);
        }
        if (digits.length() < 8) {
            return MASKED;
        }
        return "+" + "*".repeat(digits.length() - 3) + digits.substring(digits.length() - 3);
    }

    /** "user@example.af" becomes "u***@example.af". */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "";
        }
        int at = email.indexOf('@');
        if (at < 1 || at == email.length() - 1) {
            return MASKED;
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}
