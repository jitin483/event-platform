<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Home"/></jsp:include>
<div class="p-5 mb-4 bg-white rounded-3 shadow-sm text-center">
    <h1 class="display-5 fw-bold">Create events. Collect registrations. Free.</h1>
    <p class="lead text-muted">Build a landing page, design your registration form and share a public link in minutes.</p>
    <c:if test="${empty pageContext.request.userPrincipal}">
        <a class="btn btn-primary btn-lg me-2" href="${ctx}/register">Get started</a>
        <a class="btn btn-outline-primary btn-lg" href="${ctx}/login">Log in</a>
    </c:if>
</div>
<h4 class="mb-3">Upcoming public events</h4>
<div class="row g-3">
    <c:forEach var="e" items="${events}">
        <div class="col-md-6 col-lg-4">
            <div class="card h-100">
                <c:if test="${not empty e.bannerPath}"><img src="${ctx}/uploads/${e.bannerPath}" class="card-img-top" style="height:160px;object-fit:cover" alt=""></c:if>
                <div class="card-body">
                    <span class="badge bg-secondary"><c:out value="${e.category}"/></span>
                    <h5 class="card-title mt-2"><c:out value="${e.name}"/></h5>
                    <p class="text-muted small mb-2"><c:out value="${e.dateDisplay}"/> &middot; <c:out value="${e.venue}"/></p>
                    <a href="${ctx}/event/${e.slug}" class="btn btn-sm btn-primary">View &amp; register</a>
                </div>
            </div>
        </div>
    </c:forEach>
    <c:if test="${empty events}"><p class="text-muted">No public events yet.</p></c:if>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
