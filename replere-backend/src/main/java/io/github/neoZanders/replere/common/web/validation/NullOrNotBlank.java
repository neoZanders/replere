package io.github.neoZanders.replere.common.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NullOrNotBlankValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NullOrNotBlank {

  String message() default "must be null or contain at least one non-whitespace character";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
