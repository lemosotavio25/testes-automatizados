package model;
import com.google.gson.annotations.Expose;
import io.cucumber.java.an.E;
import lombok.Data;

@Data
public class ErrorMessageModel {
    @Expose
    private String message;
}
