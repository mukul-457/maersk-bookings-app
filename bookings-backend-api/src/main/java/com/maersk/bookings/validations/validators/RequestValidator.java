package com.maersk.bookings.validations.validators;

import com.maersk.bookings.dtos.CheckAndBookRequestDto;
import com.maersk.bookings.dtos.ContainerType;
import com.maersk.bookings.validations.annotations.ValidRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RequestValidator implements ConstraintValidator<ValidRequest, CheckAndBookRequestDto> {

    @Override
    public boolean isValid(CheckAndBookRequestDto dto, ConstraintValidatorContext context) {
        if (dto == null) return true;

        boolean isValid = true;

        if (dto.containerSize() != 20 && dto.containerSize() != 40) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Container size must be either 20 or 40")
                    .addPropertyNode("containerSize")
                    .addConstraintViolation();
            isValid = false;
        }

        if (dto.containerType() != null &&
                dto.containerType() != ContainerType.DRY &&
                dto.containerType() != ContainerType.REEFER) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Container type must be either DRY or REEFER")
                    .addPropertyNode("containerType")
                    .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }

}
