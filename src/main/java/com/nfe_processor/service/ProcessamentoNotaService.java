package com.nfe_processor.service;

import com.nfe_processor.domain.entity.ItemNota;
import com.nfe_processor.domain.entity.Nota;
import com.nfe_processor.domain.enums.StatusNota;
import com.nfe_processor.exception.RegraFiscalException;
import com.nfe_processor.exception.XmlInvalidoException;
import com.nfe_processor.repository.ItemNotaRepository;
import com.nfe_processor.repository.NotaRepository;
import com.nfe_processor.validation.ValidadorFiscal;
import com.nfe_processor.xml.InfNFeXml;
import com.nfe_processor.xml.NfeXmlParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ProcessamentoNotaService {

    private final NotaRepository notaRepository;
    private final ItemNotaRepository itemNotaRepository;
    private final NfeXmlParser nfeXmlParser;
    private final ValidadorFiscal validadorFiscal;

    public ProcessamentoNotaService(NotaRepository notaRepository,
                                    ItemNotaRepository itemNotaRepository,
                                    NfeXmlParser nfeXmlParser,
                                    ValidadorFiscal validadorFiscal) {
        this.notaRepository = notaRepository;
        this.itemNotaRepository = itemNotaRepository;
        this.nfeXmlParser = nfeXmlParser;
        this.validadorFiscal = validadorFiscal;
    }

    @Transactional
    public void processarNota(Long notaId) {
        Optional<Nota> notaEncontrada = notaRepository.findById(notaId);
        if (notaEncontrada.isEmpty()) {
            log.warn("Nota {} não encontrada; mensagem ignorada", notaId);
            return;
        }

        Nota nota  = notaEncontrada.get();
        nota.marcarProcessando();

        InfNFeXml infNFe;
        try {
            infNFe = nfeXmlParser.ler(nota.getXml());
            validadorFiscal.validar(infNFe);
        } catch (XmlInvalidoException | RegraFiscalException e) {
            nota.marcarErro(e.getMessage());
            log.warn("Nota {} recusada: {}", notaId, e.getMessage());
            return;
        }

        String chaveAcesso = infNFe.chaveAcesso();
        if (notaRepository.existsByChaveAcesso(chaveAcesso)) {
            nota.marcarDuplicada("Chave de acesso já processada: " + chaveAcesso);
            log.warn("Nota {} duplicada: chave {} já processada", notaId, chaveAcesso);
            return;
        }

        nota.registrarDadosFiscais(
                infNFe.chaveAcesso(),
                infNFe.emit().cnpj(),
                infNFe.emit().nome(),
                infNFe.ide().dataEmissao().toInstant(),
                infNFe.total().icmsTot().valorTotal()
        );

        List<ItemNota> itens = infNFe.det().stream()
                .map(det -> new ItemNota(
                        nota,
                        det.numeroItem(),
                        det.prod().descricao(),
                        det.prod().quantidade(),
                        det.prod().valorUnitario(),
                        det.prod().valorTotal()
                ))
                .toList();
        itemNotaRepository.saveAll(itens);

        nota.marcarProcessada();
        log.info("Nota {} em processamento", notaId);
    }

}
