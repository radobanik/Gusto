package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.error_message_formatter.ErrorMessageFormatter;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.persistence.unitofwork.factories.interfaces.UnitOfWorkFactory;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public abstract class FacadeBaseImpl {

    protected final UnitOfWorkFactory unitOfWorkFactory;

    protected final Logger logger;

    protected final Validator validator;

    FacadeBaseImpl(UnitOfWorkFactory unitOfWorkFactory, Logger logger) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.logger = logger;
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    protected <T> Result<Boolean, List<String>> validate(T model) {
        var violations = validator.validate(model);
        if (!violations.isEmpty()) {
            List<String> errorMessages = new ArrayList<>();
            for (var violation : violations) {
                var errorMessage = violation.getMessage();
                errorMessages.add(errorMessage);
                logger.logError(ErrorMessageFormatter.formatError(errorMessage));
            }
            return Result.error(errorMessages);
        }
        return new Result.Success<>(true);
    }

    protected <T> Result<T, String> logAndReturnError(String logMessage, String userMessage) {
        // TODO methods get by name are used for checking existence in db =>> logging error but it is not error, need to be solved
        //logger.logError(ErrorMessageFormatter.formatError(logMessage));
        return new Result.Error<>(userMessage);
    }

    protected <T> Result<T, List<String>> logAndReturnErrors(String logMessage, String userMessage) {
        //logger.logError(ErrorMessageFormatter.formatError(logMessage));
        return new Result.Error<>(List.of(userMessage));
    }
}
