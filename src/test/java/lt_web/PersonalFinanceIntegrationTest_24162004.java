package lt_web;

import lt_web.entity.Category_24162004;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import lt_web.model.DashboardSummary_24162004;
import lt_web.repository.CategoryRepository_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.repository.UserRepository_24162004;
import lt_web.util.Constant_24162004;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PersonalFinanceIntegrationTest_24162004 {

    @TempDir
    static Path tempUploadDir;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24162004 userRepository;

    @Autowired
    private CategoryRepository_24162004 categoryRepository;

    @Autowired
    private TaskRepository_24162004 taskRepository;

    @Autowired
    private FinancialWalletRepository_24162004 walletRepository;

    @BeforeEach
    void configureUploadDir() {
        System.setProperty("bookstore2.upload.dir", tempUploadDir.toAbsolutePath().toString());
    }

    @AfterEach
    void clearUploadDirProperty() {
        System.clearProperty("bookstore2.upload.dir");
    }

    private MockHttpSession loginAsUser01() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .param("username", "user01")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    @Order(1)
    void cau1_publicPagesAndAuthInterceptorGuardWork() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products"));

        MockHttpSession loggedInSession = loginAsUser01();
        mockMvc.perform(get("/products").session(loggedInSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/categories"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @Order(2)
    void cau2_registerLoginLogoutAndProfileUpdateWork() throws Exception {
        // Invalid login returns to /login view without creating session user
        MvcResult failed = mockMvc.perform(post("/login")
                        .param("username", "user01")
                        .param("password", "wrongpass"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("errorMessage"))
                .andReturn();
        MockHttpSession failedSession = (MockHttpSession) failed.getRequest().getSession(false);
        assertTrue(failedSession == null || failedSession.getAttribute(Constant_24162004.SESSION_USER) == null);

        // Register a brand new account
        mockMvc.perform(post("/register")
                        .param("username", "sinhvien02")
                        .param("email", "sinhvien02@finance.vn")
                        .param("fullname", "Trần Minh Quân")
                        .param("phone", "0909888777")
                        .param("monthlyBudgetLimit", "12000000")
                        .param("password", "matkhau123")
                        .param("confirmPassword", "matkhau123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?username=sinhvien02"));

        // Login with new account -> goes to /dashboard
        MvcResult loggedIn = mockMvc.perform(post("/login")
                        .param("username", "sinhvien02")
                        .param("password", "matkhau123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) loggedIn.getRequest().getSession(false);
        assertNotNull(session);
        User_24162004 sessionUser = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
        assertNotNull(sessionUser);
        assertEquals("sinhvien02", sessionUser.getUsername());

        // Update profile + monthly budget
        mockMvc.perform(post("/profile")
                        .session(session)
                        .param("fullname", "Trần Minh Quân Updated")
                        .param("email", "sinhvien02@finance.vn")
                        .param("phone", "0988111222")
                        .param("monthlyBudgetLimit", "14500000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        User_24162004 reloaded = userRepository.findByUsernameIgnoreCase("sinhvien02").orElseThrow();
        assertEquals("Trần Minh Quân Updated", reloaded.getFullname());
        assertEquals(0, new BigDecimal("14500000.00").compareTo(reloaded.getMonthlyBudgetLimit()));

        // Logout invalidates session
        mockMvc.perform(get("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));
        assertTrue(session.isInvalid());
    }

    @Test
    @Order(3)
    void cau3_dashboardDisplaysStatsAndFiltersByDateRange() throws Exception {
        MockHttpSession session = loginAsUser01();

        // All seeded tasks for user01 (12 tasks)
        MvcResult fullResult = mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("summary"))
                .andReturn();
        DashboardSummary_24162004 fullSummary = (DashboardSummary_24162004) fullResult.getModelAndView()
                .getModel().get("summary");
        assertEquals(12, fullSummary.getTotalTasks());
        assertEquals(3, fullSummary.getWallets().size());
        assertEquals(0, new BigDecimal("22000000.00").compareTo(fullSummary.getTotalIncome()));

        // Filtered date range: 2026-11-01 to 2026-12-31 (8 seeded tasks: 005..012)
        MvcResult novDecResult = mockMvc.perform(get("/dashboard")
                        .session(session)
                        .param("startDate", "2026-11-01")
                        .param("endDate", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attribute("startDate", "2026-11-01"))
                .andExpect(model().attribute("endDate", "2026-12-31"))
                .andReturn();
        DashboardSummary_24162004 filtered = (DashboardSummary_24162004) novDecResult.getModelAndView()
                .getModel().get("summary");
        assertEquals(8, filtered.getTotalTasks());
        // Nov + Dec salaries: 8,500,000 + 8,500,000 = 17,000,000
        assertEquals(0, new BigDecimal("17000000.00").compareTo(filtered.getTotalIncome()));
        // Nov + Dec expenses: 3,800,000 + 590,000 + 1,450,000 + 3,800,000 + 620,000 + 4,500,000 = 14,760,000
        assertEquals(0, new BigDecimal("14760000.00").compareTo(filtered.getTotalExpense()));
    }

    @Test
    @Order(4)
    void cau4_taskDetailShowsEvidenceAndUploadsNewProofImageToWebFolder() throws Exception {
        MockHttpSession session = loginAsUser01();
        Task_24162004 tuitionTask = taskRepository.findByTaskCodeIgnoreCase("FIN-2026-001").orElseThrow();
        assertTrue(tuitionTask.getTitle().contains("Đóng học phí học kỳ 1 năm học 2026-2027"));

        mockMvc.perform(get("/tasks/detail")
                        .session(session)
                        .param("id", String.valueOf(tuitionTask.getTaskId())))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/detail"))
                .andExpect(model().attributeExists("task"));

        // Upload a fresh proof image directly on the Task Detail page
        MockMultipartFile receipt = new MockMultipartFile(
                "evidenceFile",
                "bien-lai-moi.svg",
                "image/svg+xml",
                "<svg xmlns='http://www.w3.org/2000/svg' width='120' height='60'><text y='30'>RECEIPT</text></svg>"
                        .getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/tasks/upload-evidence")
                        .file(receipt)
                        .session(session)
                        .param("id", String.valueOf(tuitionTask.getTaskId()))
                        .param("evidenceNote", "Biên lai cập nhật từ MockMvc"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks/detail?id=" + tuitionTask.getTaskId()));

        Task_24162004 afterUpload = taskRepository.findById(tuitionTask.getTaskId()).orElseThrow();
        assertTrue(afterUpload.getEvidenceImage().startsWith("uploads/evidence/ev_"));
        assertTrue(afterUpload.getEvidenceImage().endsWith(".svg"));
        String filename = afterUpload.getEvidenceImage().substring("uploads/evidence/".length());
        Path savedFile = tempUploadDir.resolve("evidence").resolve(filename);
        assertTrue(Files.exists(savedFile), "Proof image must exist inside upload folder");

        // Restore original seeded path so sample asset path remains consistent
        afterUpload.setEvidenceImage("uploads/evidence/bien-lai-hoc-phi-hk1-2026-2027.svg");
        taskRepository.save(afterUpload);
    }

    @Test
    @Order(5)
    void cau5_tasksCrudSearchAndPaginationSixPerPageWork() throws Exception {
        MockHttpSession session = loginAsUser01();
        Category_24162004 cat = categoryRepository.findAll().get(0);

        // Verify page 1 and page 2 pagination (6 items per page for 12 seeded tasks)
        mockMvc.perform(get("/tasks").session(session).param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/list"))
                .andExpect(model().attribute("pageSize", 6))
                .andExpect(model().attribute("totalPages", 2))
                .andExpect(model().attribute("tasks", hasSize(6)));

        mockMvc.perform(get("/tasks").session(session).param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 2))
                .andExpect(model().attribute("tasks", hasSize(6)));

        // Search keyword
        mockMvc.perform(get("/tasks").session(session).param("q", "học phí"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tasks", hasSize(2)));

        // Create a task via multipart form
        MockMultipartFile uploadFile = new MockMultipartFile(
                "evidenceFile",
                "task-receipt.png",
                "image/png",
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});

        mockMvc.perform(multipart("/tasks/save")
                        .file(uploadFile)
                        .session(session)
                        .param("taskCode", "FIN-TEST-901")
                        .param("title", "Đóng lệ phí thi chứng chỉ AWS")
                        .param("categoryId", String.valueOf(cat.getCategoryId()))
                        .param("amount", "2500000")
                        .param("flowType", "EXPENSE")
                        .param("dueDate", "2026-12-28")
                        .param("status", "PENDING")
                        .param("priority", "HIGH")
                        .param("evidenceNote", "Biên lai đăng ký thi AWS")
                        .param("description", "Kiểm thử CRUD Task"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));

        Task_24162004 created = taskRepository.findByTaskCodeIgnoreCase("FIN-TEST-901").orElseThrow();
        assertTrue(created.getEvidenceImage().startsWith("uploads/evidence/ev_"));

        // Update the task
        mockMvc.perform(multipart("/tasks/save")
                        .session(session)
                        .param("taskId", String.valueOf(created.getTaskId()))
                        .param("taskCode", "FIN-TEST-901")
                        .param("title", "Đóng lệ phí thi chứng chỉ AWS SAA-C03")
                        .param("categoryId", String.valueOf(cat.getCategoryId()))
                        .param("amount", "2750000")
                        .param("flowType", "EXPENSE")
                        .param("dueDate", "2026-12-29")
                        .param("transactionDate", "2026-12-28")
                        .param("status", "COMPLETED")
                        .param("priority", "HIGH")
                        .param("existingEvidence", created.getEvidenceImage()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));

        Task_24162004 updated = taskRepository.findById(created.getTaskId()).orElseThrow();
        assertEquals("COMPLETED", updated.getStatus());
        assertEquals("Đóng lệ phí thi chứng chỉ AWS SAA-C03", updated.getTitle());

        // Delete confirmation page + Delete execution
        mockMvc.perform(get("/tasks/delete").session(session).param("id", String.valueOf(updated.getTaskId())))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/delete"));

        mockMvc.perform(post("/tasks/delete").session(session).param("id", String.valueOf(updated.getTaskId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));

        assertNull(taskRepository.findById(updated.getTaskId()).orElse(null));
    }

    @Test
    @Order(6)
    void cau5_categoryCrudSearchPaginationAndFkDeleteGuardWork() throws Exception {
        MockHttpSession session = loginAsUser01();

        // 8 seeded categories -> page 1 has 6, page 2 has 2
        mockMvc.perform(get("/categories").session(session).param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("categories/list"))
                .andExpect(model().attribute("pageSize", 6))
                .andExpect(model().attribute("totalPages", 2))
                .andExpect(model().attribute("categories", hasSize(6)));

        mockMvc.perform(get("/categories").session(session).param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("categories", hasSize(2)));

        // Search category
        mockMvc.perform(get("/categories").session(session).param("q", "Học phí"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("categories", hasSize(1)));

        // FK delete guard: deleting seeded category linked to tasks must fail cleanly
        Category_24162004 linkedCat = categoryRepository.findByCategoryCodeIgnoreCase("EDU-TUITION").orElseThrow();
        mockMvc.perform(post("/categories/delete")
                        .session(session)
                        .param("id", String.valueOf(linkedCat.getCategoryId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"))
                .andExpect(flash().attributeExists(Constant_24162004.SESSION_FLASH_ERROR));
        assertTrue(categoryRepository.findById(linkedCat.getCategoryId()).isPresent());

        // Create new category
        mockMvc.perform(post("/categories/save")
                        .session(session)
                        .param("categoryName", "Du lịch và giải trí")
                        .param("categoryCode", "EXP-TRAVEL-24")
                        .param("flowType", "EXPENSE")
                        .param("monthlyQuota", "1800000")
                        .param("iconColor", "#0284c7")
                        .param("description", "Ngân sách thư giãn cuối kỳ")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));

        Category_24162004 created = categoryRepository.findByCategoryCodeIgnoreCase("EXP-TRAVEL-24").orElseThrow();

        // Detail & Edit view
        mockMvc.perform(get("/categories/detail").session(session).param("id", String.valueOf(created.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(view().name("categories/detail"));

        mockMvc.perform(post("/categories/save")
                        .session(session)
                        .param("categoryId", String.valueOf(created.getCategoryId()))
                        .param("categoryName", "Du lịch và trải nghiệm")
                        .param("categoryCode", "EXP-TRAVEL-24")
                        .param("flowType", "EXPENSE")
                        .param("monthlyQuota", "2100000")
                        .param("iconColor", "#0284c7")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));

        Category_24162004 updated = categoryRepository.findById(created.getCategoryId()).orElseThrow();
        assertEquals("Du lịch và trải nghiệm", updated.getCategoryName());

        // Delete standalone category
        mockMvc.perform(post("/categories/delete")
                        .session(session)
                        .param("id", String.valueOf(updated.getCategoryId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));
        assertTrue(categoryRepository.findById(updated.getCategoryId()).isEmpty());
    }

    @Test
    @Order(7)
    void extra_walletsCrudAndFkDeleteGuardWork() throws Exception {
        mockMvc.perform(get("/wallets"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        MockHttpSession session = loginAsUser01();
        mockMvc.perform(get("/wallets").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("wallets/list"))
                .andExpect(model().attribute("wallets", hasSize(3)));

        // Guard: wallet with linked tasks cannot be deleted
        User_24162004 user01 = userRepository.findByUsernameIgnoreCase("user01").orElseThrow();
        FinancialWallet_24162004 firstWallet = walletRepository.findByUserUserIdOrderByWalletIdAsc(user01.getUserId()).get(0);
        mockMvc.perform(post("/wallets/delete").session(session).param("id", String.valueOf(firstWallet.getWalletId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wallets"))
                .andExpect(flash().attributeExists(Constant_24162004.SESSION_FLASH_ERROR));

        // Create, edit, and delete standalone wallet
        mockMvc.perform(post("/wallets/save")
                        .session(session)
                        .param("walletName", "Ví MoMo học tập")
                        .param("walletType", "EWALLET")
                        .param("balance", "1250000")
                        .param("accountRef", "MoMo 0901234567"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wallets"));

        List<FinancialWallet_24162004> allWallets = walletRepository.findByUserUserIdOrderByWalletIdAsc(user01.getUserId());
        assertEquals(4, allWallets.size());
        FinancialWallet_24162004 created = allWallets.get(3);

        mockMvc.perform(post("/wallets/save")
                        .session(session)
                        .param("walletId", String.valueOf(created.getWalletId()))
                        .param("walletName", "Ví MoMo dự phòng")
                        .param("walletType", "EWALLET")
                        .param("balance", "1500000")
                        .param("accountRef", "MoMo 0901234567"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wallets"));

        FinancialWallet_24162004 updated = walletRepository.findById(created.getWalletId()).orElseThrow();
        assertEquals("Ví MoMo dự phòng", updated.getWalletName());

        mockMvc.perform(post("/wallets/delete").session(session).param("id", String.valueOf(updated.getWalletId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wallets"));
        assertTrue(walletRepository.findById(updated.getWalletId()).isEmpty());
    }

    @Test
    @Order(8)
    void extra_tasksQuickToggleSortAndCsvExportWork() throws Exception {
        MockHttpSession session = loginAsUser01();
        Task_24162004 pendingTask = taskRepository.findByTaskCodeIgnoreCase("FIN-2026-011").orElseThrow();
        assertEquals("PENDING", pendingTask.getStatus());

        // Toggle PENDING -> COMPLETED
        mockMvc.perform(post("/tasks/toggle-status")
                        .session(session)
                        .param("id", String.valueOf(pendingTask.getTaskId()))
                        .param("backTo", "detail"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks/detail?id=" + pendingTask.getTaskId()));
        assertEquals("COMPLETED", taskRepository.findById(pendingTask.getTaskId()).orElseThrow().getStatus());

        // Toggle back COMPLETED -> PENDING
        mockMvc.perform(post("/tasks/toggle-status")
                        .session(session)
                        .param("id", String.valueOf(pendingTask.getTaskId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));
        assertEquals("PENDING", taskRepository.findById(pendingTask.getTaskId()).orElseThrow().getStatus());

        // Sort amount_desc keeps 6 items on page 1
        mockMvc.perform(get("/tasks").session(session).param("sort", "amount_desc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tasks", hasSize(6)))
                .andExpect(model().attribute("selectedSort", "amount_desc"));

        // Export CSV returns UTF-8 CSV data with seeded tasks
        MvcResult csv = mockMvc.perform(get("/tasks/export").session(session))
                .andExpect(status().isOk())
                .andReturn();
        String csvBody = new String(csv.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        assertTrue(csvBody.contains("FIN-2026-001"));
        assertTrue(csvBody.contains("Ma nhiem vu"));
    }

    @Test
    @Order(9)
    void extra_optionalRegisterBudgetAndDemoUser02Work() throws Exception {
        // Registration leaving optional monthlyBudgetLimit blank uses default 15,000,000
        mockMvc.perform(post("/register")
                        .param("username", "sinhvien03")
                        .param("email", "sinhvien03@finance.vn")
                        .param("fullname", "Phạm Gia Huy")
                        .param("phone", "0905556667")
                        .param("monthlyBudgetLimit", "")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?username=sinhvien03"));

        User_24162004 regUser = userRepository.findByUsernameIgnoreCase("sinhvien03").orElseThrow();
        assertEquals(0, new BigDecimal("15000000.00").compareTo(regUser.getMonthlyBudgetLimit()));

        // Demo user02 exists with pre-populated demo numbers
        MvcResult demoLogin = mockMvc.perform(post("/login")
                        .param("username", "user02")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        MockHttpSession demoSession = (MockHttpSession) demoLogin.getRequest().getSession(false);
        assertNotNull(demoSession);

        MvcResult dashResult = mockMvc.perform(get("/dashboard").session(demoSession))
                .andExpect(status().isOk())
                .andReturn();
        DashboardSummary_24162004 summary = (DashboardSummary_24162004) dashResult.getModelAndView()
                .getModel().get("summary");
        assertEquals(8, summary.getTotalTasks());
        assertEquals(3, summary.getWallets().size());
    }

    @Test
    @Order(10)
    void extra_adminPanelAccessAndUserManagementWork() throws Exception {
        // Unauthenticated /admin -> 302 /login
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // Regular USER blocked -> 302 /access-denied
        MockHttpSession userSession = loginAsUser01();
        mockMvc.perform(get("/admin/dashboard").session(userSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied"));

        // Admin Phan Khanh An logs in
        MvcResult adminLogin = mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
        assertNotNull(adminSession);
        User_24162004 adminUser = (User_24162004) adminSession.getAttribute(Constant_24162004.SESSION_USER);
        assertTrue(adminUser.isAdmin());
        assertEquals("Phan Khánh An", adminUser.getFullname());

        // Admin dashboard, users, system categories views (no user financial data exposed)
        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists(
                        "totalUsers", "activeUsers", "lockedUsers", "systemCategories", "activeSystemCategories"))
                .andExpect(model().attributeDoesNotExist(
                        "formattedGlobalIncome", "formattedGlobalExpense", "formattedGlobalBalance", "totalWallets"));

        mockMvc.perform(get("/admin/users").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"));

        MvcResult adminCatsResult = mockMvc.perform(get("/admin/categories").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categories"))
                .andReturn();
        @SuppressWarnings("unchecked")
        List<Category_24162004> systemCats = (List<Category_24162004>) adminCatsResult.getModelAndView()
                .getModel().get("categories");
        assertTrue(systemCats.stream().allMatch(c -> c.getUser() == null));

        // Admin creates and toggles a shared system default category
        mockMvc.perform(post("/admin/categories/save")
                        .session(adminSession)
                        .param("categoryName", "Dự phòng bảo hiểm test")
                        .param("categoryCode", "SYS-TEST-INS")
                        .param("flowType", "EXPENSE")
                        .param("iconColor", "#0f766e")
                        .param("description", "Danh mục dùng chung test")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"));
        Category_24162004 createdSysCat = categoryRepository.findByCategoryCodeIgnoreCase("SYS-TEST-INS").orElseThrow();
        assertNull(createdSysCat.getUser());
        assertTrue(createdSysCat.isActive());

        mockMvc.perform(post("/admin/categories/toggle-active")
                        .session(adminSession)
                        .param("id", String.valueOf(createdSysCat.getCategoryId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"));
        assertTrue(!categoryRepository.findById(createdSysCat.getCategoryId()).orElseThrow().isActive());
        categoryRepository.delete(createdSysCat);

        // Admin cannot browse user personal tasks (/admin/tasks removed)
        mockMvc.perform(get("/admin/tasks").session(adminSession))
                .andExpect(status().isNotFound());

        // Admin creates, updates, toggles lock, and deletes a user (without financial fields)
        mockMvc.perform(post("/admin/users/save")
                        .session(adminSession)
                        .param("username", "adm_test_usr")
                        .param("fullname", "Nguyễn Văn Kiểm Thử")
                        .param("email", "admtest@finance.vn")
                        .param("phone", "0907778889")
                        .param("role", "USER")
                        .param("active", "true")
                        .param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User_24162004 created = userRepository.findByUsernameIgnoreCase("adm_test_usr").orElseThrow();

        mockMvc.perform(post("/admin/users/toggle-active")
                        .session(adminSession)
                        .param("id", String.valueOf(created.getUserId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
        assertTrue(!userRepository.findById(created.getUserId()).orElseThrow().isActive());

        // Self-delete guard for admin
        mockMvc.perform(post("/admin/users/delete")
                        .session(adminSession)
                        .param("id", String.valueOf(adminUser.getUserId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists(Constant_24162004.SESSION_FLASH_ERROR));

        mockMvc.perform(post("/admin/users/delete")
                        .session(adminSession)
                        .param("id", String.valueOf(created.getUserId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
        assertTrue(userRepository.findById(created.getUserId()).isEmpty());
    }
}
