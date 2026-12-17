-- Seed du lieu mau cho website Quan ly tai chinh ca nhan MyLedger - De 02 (MSSV 24162004)
-- DataInitializer_24162004 se tu dong seed du lieu tuong duong qua JPA khi khoi chay.
USE de02_finance_24162004;

INSERT IGNORE INTO users (
    user_id, username, password_hash, fullname, email, phone,
    monthly_budget_limit, avatar, role, active, created_at
) VALUES
(1, 'user01', 'e10adc3949ba59abbe56e057f20f883e', 'Nguyễn Minh Khôi', 'user01@finance.vn', '0901234567',
 18000000.00, 'assets/images/avatar-default.svg', 'USER', TRUE, DATE_SUB(NOW(), INTERVAL 30 DAY)),
(2, 'admin', 'e10adc3949ba59abbe56e057f20f883e', 'Phan Khánh An', 'admin@finance.vn', '0912345678',
 25000000.00, 'assets/images/avatar-default.svg', 'ADMIN', TRUE, DATE_SUB(NOW(), INTERVAL 25 DAY)),
(3, 'user02', 'e10adc3949ba59abbe56e057f20f883e', 'Lê Thảo Vy', 'user02@finance.vn', '0938112233',
 16000000.00, 'assets/images/avatar-default.svg', 'USER', TRUE, DATE_SUB(NOW(), INTERVAL 15 DAY));

INSERT IGNORE INTO financial_wallets (
    wallet_id, wallet_name, wallet_type, balance, account_ref, user_id
) VALUES
(1, 'Tiền mặt chi tiêu', 'CASH', 2450000.00, 'Ví cầm tay', 1),
(2, 'Tài khoản Vietcombank', 'BANK', 16850000.00, 'VCB 1029481204', 1),
(3, 'Quỹ tiết kiệm học phí', 'SAVING', 14000000.00, 'Sổ tiết kiệm kỳ hạn', 1),
(4, 'Tiền mặt cá nhân', 'CASH', 3200000.00, 'Ví hằng ngày', 2),
(5, 'Tài khoản quản trị VCB', 'BANK', 28500000.00, 'VCB 2416200401', 2),
(6, 'Tiền mặt hằng ngày', 'CASH', 1850000.00, 'Ví cá nhân', 3),
(7, 'Tài khoản Techcombank', 'BANK', 19400000.00, 'TCB 1903884210', 3),
(8, 'Quỹ dự phòng cá nhân', 'SAVING', 12000000.00, 'Tiết kiệm linh hoạt', 3);

INSERT IGNORE INTO category (
    category_id, category_name, category_code, flow_type, icon_color,
    monthly_quota, description, active, user_id
) VALUES
(1, 'Học phí và giáo dục', 'EDU-TUITION', 'EXPENSE', '#1d4ed8', 13000000.00, 'Đóng học phí đại học, lệ phí thi và tài liệu học tập', TRUE, NULL),
(2, 'Lương và trợ cấp thực tập', 'INC-SALARY', 'INCOME', '#15803d', 9000000.00, 'Tiền lương thực tập và thu nhập làm thêm hàng tháng', TRUE, NULL),
(3, 'Học bổng, khuyến học', 'INC-SCHOLARSHIP', 'INCOME', '#4338ca', 5000000.00, 'Học bổng khuyến khích học tập và trợ cấp nghiên cứu', TRUE, NULL),
(4, 'Nhà ở và sinh hoạt', 'EXP-HOUSING', 'EXPENSE', '#0f766e', 4000000.00, 'Tiền phòng trọ, phí quản lý và vệ sinh hàng tháng', TRUE, NULL),
(5, 'Điện, nước và internet', 'EXP-UTILITY', 'EXPENSE', '#b45309', 800000.00, 'Hóa đơn điện, nước sinh hoạt và cước internet cáp quang', TRUE, NULL),
(6, 'Ăn uống hàng ngày', 'EXP-FOOD', 'EXPENSE', '#ea580c', 3500000.00, 'Chi phí ăn uống, cà phê học nhóm và nhu yếu phẩm', TRUE, NULL),
(7, 'Y tế và bảo hiểm', 'EXP-HEALTH', 'EXPENSE', '#be123c', 1000000.00, 'Bảo hiểm y tế sinh viên, thuốc men và khám sức khỏe', TRUE, NULL),
(8, 'Thiết bị học tập', 'EXP-GEAR', 'EXPENSE', '#7c3aed', 2000000.00, 'Nâng cấp phần cứng, bàn phím, sách chuyên ngành', TRUE, NULL),
(9, 'Thiết kế giao diện tự do', 'INC-FREELANCE', 'INCOME', '#0891b2', 8000000.00, 'Thu nhập từ các dự án thiết kế tự do', TRUE, 3),
(10, 'Mua sắm thiết yếu', 'EXP-SHOPPING', 'EXPENSE', '#db2777', 2500000.00, 'Trang phục, đồ dùng cá nhân và quà tặng', TRUE, 3);

