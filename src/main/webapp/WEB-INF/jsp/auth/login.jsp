<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Login"/></jsp:include>
<div class="row justify-content-center">
    <div class="col-md-6 col-lg-5">
        <div class="card"><div class="card-body p-4">
            <h3 class="mb-3">Log in</h3>
            <c:if test="${param.error != null}"><div class="alert alert-danger">Invalid email or password, or the account is deactivated.</div></c:if>
            <c:if test="${param.logout != null}"><div class="alert alert-info">You have been logged out.</div></c:if>
            <form method="post" action="${ctx}/login">
                <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
                <div class="mb-3"><label class="form-label">Email</label><input type="email" name="username" class="form-control" required autofocus></div>
                <div class="mb-3"><label class="form-label">Password</label><input type="password" name="password" class="form-control" required></div>
                <button class="btn btn-primary w-100">Log in</button>
            </form>
            <c:if test="${oauthEnabled}">
                <hr><a class="btn btn-outline-dark w-100" href="${ctx}/oauth2/authorization/google">Continue with Google</a>
            </c:if>
            <p class="text-center mt-3 mb-0 small">No account? <a href="${ctx}/register">Register your organization</a></p>
        </div></div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
