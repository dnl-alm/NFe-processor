package com.nfe_processor.service;

import com.nfe_processor.domain.entity.Lote;
import com.nfe_processor.domain.entity.Nota;
import com.nfe_processor.domain.enums.StatusLote;
import com.nfe_processor.domain.enums.StatusNota;
import com.nfe_processor.dto.response.LoteResponse;
import com.nfe_processor.event.LoteRecebidoEvent;
import com.nfe_processor.exception.ArquivoInvalidoException;
import com.nfe_processor.exception.LoteNaoEncontradoException;
import com.nfe_processor.repository.LoteRepository;
import com.nfe_processor.repository.NotaRepository;
import com.nfe_processor.repository.projection.NotaProjection;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoteService {

    private static final int MAX_ARQUIVOS_POR_LOTE = 100;

    private final LoteRepository loteRepository;
    private final NotaRepository notaRepository;
    private final ApplicationEventPublisher publisher;
    private static final List<StatusNota> STATUS_COM_ERRO = List.of(StatusNota.ERRO, StatusNota.DUPLICADA);

    public LoteService(LoteRepository loteRepository, NotaRepository notaRepository, ApplicationEventPublisher publisher) {
        this.loteRepository = loteRepository;
        this.notaRepository = notaRepository;
        this.publisher = publisher;
    }

    @Transactional
    public Long receberLote(List<MultipartFile> arquivos) {
        if (arquivos.isEmpty()) {
            throw new ArquivoInvalidoException("Nenhum arquivo enviado.");
        }

        if (arquivos.size() > MAX_ARQUIVOS_POR_LOTE) {
            throw new ArquivoInvalidoException(
                    "Máximo de " + MAX_ARQUIVOS_POR_LOTE + " arquivos por lote; recebidos " + arquivos.size() + ".");
        }

        for (MultipartFile arquivo : arquivos) {
            String nomeArquivo = arquivo.getOriginalFilename();
            if (nomeArquivo == null || nomeArquivo.isBlank()) {
                throw new ArquivoInvalidoException("Arquivo enviado sem nome.");
            }
            if (arquivo.isEmpty()) {
                throw new ArquivoInvalidoException("Arquivo vazio: " + nomeArquivo);
            }
            if (!nomeArquivo.toLowerCase().endsWith(".xml")) {
                throw new ArquivoInvalidoException("Extensão inválida: " + nomeArquivo + " (esperado .xml)");
            }
        }

        Lote lote = loteRepository.save(new Lote());

        List<Nota> notas = new ArrayList<>();
        for (MultipartFile arquivo : arquivos) {
            notas.add(new Nota(lote, arquivo.getOriginalFilename(), lerBytes(arquivo)));
        }
        notaRepository.saveAll(notas);

        List<Long> notaIds = notas.stream().map(Nota::getId).toList();
        publisher.publishEvent(new LoteRecebidoEvent(notaIds));

        return lote.getId();
    }

    @Transactional(readOnly = true)
    public LoteResponse buscarLote(Long id) {
        var lote = loteRepository.findById(id).orElseThrow(() -> new LoteNaoEncontradoException("Lote não encontrado: " + id));

        List<NotaProjection> notas = notaRepository.findByLoteId(lote.getId());

        StatusLote status = StatusLote.calcular(
                notas.stream()
                        .map(NotaProjection::getStatus)
                        .toList()
        );

        List<LoteResponse.NotaResponse> notaResponses = notas.stream()
                .map(this::paraNotaResponse)
                .toList();

        return new LoteResponse(
                lote.getId(),
                lote.getCriadoEm(),
                status,
                notaResponses
        );
    }

    @Transactional(readOnly = true)
    public List<LoteResponse.NotaResponse> buscarErros(Long loteId) {
        if (!loteRepository.existsById(loteId)) {
            throw new LoteNaoEncontradoException("Lote não encontrado: " + loteId);
        }

        return notaRepository.findByLoteIdAndStatusInOrderByIdAsc(loteId, STATUS_COM_ERRO).stream()
                .map(this::paraNotaResponse)
                .toList();
    }

    private LoteResponse.NotaResponse paraNotaResponse(NotaProjection nota) {
        return new LoteResponse.NotaResponse(
                nota.getId(),
                nota.getNomeArquivo(),
                nota.getStatus(),
                nota.getMotivoErro()
        );
    }

    private byte[] lerBytes(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo " + arquivo.getOriginalFilename(), e);
        }
    }
}