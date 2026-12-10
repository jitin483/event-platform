<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:choose>
    <c:when test="${event.fontFamily == 'SERIF'}"><c:set var="fontCss" value="Georgia, 'Times New Roman', serif"/></c:when>
    <c:when test="${event.fontFamily == 'MONO'}"><c:set var="fontCss" value="'Courier New', monospace"/></c:when>
    <c:when test="${event.fontFamily == 'ROUNDED'}"><c:set var="fontCss" value="'Trebuchet MS', 'Segoe UI', sans-serif"/></c:when>
    <c:otherwise><c:set var="fontCss" value="system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif"/></c:otherwise>
</c:choose>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${event.name}"/></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        :root { --theme: <c:out value="${event.themeColor}"/>; }
        body { font-family: <c:out value="${fontCss}" escapeXml="false"/>; background:#f8f9fa; }
        .btn-theme { background: var(--theme); border-color: var(--theme); color:#fff; }
        .btn-theme:hover { filter: brightness(.9); color:#fff; }
        .text-theme { color: var(--theme); }
        .hero { background: var(--theme); color:#fff; padding: 5rem 0; background-size: cover; background-position: center; }
        .hero-overlay { background: linear-gradient(rgba(0,0,0,.45), rgba(0,0,0,.45)); }
        .modern-banner { max-height: 320px; width: 100%; object-fit: cover; border-radius: 1rem; }
        .section-title { color: var(--theme); border-left: 5px solid var(--theme); padding-left: .6rem; }
        .pre-line { white-space: pre-line; }
        .highlight { border-left: 4px solid var(--theme); background:#fff; padding:.6rem 1rem; border-radius:.4rem; }
        .navbar-brand img { height: 32px; margin-right: .5rem; }
    </style>
</head>
<body>
<c:if test="${preview}">
    <div class="alert alert-warning text-center mb-0 rounded-0">Preview mode - this is how your page will look. Registration is disabled here.
        <a class="ms-2" href="${ctx}/org/events/${event.id}/landing">Back to builder</a></div>
</c:if>
<c:if test="${event.status == 'CANCELLED'}"><div class="alert alert-danger text-center mb-0 rounded-0">This event has been cancelled.</div></c:if>

<nav class="navbar navbar-light bg-white border-bottom sticky-top">
    <div class="container">
        <span class="navbar-brand fw-bold text-theme">
            <c:if test="${not empty event.logoPath}"><img src="${ctx}/uploads/${event.logoPath}" alt=""></c:if><c:out value="${event.name}"/></span>
        <a href="#register" class="btn btn-theme btn-sm">Register</a>
    </div>
</nav>

<c:choose>
<c:when test="${event.layout == 'MODERN'}">
    <div class="container pt-4">
        <c:if test="${not empty event.bannerPath}"><img src="${ctx}/uploads/${event.bannerPath}" class="modern-banner mb-4" alt=""></c:if>
        <div class="text-center mb-4">
            <h1 class="fw-bold text-theme"><c:out value="${event.headline}"/></h1>
            <p class="lead text-muted"><c:out value="${event.tagline}"/></p>
            <p><span class="badge bg-dark"><c:out value="${event.dateDisplay}"/></span> <span class="badge bg-dark"><c:out value="${event.timeDisplay}"/></span>
               <span class="badge bg-dark"><c:out value="${event.online ? 'Online' : event.venue}"/></span></p>
        </div>
    </div>
</c:when>
<c:otherwise>
    <div class="hero" <c:if test="${not empty event.bannerPath}">style="background-image:url('${ctx}/uploads/${event.bannerPath}')"</c:if>>
        <div class="<c:if test='${not empty event.bannerPath}'>hero-overlay</c:if> py-5">
            <div class="container text-center py-4">
                <h1 class="display-4 fw-bold"><c:out value="${event.headline}"/></h1>
                <p class="lead"><c:out value="${event.tagline}"/></p>
                <p class="mb-0"><c:out value="${event.dateDisplay}"/> &middot; <c:out value="${event.timeDisplay}"/> &middot; <c:out value="${event.online ? 'Online' : event.venue}"/></p>
            </div>
        </div>
    </div>
</c:otherwise>
</c:choose>

<div class="container py-4">
    <div class="row g-4">
        <div class="col-lg-7">
            <c:if test="${not empty event.highlightList}">
                <div class="mb-4"><h4 class="section-title mb-3">Highlights</h4>
                    <c:forEach var="h" items="${event.highlightList}"><div class="highlight mb-2"><c:out value="${h}"/></div></c:forEach></div>
            </c:if>
            <c:forEach var="s" items="${event.sections}">
                <section class="mb-4" id="sec${s.id}">
                    <h4 class="section-title mb-3"><c:out value="${s.title}"/></h4>
                    <c:if test="${not empty s.imagePath}"><img src="${ctx}/uploads/${s.imagePath}" class="img-fluid rounded mb-3" alt=""></c:if>
                    <div class="pre-line"><c:out value="${s.content}"/></div>
                </section>
            </c:forEach>
        </div>

        <div class="col-lg-5" id="register">
            <div class="card shadow-sm" style="position:sticky; top:80px;">
                <div class="card-body p-4">
                    <h4 class="text-theme mb-1">Register now</h4>
                    <p class="text-muted small">Free registration &middot; Organized by <c:out value="${event.organization.organizationName}"/></p>
                    <c:if test="${totalRemaining != null}"><p class="small"><strong>${totalRemaining}</strong> seats remaining</p></c:if>

                    <c:choose>
                    <c:when test="${not empty closedReason && !preview}">
                        <div class="alert alert-secondary mb-0"><c:out value="${closedReason}"/></div>
                    </c:when>
                    <c:otherwise>
                        <c:if test="${not empty formError}"><div class="alert alert-danger"><c:out value="${formError}"/></div></c:if>
                        <form method="post" action="${ctx}/event/${event.slug}/register" novalidate>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <div class="mb-3">
                                <label class="form-label fw-semibold">Ticket category *</label>
                                <c:forEach var="t" items="${tickets}">
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="ticketId" id="t${t.id}" value="${t.id}"
                                               ${selectedTicket == t.id ? 'checked' : ''} ${t.soldOut ? 'disabled' : ''}>
                                        <label class="form-check-label" for="t${t.id}"><c:out value="${t.name}"/>
                                            <small class="text-muted">- <c:choose><c:when test="${t.soldOut}">sold out</c:when><c:otherwise>${t.remaining} left</c:otherwise></c:choose></small></label>
                                    </div>
                                </c:forEach>
                                <c:if test="${not empty ticketError}"><div class="text-danger small"><c:out value="${ticketError}"/></div></c:if>
                            </div>

                            <c:forEach var="f" items="${event.formFields}">
                                <c:set var="val" value="${values[f.id]}"/>
                                <div class="mb-3">
                                    <label class="form-label fw-semibold"><c:out value="${f.label}"/><c:if test="${f.required}"> *</c:if></label>
                                    <c:choose>
                                        <c:when test="${f.fieldType == 'TEXTAREA'}">
                                            <textarea name="f_${f.id}" rows="3" class="form-control ${not empty fieldErrors[f.id] ? 'is-invalid' : ''}"
                                                ${f.required ? 'required' : ''} <c:if test="${f.maxRule != null}">maxlength="${f.maxRule}"</c:if>><c:out value="${val}"/></textarea>
                                        </c:when>
                                        <c:when test="${f.fieldType == 'DROPDOWN'}">
                                            <select name="f_${f.id}" class="form-select ${not empty fieldErrors[f.id] ? 'is-invalid' : ''}" ${f.required ? 'required' : ''}>
                                                <option value="">-- Select --</option>
                                                <c:forEach var="o" items="${f.optionList}"><option value="<c:out value='${o}'/>" ${val == o ? 'selected' : ''}><c:out value="${o}"/></option></c:forEach>
                                            </select>
                                        </c:when>
                                        <c:when test="${f.fieldType == 'RADIO'}">
                                            <c:forEach var="o" items="${f.optionList}" varStatus="os">
                                                <div class="form-check"><input class="form-check-input" type="radio" name="f_${f.id}" id="f${f.id}_${os.index}" value="<c:out value='${o}'/>" ${val == o ? 'checked' : ''}>
                                                    <label class="form-check-label" for="f${f.id}_${os.index}"><c:out value="${o}"/></label></div>
                                            </c:forEach>
                                        </c:when>
                                        <c:when test="${f.fieldType == 'CHECKBOX'}">
                                            <c:forEach var="o" items="${f.optionList}" varStatus="os">
                                                <div class="form-check"><input class="form-check-input" type="checkbox" name="f_${f.id}" id="f${f.id}_${os.index}" value="<c:out value='${o}'/>" ${fn:contains(val, o) ? 'checked' : ''}>
                                                    <label class="form-check-label" for="f${f.id}_${os.index}"><c:out value="${o}"/></label></div>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <c:set var="inputType" value="${f.fieldType == 'EMAIL' ? 'email' : (f.fieldType == 'PHONE' ? 'tel' : (f.fieldType == 'NUMBER' ? 'number' : (f.fieldType == 'DATE' ? 'date' : 'text')))}"/>
                                            <input type="${inputType}" name="f_${f.id}" value="<c:out value='${val}'/>" class="form-control ${not empty fieldErrors[f.id] ? 'is-invalid' : ''}"
                                                ${f.required ? 'required' : ''}
                                                <c:if test="${f.fieldType == 'NUMBER'}"><c:if test="${f.minRule != null}">min="${f.minRule}"</c:if> <c:if test="${f.maxRule != null}">max="${f.maxRule}"</c:if> step="any"</c:if>
                                                <c:if test="${f.fieldType == 'TEXT'}"><c:if test="${f.maxRule != null}">maxlength="${f.maxRule}"</c:if></c:if>>
                                        </c:otherwise>
                                    </c:choose>
                                    <c:if test="${not empty fieldErrors[f.id]}"><div class="text-danger small d-block"><c:out value="${fieldErrors[f.id]}"/></div></c:if>
                                </div>
                            </c:forEach>
                            <button class="btn btn-theme w-100 btn-lg" ${preview ? 'disabled' : ''}>Complete registration</button>
                        </form>
                    </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</div>
<footer class="text-center text-muted py-3 border-top bg-white small">Powered by EventHub</footer>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
