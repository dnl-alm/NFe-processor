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

    public void marcarDuplicada(String motivo) {
        this.status = StatusNota.DUPLICADA;
    }

    public void marcarErro(String motivoErro) {
        this.status = StatusNota.ERRO;
        this.motivoErro = motivoErro;
    }

    public void registrarDadosFiscais(String chaveAcesso, String cnpjEmitente, String nomeEmitente, Instant dataEmissao, BigDecimal valorTotal) {
        this.chaveAcesso = chaveAcesso;
        this.cnpjEmitente = cnpjEmitente;
        this.nomeEmitente = nomeEmitente;
        this.dataEmissao = dataEmissao;
        this.valorTotal = valorTotal;
    }

    public void marcarProcessando() {
        this.status = StatusNota.PROCESSANDO;
    }

    public void marcarProcessada() {
        this.status = StatusNota.PROCESSADA;
    }
}