INSERT IGNORE INTO tasks (
    task_id, task_code, title, amount, flow_type, due_date, transaction_date,
    status, priority, evidence_image, evidence_note, description,
    category_id, wallet_id, user_id
) VALUES
(1, 'FIN-2026-001', 'Đóng học phí học kỳ 1 năm học 2026-2027', 12500000.00, 'EXPENSE', '2026-09-15', '2026-09-14',
 'COMPLETED', 'HIGH', 'uploads/evidence/bien-lai-hoc-phi-hk1-2026-2027.svg', 'Biên lai chuyển khoản VCB mã GD FT262490182941',
 'Hoàn tất học phí 18 tín chỉ HK1 năm học 2026-2027 đúng hạn quy định.', 1, 3, 1),
(2, 'FIN-2026-002', 'Nhận học bổng khuyến khích học tập HK1', 5000000.00, 'INCOME', '2026-10-05', '2026-10-05',
 'COMPLETED', 'MEDIUM', 'uploads/evidence/chung-tu-hoc-bong-2026.svg', 'Chứng từ giải ngân học bổng HB-24162004-01',
 'Học bổng loại Giỏi từ phòng Công tác Sinh viên chuyển vào tài khoản chính.', 3, 2, 1),
(3, 'FIN-2026-003', 'Gia hạn bảo hiểm y tế sinh viên 2026-2027', 884000.00, 'EXPENSE', '2026-10-20', '2026-10-19',
 'COMPLETED', 'HIGH', 'uploads/evidence/bien-lai-y-te-bhyt.svg', 'Biên lai BHYT sinh viên mã BHYT-26019822',
 'Đóng phí bảo hiểm y tế bắt buộc 12 tháng qua cổng thanh toán trường.', 7, 2, 1),
(4, 'FIN-2026-004', 'Chi phí ăn uống và sinh hoạt tháng 10', 2950000.00, 'EXPENSE', '2026-10-31', '2026-10-31',
 'COMPLETED', 'MEDIUM', 'uploads/evidence/evidence-default.svg', 'Tổng hợp sao kê ví tiền mặt tháng 10',
 'Chi tiêu ăn trưa tại căn tin, siêu thị mini và nhóm học.', 6, 1, 1),
(5, 'FIN-2026-005', 'Nhận lương thực tập lập trình Java tháng 11', 8500000.00, 'INCOME', '2026-11-05', '2026-11-05',
 'COMPLETED', 'HIGH', 'uploads/evidence/xac-nhan-luong-thuc-tap.svg', 'Ủy nhiệm chi lương thực tập tháng 11/2026',
 'Thu nhập trợ cấp thực tập Backend Java Spring Boot tại công ty.', 2, 2, 1),
(6, 'FIN-2026-006', 'Thanh toán tiền thuê phòng trọ tháng 11', 3800000.00, 'EXPENSE', '2026-11-10', '2026-11-09',
 'COMPLETED', 'HIGH', 'uploads/evidence/bien-lai-tien-tro-t12.svg', 'Phiếu thu tiền phòng trọ tháng 11',
 'Tiền phòng cố định, phí gửi xe tại khu vực Thủ Đức.', 4, 2, 1),
(7, 'FIN-2026-007', 'Đóng hóa đơn điện, nước, internet tháng 11', 590000.00, 'EXPENSE', '2026-11-15', '2026-11-14',
 'COMPLETED', 'MEDIUM', 'uploads/evidence/hoa-don-dien-nuoc-t12.svg', 'Biên lai điện tử EVN, VNPT tháng 11',
 'Thanh toán tự động tiền điện phòng trọ và cước internet.', 5, 2, 1),
(8, 'FIN-2026-008', 'Mua giáo trình Clean Architecture và ổ SSD sao lưu', 1450000.00, 'EXPENSE', '2026-11-25', '2026-11-25',
 'COMPLETED', 'LOW', 'uploads/evidence/evidence-default.svg', 'Hóa đơn nhà sách và linh kiện học tập',
 'Trang bị thêm tài liệu chuyên ngành và thiết bị lưu trữ đồ án.', 8, 1, 1),
(9, 'FIN-2026-009', 'Nhận lương thực tập lập trình Java tháng 12', 8500000.00, 'INCOME', '2026-12-05', '2026-12-05',
 'COMPLETED', 'HIGH', 'uploads/evidence/xac-nhan-luong-thuc-tap.svg', 'Xác nhận chuyển khoản lương PAY20261205091',
 'Tiền lương thực tập tháng 12 nhận qua tài khoản Vietcombank.', 2, 2, 1),
(10, 'FIN-2026-010', 'Thanh toán tiền thuê phòng trọ tháng 12', 3800000.00, 'EXPENSE', '2026-12-10', '2026-12-10',
 'COMPLETED', 'HIGH', 'uploads/evidence/bien-lai-tien-tro-t12.svg', 'Chuyển khoản tiền phòng trọ mã FT263350041209',
 'Thanh toán tiền thuê nhà và chi phí dịch vụ tháng 12/2026.', 4, 2, 1),
