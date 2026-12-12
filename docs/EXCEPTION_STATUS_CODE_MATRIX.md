# Exception Status Code Matrix

| Service | Exception | HTTP status | Application code | Handler |
|---|---|---:|---|---|
| All business | ResourceNotFoundException | 404 | RESOURCE_NOT_FOUND | GlobalExceptionHandler |
| All business | DuplicateResourceException | 409 | DUPLICATE_RESOURCE | GlobalExceptionHandler |
| All business | InvalidRequestException / IllegalArgumentException | 400 | INVALID_REQUEST | GlobalExceptionHandler |
| All business | InvalidStateException | 409 | INVALID_STATE | GlobalExceptionHandler |
| All business | DataConflictException | 409 | DATA_CONFLICT | GlobalExceptionHandler |
| All business | BankAccessDeniedException | 403 | BANK_ACCESS_DENIED | GlobalExceptionHandler |
| All business | DownstreamServiceException | 503 | SERVICE_UNAVAILABLE | GlobalExceptionHandler |
| All business | MethodArgumentNotValidException | 400 | VALIDATION_FAILED | GlobalExceptionHandler |
| All business | HandlerMethodValidationException | 400 | METHOD_VALIDATION_FAILED | GlobalExceptionHandler |
| All business | ConstraintViolationException | 400 | CONSTRAINT_VIOLATION | GlobalExceptionHandler |
| All business | HttpMessageNotReadableException | 400 | INVALID_REQUEST_BODY | GlobalExceptionHandler |
| All business | DataIntegrityViolationException | 409 | DATA_CONFLICT | GlobalExceptionHandler |
| All business | OptimisticLockingFailureException | 409 | DATA_CONFLICT | GlobalExceptionHandler |
| All business | DataAccessResourceFailureException | 503 | SERVICE_UNAVAILABLE | GlobalExceptionHandler |
| All business | AuthenticationException | 401 | AUTHENTICATION_REQUIRED | SecurityErrorHandler / advice |
| All business | AccessDeniedException | 403 | ACCESS_DENIED | SecurityErrorHandler / advice |
| Ingestion/reporting/notification | FileValidationException | 400 | FILE_VALIDATION_FAILED | GlobalExceptionHandler |
| Ingestion/reporting/notification | FileSizeExceededException | 413 | FILE_SIZE_EXCEEDED | GlobalExceptionHandler |
| Calculation | InvalidCalculationInputException | 400 | CALCULATION_INPUT_INVALID | GlobalExceptionHandler |
| Calculation | CalculationDependencyException | 503 | CALCULATION_DEPENDENCY_UNAVAILABLE | GlobalExceptionHandler |
| Reconciliation | ReconciliationException | 422 | RECONCILIATION_FAILED | GlobalExceptionHandler |
| Reporting | ReportGenerationException | 422 | REPORT_GENERATION_FAILED | GlobalExceptionHandler |
| Reporting | InvalidWorkflowStateException | 409 | INVALID_STATE | GlobalExceptionHandler |
| Notification | InvalidQueryStateException | 409 | INVALID_STATE | GlobalExceptionHandler |
