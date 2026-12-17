package lt_web.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ValidationUtil_24162004 {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]{3,50}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s.-]{8,20}$");
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{2,60}$");

    private ValidationUtil_24162004() {
    }

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidUsername(String username) {
        String t = trim(username);
        return t != null && USERNAME_PATTERN.matcher(t).matches();
    }

    public static boolean isValidEmail(String email) {
        String t = trim(email);
        return t != null && t.length() <= 120 && EMAIL_PATTERN.matcher(t).matches();
    }

    public static boolean isValidFullname(String fullname) {
        String t = trim(fullname);
        return t != null && t.length() >= 2 && t.length() <= 100;
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) {
            return true;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6 && password.length() <= 50;
    }

    public static boolean isValidCode(String code) {
        String t = trim(code);
        return t != null && CODE_PATTERN.matcher(t).matches();
    }

    public static int parsePage(Integer rawPage) {
        return rawPage == null || rawPage < 1 ? 1 : rawPage;
    }

    public static LocalDate parseOptionalDate(String rawDate) {
        String t = trimToNull(rawDate);
        if (t == null) {
            return null;
        }
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static BigDecimal parseMoney(String rawAmount, String label, boolean allowZero) {
        String t = trimToNull(rawAmount);
        if (t == null) {
            throw new IllegalArgumentException(label + " không được để trống.");
        }
        try {
            String normalized = t.replace(",", "").replace(" ", "");
            if (normalized.matches("^\\d{1,3}(\\.\\d{3})+$")) {
                normalized = normalized.replace(".", "");
            }
            BigDecimal val = new BigDecimal(normalized);
            if (allowZero ? val.compareTo(BigDecimal.ZERO) < 0 : val.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        label + (allowZero ? " không được nhỏ hơn 0." : " phải lớn hơn 0."));
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " phải là số tiền hợp lệ.");
        }
    }

    public static String formatVnd(BigDecimal amount) {
        if (amount == null) {
            return "0 đ";
        }
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(amount) + " đ";
    }
}
