package com.nfe_processor.domain.entity;

import com.nfe_processor.domain.enums.StatusNota;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Lote lote;

    private String nomeArquivo;

    private byte[] xml;

    @Enumerated(EnumType.STRING)
    private StatusNota status;

    private String motivoErro;

    private String chaveAcesso;

    private String cnpjEmitente;

    private String nomeEmitente;

    private Instant dataEmissao;

    private BigDecimal valorTotal;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant criadoEm;

    @UpdateTimestamp
    private Instant atualizadoEm;

    public Nota(Lote lote, String nomeArquivo, byte[] xml) {
        this.lote = lote;
        this.nomeArquivo = nomeArquivo;
        this.xml = xml;
        this.status = StatusNota.RECEBIDA;
    }
}