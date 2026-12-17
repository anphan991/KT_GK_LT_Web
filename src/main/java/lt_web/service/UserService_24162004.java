package lt_web.service;

import lt_web.entity.User_24162004;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface UserService_24162004 {

    User_24162004 authenticate(String usernameOrEmail, String rawPassword);

    User_24162004 registerUser(String username,
                               String email,
                               String fullname,
                               String phone,
                               String monthlyBudgetRaw,
                               String password,
                               String confirmPassword);

    User_24162004 updateProfile(Integer userId,
                                String fullname,
                                String email,
                                String phone,
                                String monthlyBudgetRaw,
                                String newPassword,
                                MultipartFile avatarFile);

    Optional<User_24162004> findById(Integer userId);
}
