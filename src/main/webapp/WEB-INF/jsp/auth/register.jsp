<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Register"/></jsp:include>
<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="card"><div class="card-body p-4">
            <h3 class="mb-3">Register your organization</h3>
            <form:form modelAttribute="form" action="${ctx}/register" method="post" enctype="multipart/form-data">
                <div class="mb-3"><label class="form-label">Organization name *</label>
                    <form:input path="organizationName" cssClass="form-control"/><form:errors path="organizationName" cssClass="text-danger small"/></div>
                <div class="row">
                    <div class="col-md-6 mb-3"><label class="form-label">Email *</label>
                        <form:input path="email" type="email" cssClass="form-control"/><form:errors path="email" cssClass="text-danger small"/></div>
                    <div class="col-md-6 mb-3"><label class="form-label">Phone *</label>
                        <form:input path="phone" type="tel" cssClass="form-control"/><form:errors path="phone" cssClass="text-danger small"/></div>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3"><label class="form-label">Password *</label>
                        <form:password path="password" cssClass="form-control"/><form:errors path="password" cssClass="text-danger small"/></div>
                    <div class="col-md-6 mb-3"><label class="form-label">Confirm password *</label>
                        <form:password path="confirmPassword" cssClass="form-control"/><form:errors path="confirmPassword" cssClass="text-danger small"/></div>
                </div>
                <div class="mb-3"><label class="form-label">Description</label>
                    <form:textarea path="description" rows="3" cssClass="form-control"/><form:errors path="description" cssClass="text-danger small"/></div>
                <div class="mb-3"><label class="form-label">Logo (PNG/JPG, max 5 MB)</label>
                    <input type="file" name="logo" accept="image/*" class="form-control"></div>
                <button class="btn btn-primary w-100">Create account</button>
            </form:form>
        </div></div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
