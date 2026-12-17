<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${empty pageTitle ? 'MyLedger | Quản lý tài chính cá nhân' : pageTitle}" /></title>
    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700;800&display=swap" rel="stylesheet" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=24162004_05" />
    <sitemesh:write property="head" />
</head>
<body class="user-body">
    <c:import url="/common/user/header.jsp" />

    <c:choose>
        <c:when test="${isHomePage}">
            <main class="site-landing-shell">
                <sitemesh:write property="body" />
            </main>
        </c:when>
        <c:otherwise>
            <main class="site-main-shell">
                <c:import url="/common/flash.jsp" />
                <sitemesh:write property="body" />
            </main>
        </c:otherwise>
    </c:choose>

    <c:import url="/common/user/footer.jsp" />

    <div id="lightboxModal" class="lightbox-modal" onclick="closeLightboxOnBackdrop(event)">
        <div class="lightbox-box">
            <div class="lightbox-head">
                <strong id="lightboxCaption">Hình ảnh minh chứng</strong>
                <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="closeLightbox()">Đóng</button>
            </div>
            <div class="lightbox-body">
                <img id="lightboxImage" src="" alt="Hình ảnh minh chứng" />
            </div>
        </div>
    </div>

    <script>
        function openEvidenceLightbox(src, caption) {
            var modal = document.getElementById('lightboxModal');
            var img = document.getElementById('lightboxImage');
            var title = document.getElementById('lightboxCaption');
            if (!modal || !img) { return; }
            img.src = src;
            if (title) {
                title.textContent = caption || 'Hình ảnh minh chứng';
            }
            modal.classList.add('open');
        }

        function openLightbox(src, caption) {
            openEvidenceLightbox(src, caption);
        }

        function closeLightbox() {
            var modal = document.getElementById('lightboxModal');
            if (modal) {
                modal.classList.remove('open');
            }
        }

        function closeLightboxOnBackdrop(evt) {
            if (evt && evt.target && evt.target.id === 'lightboxModal') {
                closeLightbox();
            }
        }

        document.addEventListener('keydown', function (evt) {
            if (evt.key === 'Escape') {
                closeLightbox();
            }
        });
    </script>
</body>
</html>
