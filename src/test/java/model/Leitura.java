package model;
import com.google.gson.annotations.Expose;
import lombok.Data;

@Data
public class Leitura {
    @Expose(serialize = false)
    private Long id;
    @Expose
    private Long equipamentoId;
    @Expose
    private Integer consumoWatts;
    @Expose
    private String timestamp;
}