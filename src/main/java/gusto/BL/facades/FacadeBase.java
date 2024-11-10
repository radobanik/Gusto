package gusto.BL.facades;

import com.github.sviperll.result4j.Result;
import gusto.COMMON.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.COMMON.utils.logger.interfaces.Logger;
import gusto.DAL.unit_of_work.factories.interfaces.UnitOfWorkFactory;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public abstract class FacadeBase {

    protected final UnitOfWorkFactory unitOfWorkFactory;

    protected final Logger logger;

    protected final Validator validator;

    FacadeBase(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.logger = logger;
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    protected <T> Result<Boolean, List<String>> validate(T model) {
        Set<ConstraintViolation<T>> violations = validator.validate(model);
        if (!violations.isEmpty()) {
            List<String> errorMessages = new ArrayList<>();
            for (ConstraintViolation<T> violation : violations) {
                String errorMessage = violation.getMessage();
                errorMessages.add(errorMessage);
                logger.logError(ErrorMessageFormatter.formatError(errorMessage));
            }
            return Result.error(errorMessages);
        }
        return new Result.Success<>(true);
    }

    protected <T> Result<T, String> logAndReturnError(String logMessage, String userMessage) {
        logger.logError(ErrorMessageFormatter.formatError(logMessage));
        return new Result.Error<>(userMessage);
    }

    protected <T> Result<T, List<String>> logAndReturnErrors(String logMessage, String userMessage) {
        logger.logError(ErrorMessageFormatter.formatError(logMessage));
        return new Result.Error<>(List.of(userMessage));
    }
}
