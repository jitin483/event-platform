<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Error"/></jsp:include>
<div class="text-center py-5">
    <h1 class="display-3 fw-bold text-primary"><c:out value="${empty status ? 'Oops' : status}"/></h1>
    <p class="lead"><c:out value="${empty message ? 'Something went wrong.' : message}"/></p>
    <a href="${ctx}/" class="btn btn-primary">Back to home</a>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
