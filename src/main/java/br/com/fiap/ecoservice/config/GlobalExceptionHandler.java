package br.com.fiap.ecoservice.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, Object> response = new HashMap<>();
        
        String message = ex.getMessage();
        
        // Verifica se é violação da constraint unique do email
        if (message != null && message.contains("power_usuarios_email_key")) {
            response.put("error", "USUARIO_DUPLICADO");
            response.put("message", "Este e-mail já está cadastrado no sistema");
            response.put("field", "email");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
        
        // Outras violações de integridade
        response.put("error", "CONSTRAINT_VIOLATION");
        response.put("message", "Violação de integridade de dados");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        
        response.put("error", "VALIDATION_ERROR");
        response.put("message", "Dados inválidos");
        response.put("fields", errors);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, Object> response = new HashMap<>();
        
        response.put("error", "VALIDATION_ERROR");
        response.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> response = new HashMap<>();
        
        String message = ex.getMessage();
        
        // Trata mensagens específicas dos services
        if (message != null) {
            if (message.contains("Usuário não encontrado") || message.contains("não existe no banco")) {
                response.put("error", "USUARIO_NAO_ENCONTRADO");
                response.put("message", "Usuário não encontrado");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            if (message.contains("Equipamento não encontrado")) {
                response.put("error", "EQUIPAMENTO_NAO_ENCONTRADO");
                response.put("message", "Equipamento não encontrado");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        }
        
        // Exceções gerais
        response.put("error", "INTERNAL_ERROR");
        response.put("message", "Erro interno do servidor");
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        
        response.put("error", "INTERNAL_ERROR");
        response.put("message", "Erro interno do servidor");
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}