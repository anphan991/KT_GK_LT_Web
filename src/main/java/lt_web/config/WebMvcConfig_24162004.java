package lt_web.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lt_web.util.EvidenceStorage_24162004;
import org.sitemesh.config.ConfigurableSiteMeshFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.EnumSet;

@Configuration
public class WebMvcConfig_24162004 implements WebMvcConfigurer {

    private final AuthInterceptor_24162004 authInterceptor;
    private final AdminInterceptor_24162004 adminInterceptor;
    private final EvidenceStorage_24162004 evidenceStorage;

    public WebMvcConfig_24162004(AuthInterceptor_24162004 authInterceptor,
                                 AdminInterceptor_24162004 adminInterceptor,
                                 EvidenceStorage_24162004 evidenceStorage) {
        this.authInterceptor = authInterceptor;
        this.adminInterceptor = adminInterceptor;
        this.evidenceStorage = evidenceStorage;
    }

    @Bean
    public FilterRegistrationBean<ConfigurableSiteMeshFilter> siteMeshFilter_24162004() {
        FilterRegistrationBean<ConfigurableSiteMeshFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new ConfigurableSiteMeshFilter());
        registration.addUrlPatterns("/*");
        registration.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST));
        registration.setOrder(10);
        return registration;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
                AuthInterceptor_24162004.transferSessionFlash(req);
                return true;
            }
        }).addPathPatterns("/", "/home", "/products", "/login", "/register", "/access-denied");

        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/dashboard", "/dashboard/**",
                        "/profile", "/profile/**",
                        "/wallets", "/wallets/**",
                        "/tasks", "/tasks/**",
                        "/categories", "/categories/**");

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin", "/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String fallbackUri = evidenceStorage.resolveBaseUploadRoot().toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("/uploads/", fallbackUri);
    }
}