(11, 'FIN-2026-011', 'Thanh toán hóa đơn điện nước tháng 12', 620000.00, 'EXPENSE', '2026-12-18', NULL,
 'PENDING', 'MEDIUM', 'uploads/evidence/hoa-don-dien-nuoc-t12.svg', 'Thông báo cước kỳ 12/2026 mã PE0200192841',
 'Dự chi hóa đơn điện nước sinh hoạt và WiFi trước ngày 20/12.', 5, 2, 1),
(12, 'FIN-2026-012', 'Trích quỹ dự phòng học phí học kỳ 2', 4500000.00, 'EXPENSE', '2026-12-25', NULL,
 'PENDING', 'HIGH', 'uploads/evidence/evidence-default.svg', 'Kế hoạch tiết kiệm học phí HK2 2026-2027',
 'Chuyển khoản định kỳ từ lương thực tập sang sổ tiết kiệm học phí.', 1, 3, 1),
(13, 'ADM-2026-001', 'Thu nhập dự án phần mềm tháng 12', 15000000.00, 'INCOME', '2026-12-08', '2026-12-08',
 'COMPLETED', 'HIGH', 'uploads/evidence/xac-nhan-luong-thuc-tap.svg', 'Chứng từ thanh toán hợp đồng tháng 12',
 'Khoản thu triển khai hệ thống phần mềm.', 2, 5, 2),
(14, 'ADM-2026-002', 'Nâng cấp thiết bị làm việc cá nhân', 4200000.00, 'EXPENSE', '2026-12-12', '2026-12-12',
 'COMPLETED', 'MEDIUM', 'uploads/evidence/evidence-default.svg', 'Hóa đơn mua màn hình và phụ kiện',
 'Trang bị màn hình phụ phục vụ lập trình.', 8, 4, 2),
(15, 'DEMO-2026-001', 'Nhận lương thực tập UI Design tháng 11', 7800000.00, 'INCOME', '2026-11-05', '2026-11-05',
 'COMPLETED', 'HIGH', 'uploads/evidence/xac-nhan-luong-thuc-tap.svg', 'Chứng từ lương tháng 11 Techcombank',
 'Thanh toán trợ cấp thực tập đúng kỳ hạn.', 2, 7, 3),
(16, 'DEMO-2026-002', 'Hoàn thành dự án thiết kế Landing Page', 4500000.00, 'INCOME', '2026-11-18', '2026-11-18',
 'COMPLETED', 'HIGH', 'uploads/evidence/chung-tu-hoc-bong-2026.svg', 'Biên nhận chuyển khoản dự án thiết kế',
 'Thu nhập dự án tự do đợt 1 trong tháng 11.', 9, 7, 3),
(17, 'DEMO-2026-003', 'Thanh toán tiền phòng trọ tháng 11', 3400000.00, 'EXPENSE', '2026-11-10', '2026-11-10',
 'COMPLETED', 'HIGH', 'uploads/evidence/bien-lai-tien-tro-t12.svg', 'Phiếu thu phòng trọ tháng 11',
 'Tiền thuê phòng và phí dịch vụ chung.', 4, 7, 3),
(18, 'DEMO-2026-004', 'Chi tiêu ăn uống tháng 11', 2350000.00, 'EXPENSE', '2026-11-28', '2026-11-28',
 'COMPLETED', 'MEDIUM', 'uploads/evidence/evidence-default.svg', 'Tổng hợp chi tiêu ăn uống',
 'Chi phí ăn uống và đi lại trong tháng.', 6, 6, 3),
(19, 'DEMO-2026-005', 'Nhận lương thực tập UI Design tháng 12', 8200000.00, 'INCOME', '2026-12-05', '2026-12-05',
 'COMPLETED', 'HIGH', 'uploads/evidence/xac-nhan-luong-thuc-tap.svg', 'Biên lai nhận lương tháng 12',
 'Lương thực tập tháng 12 kèm thưởng chuyên cần.', 2, 7, 3),
(20, 'DEMO-2026-006', 'Thanh toán tiền phòng trọ tháng 12', 3400000.00, 'EXPENSE', '2026-12-10', '2026-12-10',
 'COMPLETED', 'HIGH', 'uploads/evidence/bien-lai-tien-tro-t12.svg', 'Chứng từ chuyển khoản phòng trọ tháng 12',
 'Thanh toán tiền thuê nhà tháng 12 đúng hạn.', 4, 7, 3),
(21, 'DEMO-2026-007', 'Mua sách chuyên ngành và đồ dùng cá nhân', 1250000.00, 'EXPENSE', '2026-12-20', NULL,
 'PENDING', 'LOW', 'uploads/evidence/evidence-default.svg', 'Kế hoạch mua sắm cuối tháng 12',
 'Chuẩn bị tài liệu học kỳ mới.', 10, 6, 3),
(22, 'DEMO-2026-008', 'Đóng học phí chứng chỉ thiết kế sản phẩm', 3200000.00, 'EXPENSE', '2026-12-26', NULL,
 'PENDING', 'HIGH', 'uploads/evidence/bien-lai-hoc-phi-hk1-2026-2027.svg', 'Lịch đóng lệ phí khóa học nâng cao',
 'Khoản đầu tư khóa học chuyên sâu cuối năm.', 1, 8, 3);
