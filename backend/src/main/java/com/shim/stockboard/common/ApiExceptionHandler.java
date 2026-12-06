package com.shim.stockboard.common;

import com.shim.stockboard.portfolio.application.DuplicateHoldingException;
import com.shim.stockboard.portfolio.application.HoldingNotFoundException;
import com.shim.stockboard.portfolio.domain.InvalidHoldingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 도메인 예외를 RFC 9457 Problem Details 응답으로 바꾼다.
 * 요청 검증 실패(400) 같은 Spring MVC 표준 예외는 spring.mvc.problemdetails.enabled 가 처리한다.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(HoldingNotFoundException.class)
    ProblemDetail handleNotFound(HoldingNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "보유 종목 없음", ex.getMessage());
    }

    @ExceptionHandler(DuplicateHoldingException.class)
    ProblemDetail handleDuplicate(DuplicateHoldingException ex) {
        return problem(HttpStatus.CONFLICT, "중복 종목", ex.getMessage());
    }

    @ExceptionHandler(InvalidHoldingException.class)
    ProblemDetail handleInvalid(InvalidHoldingException ex) {
        return problem(HttpStatus.BAD_REQUEST, "잘못된 요청", ex.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
