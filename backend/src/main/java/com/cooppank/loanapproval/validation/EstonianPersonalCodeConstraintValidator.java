package com.cooppank.loanapproval.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EstonianPersonalCodeConstraintValidator
        implements ConstraintValidator<ValidEstonianPersonalCode, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;
        return EstonianPersonalCodeValidator.isValid(value);
    }
}