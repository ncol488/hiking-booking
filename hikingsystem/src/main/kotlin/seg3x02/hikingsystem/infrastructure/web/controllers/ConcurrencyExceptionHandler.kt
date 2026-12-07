package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


@RestControllerAdvice
class ConcurrencyExceptionHandler {
    @ExceptionHandler(ObjectOptimisticLockingFailureException::class)
    fun handleConflict(ex: ObjectOptimisticLockingFailureException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErrorResponse("Someone else changed this at the same time. Please try again."))
}
