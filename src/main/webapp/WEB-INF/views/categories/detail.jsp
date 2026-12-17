<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <div style="margin-bottom:16px;display:flex;gap:10px;flex-wrap:wrap;justify-content:space-between;">
        <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/categories">Quay lại danh sách danh mục</a>
        <div style="display:flex;gap:10px;flex-wrap:wrap;">
            <a class="btn-primary-ui" href="${pageContext.request.contextPath}/categories/edit?id=${categoryItem.categoryId}">Sửa danh mục</a>
            <a class="btn-danger-ui" href="${pageContext.request.contextPath}/categories/delete?id=${categoryItem.categoryId}">Xóa</a>
        </div>
    </div>

    <section class="finance-panel">
        <div class="finance-panel-header">
            <div class="finance-panel-title">
                <h2 style="display:flex;align-items:center;gap:10px;">
                    <span class="color-swatch-dot" style="background:<c:out value='${categoryItem.iconColor}'/>;"></span>
                    <c:out value="${categoryItem.categoryName}"/>
                </h2>
                <p>
                    Mã: <code><c:out value="${categoryItem.categoryCode}"/></code>,
                    đã sử dụng <strong class="num-tabular"><c:out value="${categoryItem.formattedUsedAmount}"/></strong>
                    trên định mức <strong class="num-tabular"><c:out value="${categoryItem.formattedQuota}"/></strong>
                    (${categoryItem.usagePercent}%)
                </p>
            </div>
            <span class="badge-ui ${categoryItem.flowType == 'INCOME' ? 'badge-income' : 'badge-expense'}">
                <c:out value="${categoryItem.flowLabel}"/>
            </span>
        </div>

        <div style="padding:16px 22px;border-bottom:1px solid #e2e8f0;color:#475569;font-size:14px;">
            <strong>Mô tả:</strong>
            <c:out value="${not empty categoryItem.description ? categoryItem.description : 'Chưa có mô tả.'}"/>
        </div>

        <div class="finance-table-wrap">
            <table class="finance-table">
                <thead>
                    <tr>
                        <th>Mã nhiệm vụ</th>
                        <th>Tiêu đề nhiệm vụ</th>
                        <th>Hạn thực hiện</th>
                        <th>Số tiền</th>
                        <th>Trạng thái</th>
                        <th>Chi tiết</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty categoryTasks}">
                            <tr><td colspan="6" style="text-align:center;color:#64748b;padding:28px;">Chưa có nhiệm vụ nào thuộc danh mục này.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="t" items="${categoryTasks}">
                                <tr>
                                    <td><code><c:out value="${t.taskCode}"/></code></td>
                                    <td>
                                        <a style="color:#1d4ed8;font-weight:700;text-decoration:none;"
                                           href="${pageContext.request.contextPath}/tasks/detail?id=${t.taskId}">
                                            <c:out value="${t.title}"/>
                                        </a>
                                    </td>
                                    <td class="num-tabular"><c:out value="${t.dueDate}"/></td>
                                    <td class="num-tabular"><strong><c:out value="${t.formattedAmount}"/></strong></td>
                                    <td><span class="badge-ui ${t.status == 'COMPLETED' ? 'badge-done' : 'badge-pending'}"><c:out value="${t.statusLabel}"/></span></td>
                                    <td><a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/tasks/detail?id=${t.taskId}">Xem</a></td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </section>
</body>
</html>
