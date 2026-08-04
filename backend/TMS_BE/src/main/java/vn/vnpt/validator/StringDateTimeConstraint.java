package vn.vnpt.validator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = StringDateValidator.class)
@Target( { ElementType.METHOD, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface StringDateTimeConstraint {
	String message() default "Invalid datetime value";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    boolean isShortDate() default false;
}
