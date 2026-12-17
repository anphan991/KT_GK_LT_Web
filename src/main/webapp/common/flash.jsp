<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty flashSuccess}">
    <div class="alert-banner alert-success" role="status">
        <c:out value="${flashSuccess}"/>
    </div>
</c:if>
<c:if test="${not empty flashError}">
    <div class="alert-banner alert-danger" role="alert">
        <c:out value="${flashError}"/>
    </div>
</c:if>
<c:if test="${not empty flashWarning}">
    <div class="alert-banner alert-warning" role="alert">
        <c:out value="${flashWarning}"/>
    </div>
</c:if>
<c:if test="${not empty flashInfo}">
    <div class="alert-banner alert-info" role="status">
        <c:out value="${flashInfo}"/>
    </div>
</c:if>
