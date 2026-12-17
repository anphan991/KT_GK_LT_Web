package lt_web.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lt_web.entity.User_24162004;
import lt_web.util.Constant_24162004;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor_24162004 implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        AuthInterceptor_24162004.transferSessionFlash(request);

        HttpSession session = request.getSession(false);
        User_24162004 user = session != null
                ? (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER)
                : null;
        if (user == null) {
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(Constant_24162004.SESSION_FLASH_WARNING,
                    "Vui lòng đăng nhập bằng tài khoản quản trị để truy cập khu vực Admin.");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return false;
        }
        return true;
    }
}
