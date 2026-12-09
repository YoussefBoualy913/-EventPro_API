package com.eventpro.exception;


import com.eventpro.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(EvenementNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEvenementNotFoundException(EvenementNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e, HttpServletRequest request) {

        return build(HttpStatus.BAD_REQUEST,e.getMessage(),request);
    }

    @ExceptionHandler(PaiementException.class)
    public ResponseEntity<ErrorResponse> handlePaiementException(PaiementException e, HttpServletRequest request) {

        return build(HttpStatus.BAD_REQUEST,e.getMessage(),request);
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleReservationNotFoundException(ReservationNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFoundException(ClientNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExistsException(EmailAlreadyExistsException e, HttpServletRequest request) {

        return build(HttpStatus.CONFLICT,e.getMessage(),request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(BadCredentialsException e, HttpServletRequest request) {

        return build(HttpStatus.BAD_REQUEST,e.getMessage(),request);
    }

    @ExceptionHandler(OrganisateurNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleOrganisateurNotFoundException(OrganisateurNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(PromotionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePromotionNotFoundException(PromotionNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(ticketCategoriesPerEventsNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleticketCategoriesPerEventsNotFoundException(ticketCategoriesPerEventsNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(TicketCategoryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTicketCategoryNotFoundException(TicketCategoryNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(UserNotFoundException e, HttpServletRequest request) {

        return build(HttpStatus.NOT_FOUND,e.getMessage(),request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request)
    {
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST,message,request);
    }

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status, String message, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .message(message)
                .error(status.getReasonPhrase())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(status).body(errorResponse);
    }
}
