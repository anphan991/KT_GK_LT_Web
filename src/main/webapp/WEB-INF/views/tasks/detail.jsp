<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <div style="margin-bottom:16px;display:flex;gap:10px;flex-wrap:wrap;justify-content:space-between;">
        <div style="display:flex;gap:10px;flex-wrap:wrap;">
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/tasks">Quay lại danh sách</a>
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/dashboard">Về trang tổng quan</a>
        </div>
        <div style="display:flex;gap:10px;flex-wrap:wrap;">
            <form method="post" action="${pageContext.request.contextPath}/tasks/toggle-status" style="margin:0;">
                <input type="hidden" name="id" value="${task.taskId}">
                <input type="hidden" name="backTo" value="detail">
                <button type="submit" class="btn-secondary-ui">
                    ${task.completed ? 'Chuyển về chờ thực hiện' : 'Đánh dấu hoàn thành'}
                </button>
            </form>
            <a class="btn-primary-ui" href="${pageContext.request.contextPath}/tasks/edit?id=${task.taskId}">Sửa nhiệm vụ</a>
            <a class="btn-danger-ui" href="${pageContext.request.contextPath}/tasks/delete?id=${task.taskId}">Xóa</a>
        </div>
    </div>

    <section class="detail-card">
        <div class="detail-two-col">
            <div>
                <div class="evidence-preview-card"
                     data-src="${pageContext.request.contextPath}/${task.safeEvidencePath}"
                     data-title="<c:out value='${task.title}'/>"
                     style="cursor:pointer;"
                     onclick="openEvidenceLightbox(this.dataset.src, this.dataset.title)">
                    <img src="${pageContext.request.contextPath}/${task.safeEvidencePath}"
                         alt="Hình minh chứng <c:out value='${task.title}'/>">
                </div>
                <div style="display:flex;gap:8px;margin-top:10px;">
                    <button type="button" class="btn-secondary-ui btn-sm-ui" style="flex:1;"
                            data-src="${pageContext.request.contextPath}/${task.safeEvidencePath}"
                            data-title="<c:out value='${task.title}'/>"
                            onclick="openEvidenceLightbox(this.dataset.src, this.dataset.title)">
                        Phóng to minh chứng
                    </button>
                    <a class="btn-secondary-ui btn-sm-ui" style="flex:1;" target="_blank"
                       href="${pageContext.request.contextPath}/${task.safeEvidencePath}">
                        Mở trong tab mới
                    </a>
                </div>

                <div style="margin-top:10px;padding:12px 14px;background:#f8fafc;border:1px solid #e2e8f0;border-radius:12px;font-size:13px;">
                    <div style="font-weight:700;color:#334155;margin-bottom:4px;">Tệp minh chứng trên hệ thống:</div>
                    <code style="word-break:break-all;color:#1d4ed8;"><c:out value="${task.safeEvidencePath}"/></code>
                    <c:if test="${not empty task.evidenceNote}">
                        <div style="margin-top:6px;color:#475569;">Ghi chú: <strong><c:out value="${task.evidenceNote}"/></strong></div>
                    </c:if>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/tasks/upload-evidence"
                      enctype="multipart/form-data"
                      style="margin-top:14px;padding:16px;border:1px dashed #93c5fd;border-radius:12px;background:#eff6ff;">
                    <input type="hidden" name="id" value="${task.taskId}">
                    <div style="font-weight:700;font-size:13.5px;color:#1e3a8a;margin-bottom:8px;">
                        Tải lên ảnh biên lai minh chứng mới
                    </div>
                    <div class="form-group-ui" style="margin-bottom:8px;">
                        <input type="file" name="evidenceFile" accept="image/*" required class="form-input-ui" style="padding:6px;background:#fff;">
                    </div>
                    <div class="form-group-ui" style="margin-bottom:10px;">
                        <input type="text" name="evidenceNote" maxlength="250" class="form-input-ui"
                               value="<c:out value='${task.evidenceNote}'/>" placeholder="Ghi chú biên lai, mã giao dịch...">
                    </div>
                    <button type="submit" class="btn-primary-ui" style="width:100%;">Lưu ảnh minh chứng</button>
                </form>
            </div>

            <div>
                <div style="display:flex;gap:8px;flex-wrap:wrap;margin-bottom:10px;">
                    <span class="badge-ui ${task.income ? 'badge-income' : 'badge-expense'}">
                        <c:out value="${task.flowLabel}"/>
                    </span>
                    <span class="badge-ui ${task.status == 'COMPLETED' ? 'badge-done' : (task.status == 'OVERDUE' ? 'badge-overdue' : 'badge-pending')}">
                        <c:out value="${task.statusLabel}"/>
                    </span>
                    <span class="badge-ui badge-neutral">Ưu tiên: <c:out value="${task.priorityLabel}"/></span>
                </div>

                <h1 style="margin:0 0 14px;font-size:26px;line-height:1.25;">
                    <c:out value="${task.title}"/>
                </h1>

                <div class="detail-meta-grid">
                    <div class="detail-meta-item">
                        <span>Mã nhiệm vụ</span>
                        <strong><code><c:out value="${task.taskCode}"/></code></strong>
                    </div>
                    <div class="detail-meta-item">
                        <span>Số tiền</span>
                        <strong class="num-tabular" style="color:${task.income ? '#047857' : '#b91c1c'};font-size:18px;">
                            ${task.income ? '+' : '-'} <c:out value="${task.formattedAmount}"/>
                        </strong>
                    </div>
                    <div class="detail-meta-item">
                        <span>Danh mục</span>
                        <strong>
                            <a style="color:#1d4ed8;text-decoration:none;"
                               href="${pageContext.request.contextPath}/categories/detail?id=${task.category.categoryId}">
                                <c:out value="${task.categoryName}"/>
                            </a>
                        </strong>
                    </div>
                    <div class="detail-meta-item">
                        <span>Nguồn tiền</span>
                        <strong><c:out value="${task.walletName}"/></strong>
                    </div>
                    <div class="detail-meta-item">
                        <span>Hạn thực hiện</span>
                        <strong class="num-tabular"><c:out value="${task.dueDate}"/></strong>
                    </div>
                    <div class="detail-meta-item">
                        <span>Ngày giao dịch thực tế</span>
                        <strong class="num-tabular"><c:out value="${not empty task.transactionDate ? task.transactionDate : 'Chưa ghi nhận'}"/></strong>
                    </div>
                </div>

                <div style="margin-top:20px;padding-top:18px;border-top:1px solid #e2e8f0;">
                    <h2 style="margin:0 0 8px;font-size:16px;color:#0f172a;">Mô tả chi tiết</h2>
                    <p style="margin:0;color:#475569;line-height:1.65;">
                        <c:out value="${not empty task.description ? task.description : 'Chưa có mô tả chi tiết cho nhiệm vụ này.'}"/>
                    </p>
                </div>
            </div>
        </div>
    </section>
</body>
</html>
