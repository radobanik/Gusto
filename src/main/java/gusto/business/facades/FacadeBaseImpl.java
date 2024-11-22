package gusto.business.facades;

import com.github.sviperll.result4j.Result;
import gusto.common.utils.Error;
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
            }
            return Result.error(errorMessages);
        }
        return new Result.Success<>(true);
    }

    protected <T> Result<T, String> logAndReturnError(Error error, String userMessage) {
        logger.logError(error.getMessage());
        return new Result.Error<>(userMessage);
    }

    protected <T> Result<T, List<String>> logAndReturnErrors(Error error, String userMessage) {
        logger.logError(error.getMessage());
        return new Result.Error<>(List.of(userMessage));
    }
}
