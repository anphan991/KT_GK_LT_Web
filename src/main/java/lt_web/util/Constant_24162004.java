package lt_web.util;

import java.io.File;

public final class Constant_24162004 {

    private Constant_24162004() {
    }

    public static final String APP_NAME = "MyLedger";
    public static final String STUDENT_NAME = "Phan Khánh An";
    public static final String STUDENT_MSSV = "24162004";
    public static final String EXAM_CODE = "Đề số 02";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";

    public static final String SESSION_USER = "currentUser";
    public static final String SESSION_FLASH_SUCCESS = "flashSuccess";
    public static final String SESSION_FLASH_ERROR = "flashError";
    public static final String SESSION_FLASH_WARNING = "flashWarning";
    public static final String SESSION_FLASH_INFO = "flashInfo";

    public static final String FLOW_INCOME = "INCOME";
    public static final String FLOW_EXPENSE = "EXPENSE";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_OVERDUE = "OVERDUE";

    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_LOW = "LOW";

    public static final int CRUD_PAGE_SIZE = 6;

    public static final String DEFAULT_EVIDENCE_IMAGE = "uploads/evidence/evidence-default.svg";
    public static final String DEFAULT_AVATAR_IMAGE = "assets/images/avatar-default.svg";
    public static final long MAX_UPLOAD_BYTES = 5L * 1024L * 1024L;

    public static String getFallbackUploadRoot() {
        String configured = System.getProperty("bookstore2.upload.dir");
        if (configured != null && !configured.trim().isEmpty()) {
            return configured.trim();
        }
        return System.getProperty("user.home")
                + File.separator
                + "de02_finance_24162004_uploads";
    }
}
