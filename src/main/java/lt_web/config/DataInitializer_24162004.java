package lt_web.config;

import lt_web.entity.Category_24162004;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import lt_web.repository.CategoryRepository_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.repository.UserRepository_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.PasswordUtil_24162004;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer_24162004 implements CommandLineRunner {

    private final UserRepository_24162004 userRepository;
    private final FinancialWalletRepository_24162004 walletRepository;
    private final CategoryRepository_24162004 categoryRepository;
    private final TaskRepository_24162004 taskRepository;

    public DataInitializer_24162004(UserRepository_24162004 userRepository,
                                    FinancialWalletRepository_24162004 walletRepository,
                                    CategoryRepository_24162004 categoryRepository,
                                    TaskRepository_24162004 taskRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        String hashed = PasswordUtil_24162004.hashMd5("123456");

        if (userRepository.count() > 0 || categoryRepository.count() > 0 || taskRepository.count() > 0) {
            normalizeLegacySeedCopy();
            ensureAdminAndDemoData(hashed);
            return;
        }

        User_24162004 mainUser = new User_24162004();
        mainUser.setUsername("user01");
        mainUser.setPasswordHash(hashed);
        mainUser.setFullname("Nguyễn Minh Khôi");
        mainUser.setEmail("user01@finance.vn");
        mainUser.setPhone("0901234567");
        mainUser.setMonthlyBudgetLimit(new BigDecimal("18000000.00"));
        mainUser.setAvatar(Constant_24162004.DEFAULT_AVATAR_IMAGE);
        mainUser.setRole(Constant_24162004.ROLE_USER);
        mainUser.setActive(true);
        mainUser.setCreatedAt(LocalDateTime.now().minusDays(30));
        userRepository.save(mainUser);

        User_24162004 adminUser = new User_24162004();
        adminUser.setUsername("admin");
        adminUser.setPasswordHash(hashed);
        adminUser.setFullname("Phan Khánh An");
        adminUser.setEmail("admin@finance.vn");
        adminUser.setPhone("0912345678");
        adminUser.setMonthlyBudgetLimit(new BigDecimal("25000000.00"));
        adminUser.setAvatar(Constant_24162004.DEFAULT_AVATAR_IMAGE);
        adminUser.setRole(Constant_24162004.ROLE_ADMIN);
        adminUser.setActive(true);
        adminUser.setCreatedAt(LocalDateTime.now().minusDays(25));
        userRepository.save(adminUser);

        FinancialWallet_24162004 wCash = walletRepository.save(new FinancialWallet_24162004(
                "Tiền mặt chi tiêu", "CASH", new BigDecimal("2450000.00"), "Ví cầm tay", mainUser));
        FinancialWallet_24162004 wBank = walletRepository.save(new FinancialWallet_24162004(
                "Tài khoản Vietcombank", "BANK", new BigDecimal("16850000.00"), "VCB 1029481204", mainUser));
        FinancialWallet_24162004 wSaving = walletRepository.save(new FinancialWallet_24162004(
                "Quỹ tiết kiệm học phí", "SAVING", new BigDecimal("14000000.00"), "Sổ tiết kiệm kỳ hạn", mainUser));

        FinancialWallet_24162004 adminCash = walletRepository.save(new FinancialWallet_24162004(
                "Tiền mặt cá nhân", "CASH", new BigDecimal("3200000.00"), "Ví hằng ngày", adminUser));
        FinancialWallet_24162004 adminBank = walletRepository.save(new FinancialWallet_24162004(
                "Tài khoản quản trị VCB", "BANK", new BigDecimal("28500000.00"), "VCB 2416200401", adminUser));

        Category_24162004 cTuition = saveCat("Học phí và giáo dục", "EDU-TUITION", "EXPENSE", "#1d4ed8", "13000000", "Đóng học phí đại học, lệ phí thi và tài liệu học tập", null);
        Category_24162004 cSalary = saveCat("Lương và trợ cấp thực tập", "INC-SALARY", "INCOME", "#15803d", "9000000", "Tiền lương thực tập và thu nhập làm thêm hàng tháng", null);
        Category_24162004 cScholar = saveCat("Học bổng, khuyến học", "INC-SCHOLARSHIP", "INCOME", "#4338ca", "5000000", "Học bổng khuyến khích học tập và trợ cấp nghiên cứu", null);
        Category_24162004 cHousing = saveCat("Nhà ở và sinh hoạt", "EXP-HOUSING", "EXPENSE", "#0f766e", "4000000", "Tiền phòng trọ, phí quản lý và vệ sinh hàng tháng", null);
        Category_24162004 cUtility = saveCat("Điện, nước và internet", "EXP-UTILITY", "EXPENSE", "#b45309", "800000", "Hóa đơn điện, nước sinh hoạt và cước internet cáp quang", null);
        Category_24162004 cFood = saveCat("Ăn uống hàng ngày", "EXP-FOOD", "EXPENSE", "#ea580c", "3500000", "Chi phí ăn uống, cà phê học nhóm và nhu yếu phẩm", null);
        Category_24162004 cHealth = saveCat("Y tế và bảo hiểm", "EXP-HEALTH", "EXPENSE", "#be123c", "1000000", "Bảo hiểm y tế sinh viên, thuốc men và khám sức khỏe", null);
        Category_24162004 cGear = saveCat("Thiết bị học tập", "EXP-GEAR", "EXPENSE", "#7c3aed", "2000000", "Nâng cấp phần cứng, bàn phím, sách chuyên ngành", null);

        List<Task_24162004> seedTasks = List.of(
                buildTask("FIN-2026-001", "Đóng học phí học kỳ 1 năm học 2026-2027", "12500000", "EXPENSE",
                        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 14), "COMPLETED", "HIGH",
                        "uploads/evidence/bien-lai-hoc-phi-hk1-2026-2027.svg",
                        "Biên lai chuyển khoản VCB mã GD FT262490182941",
                        "Hoàn tất học phí 18 tín chỉ HK1 năm học 2026-2027 đúng hạn quy định.",
                        cTuition, wSaving, mainUser),
                buildTask("FIN-2026-002", "Nhận học bổng khuyến khích học tập HK1", "5000000", "INCOME",
                        LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 5), "COMPLETED", "MEDIUM",
                        "uploads/evidence/chung-tu-hoc-bong-2026.svg",
                        "Chứng từ giải ngân học bổng HB-24162004-01",
                        "Học bổng loại Giỏi từ phòng Công tác Sinh viên chuyển vào tài khoản chính.",
                        cScholar, wBank, mainUser),
                buildTask("FIN-2026-003", "Gia hạn bảo hiểm y tế sinh viên 2026-2027", "884000", "EXPENSE",
                        LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 19), "COMPLETED", "HIGH",
                        "uploads/evidence/bien-lai-y-te-bhyt.svg",
                        "Biên lai BHYT sinh viên mã BHYT-26019822",
                        "Đóng phí bảo hiểm y tế bắt buộc 12 tháng qua cổng thanh toán trường.",
                        cHealth, wBank, mainUser),
                buildTask("FIN-2026-004", "Chi phí ăn uống và sinh hoạt tháng 10", "2950000", "EXPENSE",
                        LocalDate.of(2026, 10, 31), LocalDate.of(2026, 10, 31), "COMPLETED", "MEDIUM",
                        "uploads/evidence/evidence-default.svg",
                        "Tổng hợp sao kê ví tiền mặt tháng 10",
                        "Chi tiêu ăn trưa tại căn tin, siêu thị mini và nhóm học.",
                        cFood, wCash, mainUser),
                buildTask("FIN-2026-005", "Nhận lương thực tập lập trình Java tháng 11", "8500000", "INCOME",
                        LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 5), "COMPLETED", "HIGH",
                        "uploads/evidence/xac-nhan-luong-thuc-tap.svg",
                        "Ủy nhiệm chi lương thực tập tháng 11/2026",
                        "Thu nhập trợ cấp thực tập Backend Java Spring Boot tại công ty.",
                        cSalary, wBank, mainUser),
                buildTask("FIN-2026-006", "Thanh toán tiền thuê phòng trọ tháng 11", "3800000", "EXPENSE",
                        LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 9), "COMPLETED", "HIGH",
                        "uploads/evidence/bien-lai-tien-tro-t12.svg",
                        "Phiếu thu tiền phòng trọ tháng 11",
                        "Tiền phòng cố định, phí gửi xe tại khu vực Thủ Đức.",
                        cHousing, wBank, mainUser),
                buildTask("FIN-2026-007", "Đóng hóa đơn điện, nước, internet tháng 11", "590000", "EXPENSE",
                        LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 14), "COMPLETED", "MEDIUM",
                        "uploads/evidence/hoa-don-dien-nuoc-t12.svg",
                        "Biên lai điện tử EVN, VNPT tháng 11",
                        "Thanh toán tự động tiền điện phòng trọ và cước internet.",
                        cUtility, wBank, mainUser),
                buildTask("FIN-2026-008", "Mua giáo trình Clean Architecture và ổ SSD sao lưu", "1450000", "EXPENSE",
                        LocalDate.of(2026, 11, 25), LocalDate.of(2026, 11, 25), "COMPLETED", "LOW",
                        "uploads/evidence/evidence-default.svg",
                        "Hóa đơn nhà sách và linh kiện học tập",
                        "Trang bị thêm tài liệu chuyên ngành và thiết bị lưu trữ đồ án.",
                        cGear, wCash, mainUser),
                buildTask("FIN-2026-009", "Nhận lương thực tập lập trình Java tháng 12", "8500000", "INCOME",
                        LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5), "COMPLETED", "HIGH",
                        "uploads/evidence/xac-nhan-luong-thuc-tap.svg",
                        "Xác nhận chuyển khoản lương PAY20261205091",
                        "Tiền lương thực tập tháng 12 nhận qua tài khoản Vietcombank.",
                        cSalary, wBank, mainUser),
                buildTask("FIN-2026-010", "Thanh toán tiền thuê phòng trọ tháng 12", "3800000", "EXPENSE",
                        LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), "COMPLETED", "HIGH",
                        "uploads/evidence/bien-lai-tien-tro-t12.svg",
                        "Chuyển khoản tiền phòng trọ mã FT263350041209",
                        "Thanh toán tiền thuê nhà và chi phí dịch vụ tháng 12/2026.",
                        cHousing, wBank, mainUser),
                buildTask("FIN-2026-011", "Thanh toán hóa đơn điện nước tháng 12", "620000", "EXPENSE",
                        LocalDate.of(2026, 12, 18), null, "PENDING", "MEDIUM",
                        "uploads/evidence/hoa-don-dien-nuoc-t12.svg",
                        "Thông báo cước kỳ 12/2026 mã PE0200192841",
                        "Dự chi hóa đơn điện nước sinh hoạt và WiFi trước ngày 20/12.",
                        cUtility, wBank, mainUser),
                buildTask("FIN-2026-012", "Trích quỹ dự phòng học phí học kỳ 2", "4500000", "EXPENSE",
                        LocalDate.of(2026, 12, 25), null, "PENDING", "HIGH",
                        "uploads/evidence/evidence-default.svg",
                        "Kế hoạch tiết kiệm học phí HK2 2026-2027",
                        "Chuyển khoản định kỳ từ lương thực tập sang sổ tiết kiệm học phí.",
                        cTuition, wSaving, mainUser),
                buildTask("ADM-2026-001", "Thu nhập dự án phần mềm tháng 12", "15000000", "INCOME",
                        LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 8), "COMPLETED", "HIGH",
                        "uploads/evidence/xac-nhan-luong-thuc-tap.svg",
                        "Chứng từ thanh toán hợp đồng tháng 12",
                        "Khoản thu triển khai hệ thống phần mềm.",
                        cSalary, adminBank, adminUser),
                buildTask("ADM-2026-002", "Nâng cấp thiết bị làm việc cá nhân", "4200000", "EXPENSE",
                        LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 12), "COMPLETED", "MEDIUM",
                        "uploads/evidence/evidence-default.svg",
                        "Hóa đơn mua màn hình và phụ kiện",
                        "Trang bị màn hình phụ phục vụ lập trình.",
                        cGear, adminCash, adminUser)
        );
        taskRepository.saveAll(seedTasks);

        seedDemoUser02(hashed);
    }

    private void ensureAdminAndDemoData(String hashed) {
        userRepository.findByUsernameIgnoreCase("admin").ifPresent(adminUser -> {
            boolean changed = false;
            if (!"Phan Khánh An".equals(adminUser.getFullname())) {
                adminUser.setFullname("Phan Khánh An");
                changed = true;
            }
            if (!Constant_24162004.ROLE_ADMIN.equalsIgnoreCase(adminUser.getRole())) {
                adminUser.setRole(Constant_24162004.ROLE_ADMIN);
                changed = true;
            }
            if (changed) {
                userRepository.save(adminUser);
            }
        });

        userRepository.findByUsernameIgnoreCase("user01").ifPresent(u1 -> {
            if ("Phan Khánh An".equals(u1.getFullname())) {
                u1.setFullname("Nguyễn Minh Khôi");
                userRepository.save(u1);
            }
        });

        if (userRepository.findByUsernameIgnoreCase("user02").isEmpty()) {
            seedDemoUser02(hashed);
        }
    }

    private void seedDemoUser02(String hashed) {
        User_24162004 demoUser = new User_24162004();
        demoUser.setUsername("user02");
        demoUser.setPasswordHash(hashed);
        demoUser.setFullname("Lê Thảo Vy");
        demoUser.setEmail("user02@finance.vn");
        demoUser.setPhone("0938112233");
        demoUser.setMonthlyBudgetLimit(new BigDecimal("16000000.00"));
        demoUser.setAvatar(Constant_24162004.DEFAULT_AVATAR_IMAGE);
        demoUser.setRole(Constant_24162004.ROLE_USER);
        demoUser.setActive(true);
        demoUser.setCreatedAt(LocalDateTime.now().minusDays(15));
        demoUser = userRepository.save(demoUser);

        FinancialWallet_24162004 dCash = walletRepository.save(new FinancialWallet_24162004(
                "Tiền mặt hằng ngày", "CASH", new BigDecimal("1850000.00"), "Ví cá nhân", demoUser));
        FinancialWallet_24162004 dBank = walletRepository.save(new FinancialWallet_24162004(
                "Tài khoản Techcombank", "BANK", new BigDecimal("19400000.00"), "TCB 1903884210", demoUser));
        FinancialWallet_24162004 dSaving = walletRepository.save(new FinancialWallet_24162004(
                "Quỹ dự phòng cá nhân", "SAVING", new BigDecimal("12000000.00"), "Tiết kiệm linh hoạt", demoUser));

        Category_24162004 cTuition = categoryRepository.findByCategoryCodeIgnoreCase("EDU-TUITION")
                .orElseGet(() -> saveCat("Học phí và giáo dục", "EDU-TUITION", "EXPENSE", "#1d4ed8", "13000000", "Chi phí học tập", null));
        Category_24162004 cHousing = categoryRepository.findByCategoryCodeIgnoreCase("EXP-HOUSING")
                .orElseGet(() -> saveCat("Nhà ở và sinh hoạt", "EXP-HOUSING", "EXPENSE", "#0f766e", "4000000", "Chi phí nhà ở", null));
        Category_24162004 cFood = categoryRepository.findByCategoryCodeIgnoreCase("EXP-FOOD")
                .orElseGet(() -> saveCat("Ăn uống hàng ngày", "EXP-FOOD", "EXPENSE", "#ea580c", "3500000", "Chi phí ăn uống", null));
        Category_24162004 cSalary = categoryRepository.findByCategoryCodeIgnoreCase("INC-SALARY")
                .orElseGet(() -> saveCat("Lương và trợ cấp thực tập", "INC-SALARY", "INCOME", "#15803d", "9000000", "Thu nhập hàng tháng", null));

        Category_24162004 cFreelance = saveCat("Thiết kế giao diện tự do", "INC-FREELANCE", "INCOME",
                "#0891b2", "8000000", "Thu nhập từ các dự án thiết kế tự do", demoUser);
        Category_24162004 cShopping = saveCat("Mua sắm thiết yếu", "EXP-SHOPPING", "EXPENSE",
                "#db2777", "2500000", "Trang phục, đồ dùng cá nhân và quà tặng", demoUser);

        List<Task_24162004> demoTasks = List.of(
                buildTask("DEMO-2026-001", "Nhận lương thực tập UI Design tháng 11", "7800000", "INCOME",
                        LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 5), "COMPLETED", "HIGH",
                        "uploads/evidence/xac-nhan-luong-thuc-tap.svg",
                        "Chứng từ lương tháng 11 Techcombank",
                        "Thanh toán trợ cấp thực tập đúng kỳ hạn.",
                        cSalary, dBank, demoUser),
                buildTask("DEMO-2026-002", "Hoàn thành dự án thiết kế Landing Page", "4500000", "INCOME",
                        LocalDate.of(2026, 11, 18), LocalDate.of(2026, 11, 18), "COMPLETED", "HIGH",
                        "uploads/evidence/chung-tu-hoc-bong-2026.svg",
                        "Biên nhận chuyển khoản dự án thiết kế",
                        "Thu nhập dự án tự do đợt 1 trong tháng 11.",
                        cFreelance, dBank, demoUser),
                buildTask("DEMO-2026-003", "Thanh toán tiền phòng trọ tháng 11", "3400000", "EXPENSE",
                        LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 10), "COMPLETED", "HIGH",
                        "uploads/evidence/bien-lai-tien-tro-t12.svg",
                        "Phiếu thu phòng trọ tháng 11",
                        "Tiền thuê phòng và phí dịch vụ chung.",
                        cHousing, dBank, demoUser),
                buildTask("DEMO-2026-004", "Chi tiêu ăn uống tháng 11", "2350000", "EXPENSE",
                        LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 28), "COMPLETED", "MEDIUM",
                        "uploads/evidence/evidence-default.svg",
                        "Tổng hợp chi tiêu ăn uống",
                        "Chi phí ăn uống và đi lại trong tháng.",
                        cFood, dCash, demoUser),
                buildTask("DEMO-2026-005", "Nhận lương thực tập UI Design tháng 12", "8200000", "INCOME",
                        LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5), "COMPLETED", "HIGH",
                        "uploads/evidence/xac-nhan-luong-thuc-tap.svg",
                        "Biên lai nhận lương tháng 12",
                        "Lương thực tập tháng 12 kèm thưởng chuyên cần.",
                        cSalary, dBank, demoUser),
                buildTask("DEMO-2026-006", "Thanh toán tiền phòng trọ tháng 12", "3400000", "EXPENSE",
                        LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), "COMPLETED", "HIGH",
                        "uploads/evidence/bien-lai-tien-tro-t12.svg",
                        "Chứng từ chuyển khoản phòng trọ tháng 12",
                        "Thanh toán tiền thuê nhà tháng 12 đúng hạn.",
                        cHousing, dBank, demoUser),
                buildTask("DEMO-2026-007", "Mua sách chuyên ngành và đồ dùng cá nhân", "1250000", "EXPENSE",
                        LocalDate.of(2026, 12, 20), null, "PENDING", "LOW",
                        "uploads/evidence/evidence-default.svg",
                        "Kế hoạch mua sắm cuối tháng 12",
                        "Chuẩn bị tài liệu học kỳ mới.",
                        cShopping, dCash, demoUser),
                buildTask("DEMO-2026-008", "Đóng học phí chứng chỉ thiết kế sản phẩm", "3200000", "EXPENSE",
                        LocalDate.of(2026, 12, 26), null, "PENDING", "HIGH",
                        "uploads/evidence/bien-lai-hoc-phi-hk1-2026-2027.svg",
                        "Lịch đóng lệ phí khóa học nâng cao",
                        "Khoản đầu tư khóa học chuyên sâu cuối năm.",
                        cTuition, dSaving, demoUser)
        );
        taskRepository.saveAll(demoTasks);
    }

    private void normalizeLegacySeedCopy() {
        Map<String, String> catRename = Map.of(
                "EDU-TUITION", "Học phí và giáo dục",
                "INC-SALARY", "Lương và trợ cấp thực tập",
                "INC-SCHOLARSHIP", "Học bổng, khuyến học",
                "EXP-HOUSING", "Nhà ở và sinh hoạt",
                "EXP-UTILITY", "Điện, nước và internet",
                "EXP-HEALTH", "Y tế và bảo hiểm",
                "EXP-GEAR", "Thiết bị học tập"
        );
        for (Category_24162004 cat : categoryRepository.findAll()) {
            String updatedName = catRename.get(cat.getCategoryCode());
            if (updatedName != null && !updatedName.equals(cat.getCategoryName())
                    && cat.getCategoryName() != null && cat.getCategoryName().contains("&")) {
                cat.setCategoryName(updatedName);
                categoryRepository.save(cat);
            }
        }
        for (FinancialWallet_24162004 wallet : walletRepository.findAll()) {
            if ("Quỹ Tiết kiệm & Học phí".equals(wallet.getWalletName())) {
                wallet.setWalletName("Quỹ tiết kiệm học phí");
                walletRepository.save(wallet);
            } else if ("Vietcombank - Tài khoản chính".equals(wallet.getWalletName())) {
                wallet.setWalletName("Tài khoản Vietcombank");
                walletRepository.save(wallet);
            }
        }
        for (Task_24162004 task : taskRepository.findAll()) {
            boolean changed = false;
            if ("FIN-2026-007".equals(task.getTaskCode()) && task.getTitle().contains("&")) {
                task.setTitle("Đóng hóa đơn điện, nước, internet tháng 11");
                task.setEvidenceNote("Biên lai điện tử EVN, VNPT tháng 11");
                changed = true;
            } else if ("FIN-2026-008".equals(task.getTaskCode()) && task.getTitle().contains("&")) {
                task.setTitle("Mua giáo trình Clean Architecture và ổ SSD sao lưu");
                changed = true;
            }
            if (changed) {
                taskRepository.save(task);
            }
        }
    }

    private Category_24162004 saveCat(String name, String code, String flowType,
                                      String color, String quota, String desc, User_24162004 owner) {
        Category_24162004 c = new Category_24162004();
        c.setCategoryName(name);
        c.setCategoryCode(code);
        c.setFlowType(flowType);
        c.setIconColor(color);
        c.setMonthlyQuota(new BigDecimal(quota));
        c.setDescription(desc);
        c.setActive(true);
        c.setUser(owner);
        return categoryRepository.save(c);
    }

    private Task_24162004 buildTask(String code, String title, String amount, String flowType,
                                    LocalDate dueDate, LocalDate txDate, String status, String priority,
                                    String evidenceImg, String evidenceNote, String desc,
                                    Category_24162004 category, FinancialWallet_24162004 wallet,
                                    User_24162004 user) {
        Task_24162004 t = new Task_24162004();
        t.setTaskCode(code);
        t.setTitle(title);
        t.setAmount(new BigDecimal(amount));
        t.setFlowType(flowType);
        t.setDueDate(dueDate);
        t.setTransactionDate(txDate);
        t.setStatus(status);
        t.setPriority(priority);
        t.setEvidenceImage(evidenceImg);
        t.setEvidenceNote(evidenceNote);
        t.setDescription(desc);
        t.setCategory(category);
        t.setWallet(wallet);
        t.setUser(user);
        return t;
    }
}
