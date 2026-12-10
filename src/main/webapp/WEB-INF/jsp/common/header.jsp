<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.title}"/> | EventHub</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/app.css" rel="stylesheet">
</head>
<body class="bg-light d-flex flex-column min-vh-100">
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${ctx}/">EventHub</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav"><span class="navbar-toggler-icon"></span></button>
        <div class="collapse navbar-collapse" id="nav">
            <ul class="navbar-nav me-auto">
                <c:if test="${pageContext.request.isUserInRole('ORG')}">
                    <li class="nav-item"><a class="nav-link" href="${ctx}/org/dashboard">Dashboard</a></li>
                    <li class="nav-item"><a class="nav-link" href="${ctx}/org/events">My Events</a></li>
                    <li class="nav-item"><a class="nav-link" href="${ctx}/org/events/new">+ New Event</a></li>
                </c:if>
                <c:if test="${pageContext.request.isUserInRole('ADMIN')}">
                    <li class="nav-item"><a class="nav-link" href="${ctx}/admin">Admin Panel</a></li>
                </c:if>
            </ul>
            <ul class="navbar-nav align-items-lg-center gap-lg-2">
                <c:choose>
                    <c:when test="${not empty pageContext.request.userPrincipal}">
                        <li class="nav-item text-white-50 small"><c:out value="${pageContext.request.userPrincipal.name}"/></li>
                        <li class="nav-item">
                            <form method="post" action="${ctx}/logout" class="d-inline">
                                <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
                                <button class="btn btn-sm btn-outline-light">Logout</button>
                            </form>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item"><a class="nav-link" href="${ctx}/login">Login</a></li>
                        <li class="nav-item"><a class="btn btn-sm btn-light" href="${ctx}/register">Sign up</a></li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
<main class="container py-4 flex-grow-1">
<c:if test="${not empty flashSuccess}">
    <div class="alert alert-success alert-dismissible fade show"><c:out value="${flashSuccess}"/><button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
</c:if>
<c:if test="${not empty flashError}">
    <div class="alert alert-danger alert-dismissible fade show"><c:out value="${flashError}"/><button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
</c:if>
