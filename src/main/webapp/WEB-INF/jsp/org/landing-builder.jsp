<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Landing page builder"/></jsp:include>
<c:set var="base" value="${ctx}/org/events/${event.id}"/>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">Landing page builder <small class="text-muted fs-6">- <c:out value="${event.name}"/></small></h3>
    <div class="d-flex gap-2"><a href="${base}/preview" target="_blank" class="btn btn-outline-primary">Preview</a><a href="${base}" class="btn btn-outline-secondary">Back</a></div>
</div>

<div class="card mb-4"><div class="card-header bg-white fw-semibold">Appearance</div><div class="card-body">
<form method="post" action="${base}/landing/appearance" enctype="multipart/form-data">
    <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
    <div class="row">
        <div class="col-md-6 mb-3"><label class="form-label">Page heading *</label><input name="headline" class="form-control" maxlength="200" required value="<c:out value='${event.headline}'/>"></div>
        <div class="col-md-6 mb-3"><label class="form-label">Tagline</label><input name="tagline" class="form-control" maxlength="250" value="<c:out value='${event.tagline}'/>"></div>
    </div>
    <div class="mb-3"><label class="form-label">Highlights (one per line)</label><textarea name="highlights" rows="3" class="form-control" maxlength="2000"><c:out value="${event.highlights}"/></textarea></div>
    <div class="row">
        <div class="col-md-3 mb-3"><label class="form-label">Theme color</label><input type="color" name="themeColor" class="form-control form-control-color w-100" value="${event.themeColor}"></div>
        <div class="col-md-3 mb-3"><label class="form-label">Font</label>
            <select name="fontFamily" class="form-select">
                <option value="SANS" ${event.fontFamily == 'SANS' ? 'selected' : ''}>Modern Sans</option>
                <option value="SERIF" ${event.fontFamily == 'SERIF' ? 'selected' : ''}>Classic Serif</option>
                <option value="ROUNDED" ${event.fontFamily == 'ROUNDED' ? 'selected' : ''}>Friendly Rounded</option>
                <option value="MONO" ${event.fontFamily == 'MONO' ? 'selected' : ''}>Monospace</option></select></div>
        <div class="col-md-3 mb-3"><label class="form-label">Template</label>
            <select name="layout" class="form-select">
                <option value="CLASSIC" ${event.layout == 'CLASSIC' ? 'selected' : ''}>Classic (full-width hero)</option>
                <option value="MODERN" ${event.layout == 'MODERN' ? 'selected' : ''}>Modern (card banner)</option></select></div>
        <div class="col-md-3 mb-3"><label class="form-label">Banner image</label><input type="file" name="banner" accept="image/*" class="form-control"></div>
    </div>
    <button class="btn btn-primary">Save appearance</button>
</form></div></div>

<h5 class="mb-3">Sections <small class="text-muted">(shown in this order on the public page)</small></h5>
<c:forEach var="s" items="${event.sections}" varStatus="st">
<form method="post" action="${base}/landing/sections/${s.id}" enctype="multipart/form-data" class="card mb-3">
    <div class="card-body">
        <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
        <div class="d-flex justify-content-between mb-2"><span class="badge bg-secondary">${s.type.label}</span><span class="text-muted small">#${st.index + 1}</span></div>
        <div class="mb-2"><label class="form-label small">Title</label><input name="title" class="form-control" maxlength="150" required value="<c:out value='${s.title}'/>"></div>
        <div class="mb-2"><label class="form-label small">Content (plain text, line breaks are kept)</label><textarea name="content" rows="4" class="form-control" maxlength="5000"><c:out value="${s.content}"/></textarea></div>
        <div class="row align-items-center mb-2">
            <div class="col-md-6"><label class="form-label small">Image (optional)</label><input type="file" name="image" accept="image/*" class="form-control form-control-sm"></div>
            <c:if test="${not empty s.imagePath}">
                <div class="col-md-6"><img src="${ctx}/uploads/${s.imagePath}" class="thumb" alt="">
                    <div class="form-check d-inline-block ms-2"><input class="form-check-input" type="checkbox" name="removeImage" value="true" id="rm${s.id}"><label class="form-check-label small" for="rm${s.id}">Remove image</label></div></div>
            </c:if>
        </div>
        <div class="d-flex flex-wrap gap-2">
            <button class="btn btn-sm btn-primary">Save</button>
            <button class="btn btn-sm btn-outline-secondary" formaction="${base}/landing/sections/${s.id}/move?dir=up" ${st.first ? 'disabled' : ''}>&uarr; Up</button>
            <button class="btn btn-sm btn-outline-secondary" formaction="${base}/landing/sections/${s.id}/move?dir=down" ${st.last ? 'disabled' : ''}>&darr; Down</button>
            <button class="btn btn-sm btn-outline-danger ms-auto" formaction="${base}/landing/sections/${s.id}/delete" onclick="return confirm('Remove this section?');">Remove</button>
        </div>
    </div>
</form>
</c:forEach>
<c:if test="${empty event.sections}"><div class="alert alert-info">No sections yet. Add one below.</div></c:if>

<div class="card"><div class="card-header bg-white fw-semibold">Add a section</div><div class="card-body">
<form method="post" action="${base}/landing/sections">
    <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
    <div class="row">
        <div class="col-md-4 mb-3"><label class="form-label">Type</label>
            <select name="type" class="form-select"><c:forEach var="t" items="${sectionTypes}"><option value="${t}">${t.label}</option></c:forEach></select></div>
        <div class="col-md-8 mb-3"><label class="form-label">Title</label><input name="title" class="form-control" maxlength="150" required></div>
    </div>
    <div class="mb-3"><label class="form-label">Content</label><textarea name="content" rows="3" class="form-control" maxlength="5000"></textarea></div>
    <button class="btn btn-success">Add section</button>
</form></div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
