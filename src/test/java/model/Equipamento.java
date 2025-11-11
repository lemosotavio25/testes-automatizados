package model;
import com.google.gson.annotations.Expose;
import lombok.Data;

@Data
public class Equipamento {
    @Expose(serialize = false)
    private Long id;
    @Expose
    private String nome;
    @Expose
    private String localizacao;
    @Expose
    private String status = "LIGADO";
    @Expose
    private Integer consumoWatts;
    @Expose
    private Integer limiteEnergia;
}