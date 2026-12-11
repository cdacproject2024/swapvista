package com.swapvista.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.swapvista.dto.CommonApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<CommonApiResponse> handleUserNotFoundException(UserNotFoundException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(UserSaveFailedException.class)
	public ResponseEntity<CommonApiResponse> handleUserRegistrationFailedException(UserSaveFailedException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(CategorySaveFailedException.class)
	public ResponseEntity<CommonApiResponse> handleCategorySaveFailedException(CategorySaveFailedException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(ProductSaveFailedException.class)
	public ResponseEntity<CommonApiResponse> handleProductSaveFailedException(ProductSaveFailedException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(CartSaveFailedException.class)
	public ResponseEntity<CommonApiResponse> handleCartSaveFailedException(CartSaveFailedException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(OrderSaveFailedException.class)
	public ResponseEntity<CommonApiResponse> handleOrderSaveFailedException(OrderSaveFailedException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ResponseEntity<CommonApiResponse> handleOptimisticLockException(ObjectOptimisticLockingFailureException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage("Concurrent update detected. Please retry your request.")
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.CONFLICT);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<CommonApiResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(SecurityException.class)
	public ResponseEntity<CommonApiResponse> handleSecurityException(SecurityException ex) {
		CommonApiResponse apiResponse = CommonApiResponse.builder()
				.responseMessage(ex.getMessage())
				.isSuccess(false)
				.build();
		return new ResponseEntity<>(apiResponse, HttpStatus.FORBIDDEN);
	}

}
