package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.exception.DuplicateEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidInputException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.function.Supplier;

final class ControllerSupport {

    private ControllerSupport() {
    }

    static <T> ResponseEntity<T> execute(HttpStatus successStatus, Supplier<T> action) {
        try {
            return ResponseEntity.status(successStatus).body(action.get());
        } catch (InvalidInputException ex) {
            return ResponseEntity.badRequest().build();
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.notFound().build();
        } catch (DuplicateEmailException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
