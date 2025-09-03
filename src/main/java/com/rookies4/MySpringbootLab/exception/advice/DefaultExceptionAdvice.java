package com.rookies4.MySpringbootLab.exception.advice;

import com.rookies4.MySpringbootLab.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class DefaultExceptionAdvice {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter KST_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss E a", Locale.KOREAN);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorObject> handleRSE(ResponseStatusException ex) {
        int status = ex.getStatusCode().value();
        ErrorObject body = new ErrorObject();
        body.setStatusCode(status);
        body.setMessage(ex.getReason());
        body.setTimestamp(LocalDateTime.now(KST).format(KST_FMT));
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorObject> handleBusiness(BusinessException ex) {
        ErrorObject body = new ErrorObject();
        body.setStatusCode(ex.getHttpStatus().value());
        body.setMessage(ex.getMessage());
        body.setTimestamp(LocalDateTime.now(KST).format(KST_FMT));
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(ex.getHttpStatus()).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", e.getMessage());
        result.put("httpStatus", HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public Object handleRuntimeException(RuntimeException e, WebRequest request) {
        log.error(e.getMessage(), e);
        if (e instanceof ResponseStatusException rse) { // ← 추가
            return handleRSE(rse);
        }
        if (isApiRequest(request)) {
            ErrorObject body = new ErrorObject();
            body.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            body.setMessage("Internal Server Error");
            body.setTimestamp(LocalDateTime.now(KST).format(KST_FMT));
            return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
        } else {
            ModelAndView mv = new ModelAndView();
            mv.setViewName("error/500");
            mv.addObject("error", e);
            return mv;
        }
    }

    private boolean isApiRequest(WebRequest request) {
        String path = request.getDescription(false);
        if (path != null && path.startsWith("uri=/api/")) return true;
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        ValidationErrorResponse resp =
                new ValidationErrorResponse(400, "Validation Failed", LocalDateTime.now(KST), errors);
        return ResponseEntity.badRequest().body(resp);
    }

    @Getter @Setter @AllArgsConstructor
    public static class ValidationErrorResponse {
        private int status;
        private String message;
        private LocalDateTime timestamp;
        private Map<String, String> errors;
    }
}
