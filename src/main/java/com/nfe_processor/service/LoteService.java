package com.nfe_processor.service;

import com.nfe_processor.domain.entity.Lote;
import com.nfe_processor.domain.entity.Nota;
import com.nfe_processor.exception.ArquivoInvalidoException;
import com.nfe_processor.repository.LoteRepository;
import com.nfe_processor.repository.NotaRepository;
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

    public LoteService(LoteRepository loteRepository, NotaRepository notaRepository) {
        this.loteRepository = loteRepository;
        this.notaRepository = notaRepository;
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

        return lote.getId();
    }

    private byte[] lerBytes(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo " + arquivo.getOriginalFilename(), e);
        }
    }
}