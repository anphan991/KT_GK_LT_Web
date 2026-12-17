<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card" style="max-width:800px;">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:18px;flex-wrap:wrap;">
            <div>
                <h1 style="margin:0 0 4px;"><c:out value="${editMode ? 'Cập nhật nhiệm vụ tài chính' : 'Thêm nhiệm vụ tài chính mới'}"/></h1>
                <p class="auth-subtitle" style="margin:0;">Nhập thông tin giao dịch, hạn thực hiện và ảnh biên lai đính kèm.</p>
            </div>
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/tasks">Quay lại danh sách</a>
        </div>

        <c:if test="${not empty errorMessage}">
            <div class="alert-banner alert-danger" role="alert"><c:out value="${errorMessage}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/tasks/save" enctype="multipart/form-data">
            <c:if test="${editMode}">
                <input type="hidden" name="taskId" value="${taskForm.taskId}">
            </c:if>
            <input type="hidden" name="existingEvidence" value="<c:out value='${taskForm.safeEvidencePath}'/>">

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="title">Tiêu đề nhiệm vụ</label>
                    <input class="form-input-ui" id="title" name="title" type="text" maxlength="200" required
                           value="<c:out value='${taskForm.title}'/>"
                           placeholder="Ví dụ: Đóng học phí học kỳ 1 năm học 2026-2027">
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="taskCode">Mã nhiệm vụ (để trống tự tạo)</label>
                    <input class="form-input-ui" id="taskCode" name="taskCode" type="text" maxlength="30"
                           value="<c:out value='${taskForm.taskCode}'/>" placeholder="FIN-2026-xxx">
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="categoryId">Danh mục</label>
                    <select class="form-select-ui" id="categoryId" name="categoryId" required>
                        <option value="">Chọn danh mục...</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.categoryId}"
                                    data-flow="<c:out value='${cat.flowType}'/>"
                                    ${taskForm.category != null and taskForm.category.categoryId == cat.categoryId ? 'selected' : ''}>
                                <c:out value="${cat.categoryName}"/> (${cat.flowLabel})
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="walletId">Nguồn tiền liên kết</label>
                    <select class="form-select-ui" id="walletId" name="walletId">
                        <option value="">Chưa gán ví cụ thể</option>
                        <c:forEach var="w" items="${wallets}">
                            <option value="${w.walletId}"
                                    ${taskForm.wallet != null and taskForm.wallet.walletId == w.walletId ? 'selected' : ''}>
                                <c:out value="${w.walletName}"/> (${w.formattedBalance})
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="amount">Số tiền (VNĐ)</label>
                    <input class="form-input-ui" id="amount" name="amount" type="number" min="1000" step="1000" required
                           value="<c:out value='${taskForm.amount != null ? taskForm.amount.longValue() : 0}'/>">
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="flowType">Loại dòng tiền</label>
                    <select class="form-select-ui" id="flowType" name="flowType">
                        <option value="EXPENSE" ${taskForm.flowType == 'EXPENSE' ? 'selected' : ''}>Chi tiêu</option>
                        <option value="INCOME" ${taskForm.flowType == 'INCOME' ? 'selected' : ''}>Thu nhập</option>
                    </select>
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="dueDate">Hạn thực hiện</label>
                    <input class="form-input-ui" id="dueDate" name="dueDate" type="date" required
                           value="<c:out value='${taskForm.dueDate}'/>">
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="transactionDate">Ngày giao dịch thực tế</label>
                    <input class="form-input-ui" id="transactionDate" name="transactionDate" type="date"
                           value="<c:out value='${taskForm.transactionDate}'/>">
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="status">Trạng thái</label>
                    <select class="form-select-ui" id="status" name="status">
                        <option value="PENDING" ${taskForm.status == 'PENDING' ? 'selected' : ''}>Chờ thực hiện</option>
                        <option value="COMPLETED" ${taskForm.status == 'COMPLETED' ? 'selected' : ''}>Đã hoàn thành</option>
                        <option value="OVERDUE" ${taskForm.status == 'OVERDUE' ? 'selected' : ''}>Quá hạn</option>
                    </select>
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="priority">Mức ưu tiên</label>
                    <select class="form-select-ui" id="priority" name="priority">
                        <option value="HIGH" ${taskForm.priority == 'HIGH' ? 'selected' : ''}>Cao</option>
                        <option value="MEDIUM" ${taskForm.priority == 'MEDIUM' ? 'selected' : ''}>Trung bình</option>
                        <option value="LOW" ${taskForm.priority == 'LOW' ? 'selected' : ''}>Thấp</option>
                    </select>
                </div>
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="evidenceNote">Ghi chú minh chứng, mã giao dịch</label>
                <input class="form-input-ui" id="evidenceNote" name="evidenceNote" type="text" maxlength="250"
                       value="<c:out value='${taskForm.evidenceNote}'/>"
                       placeholder="Ví dụ: Biên lai chuyển tiền VCB mã FT262490182941">
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="description">Mô tả chi tiết</label>
                <textarea class="form-input-ui" id="description" name="description" rows="3" maxlength="500"
                          style="height:auto;padding-top:10px;padding-bottom:10px;"
                          placeholder="Ghi chú thêm về khoản thu chi hoặc mục đích thanh toán..."><c:out value="${taskForm.description}"/></textarea>
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="evidenceFile">Hình ảnh minh chứng</label>
                <div style="display:flex;gap:14px;align-items:center;flex-wrap:wrap;margin-bottom:10px;">
                    <img id="evidenceLivePreview" src="${pageContext.request.contextPath}/${taskForm.safeEvidencePath}" alt="Minh chứng hiện tại"
                         style="width:126px;height:82px;object-fit:cover;border-radius:10px;border:1px solid #cbd5e1;">
                    <div style="font-size:13px;color:#475569;">
                        Đường dẫn lưu trên web: <code><c:out value="${taskForm.safeEvidencePath}"/></code>
                    </div>
                </div>
                <input class="form-input-ui" id="evidenceFile" name="evidenceFile" type="file" accept="image/*" style="padding:7px;">
            </div>

            <div style="display:flex;gap:12px;justify-content:flex-end;margin-top:18px;">
                <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/tasks">Hủy bỏ</a>
                <button class="btn-primary-ui" type="submit">
                    <c:out value="${editMode ? 'Lưu thay đổi' : 'Tạo nhiệm vụ mới'}"/>
                </button>
            </div>
        </form>
    </section>

    <script>
        (function () {
            var catSelect = document.getElementById('categoryId');
            var flowSelect = document.getElementById('flowType');
            if (catSelect && flowSelect) {
                catSelect.addEventListener('change', function () {
                    var selected = catSelect.options[catSelect.selectedIndex];
                    var flow = selected ? selected.getAttribute('data-flow') : null;
                    if (flow) { flowSelect.value = flow; }
                });
            }
            var fileInput = document.getElementById('evidenceFile');
            var preview = document.getElementById('evidenceLivePreview');
            if (fileInput && preview) {
                fileInput.addEventListener('change', function () {
                    if (fileInput.files && fileInput.files[0]) {
                        preview.src = URL.createObjectURL(fileInput.files[0]);
                    }
                });
            }
        })();
    </script>
</body>
</html>
