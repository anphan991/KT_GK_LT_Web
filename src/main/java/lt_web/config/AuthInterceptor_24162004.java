package lt_web.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lt_web.entity.User_24162004;
import lt_web.util.Constant_24162004;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor_24162004 implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        transferSessionFlash(request);

        HttpSession session = request.getSession(false);
        User_24162004 user = session != null
                ? (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER)
                : null;
        if (user == null) {
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(Constant_24162004.SESSION_FLASH_WARNING,
                    "Vui lòng đăng nhập để truy cập chức năng Quản lý tài chính cá nhân.");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    public static void transferSessionFlash(HttpServletRequest request) {
        if (request == null || !"GET".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        moveKey(session, request, Constant_24162004.SESSION_FLASH_SUCCESS);
        moveKey(session, request, Constant_24162004.SESSION_FLASH_ERROR);
        moveKey(session, request, Constant_24162004.SESSION_FLASH_WARNING);
        moveKey(session, request, Constant_24162004.SESSION_FLASH_INFO);
    }

    private static void moveKey(HttpSession session, HttpServletRequest request, String key) {
        Object val = session.getAttribute(key);
        if (val != null) {
            request.setAttribute(key, val);
            session.removeAttribute(key);
        }
    }
}
