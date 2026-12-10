package com.addon.eventplatform.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;

/** One place that turns every exception into a friendly page or flash message + logs it. */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public ModelAndView notFound(Exception ex) {
        log.warn("Not found: {}", ex.getMessage());
        return errorView(HttpStatus.NOT_FOUND, "The page or item you are looking for does not exist.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView forbidden(AccessDeniedException ex, HttpServletRequest req) {
        log.warn("Access denied for {} on {}: {}", req.getRemoteUser(), req.getRequestURI(), ex.getMessage());
        return errorView(HttpStatus.FORBIDDEN, "You do not have permission to access this resource.");
    }

    /** Expected problems: send the user back to the previous page with a message. */
    @ExceptionHandler(BusinessException.class)
    public String business(BusinessException ex, HttpServletRequest req) {
        log.info("Business rule violation: {}", ex.getMessage());
        return redirectBack(req, ex.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(HttpServletRequest req) {
        return redirectBack(req, "The uploaded file is too large (max 5 MB per file).");
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ModelAndView badRequest(Exception ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return errorView(HttpStatus.BAD_REQUEST, "The request was not valid.");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView unexpected(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error on {} {}", req.getMethod(), req.getRequestURI(), ex);
        return errorView(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on our side. Please try again later.");
    }

    private ModelAndView errorView(HttpStatus status, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("message", message);
        return mav;
    }

    /** Redirects to the path of the Referer (path only, so no open-redirect) with a flash error. */
    private String redirectBack(HttpServletRequest req, String message) {
        FlashMap flash = RequestContextUtils.getOutputFlashMap(req);
        flash.put("flashError", message);
        String target = "/";
        String referer = req.getHeader("Referer");
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                String path = uri.getRawPath();
                String ctx = req.getContextPath();
                if (path != null && !path.isBlank()) {
                    if (!ctx.isEmpty() && path.startsWith(ctx)) path = path.substring(ctx.length());
                    target = path + (uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "");
                }
            } catch (IllegalArgumentException ignored) {
                // fall back to "/"
            }
        }
        return "redirect:" + target;
    }
}
