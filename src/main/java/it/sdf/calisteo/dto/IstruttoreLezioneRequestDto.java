package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(name = "IstruttoreLezioneRequest",
        description = "ID dell'istruttore per rinuncia o presa in carico. Non autentica il chiamante.")
public class IstruttoreLezioneRequestDto {

    @NotNull
    @Positive
    private Long istruttoreId;

    public Long getIstruttoreId() {
        return istruttoreId;
    }

    public void setIstruttoreId(Long istruttoreId) {
        this.istruttoreId = istruttoreId;
    }
}
