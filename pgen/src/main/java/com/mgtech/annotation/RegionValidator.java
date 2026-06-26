package com.mgtech.annotation;

import com.mgtech.config.RegionsProperties;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class RegionValidator implements ConstraintValidator<ValidRegion, String> {

    private final RegionsProperties regionsProperties;

    @Autowired
    public RegionValidator(RegionsProperties regionsProperties) {
        this.regionsProperties = regionsProperties;
        log.info("Injected valid regions : {}", regionsProperties.getValidRegions());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        log.info("Validating region : {}", value);
        log.info("region value in the request payload is : {}", value);
        return regionsProperties.getValidRegions().contains(value);
    }
}



