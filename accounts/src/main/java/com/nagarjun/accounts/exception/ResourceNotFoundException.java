package com.nagarjun.accounts.exception;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException{

    /**
     * @param resourceName what was looked up, e.g. "Customer"
     * @param fieldName    the field searched on, e.g. "mobileNumber"
     * @param fieldValue   the value that matched nothing
     */
    public ResourceNotFoundException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s not found with the given input data %s : '%s'",
                resourceName, fieldName, fieldValue));
    }
}
