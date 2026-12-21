package com.nfe_processor.controller;

import com.nfe_processor.dto.response.LoteRecebidoResponse;
import com.nfe_processor.dto.response.LoteResponse;
import com.nfe_processor.service.LoteService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/lotes")
public class LoteController {

    private final LoteService loteService;

    public LoteController(LoteService loteService) {
        this.loteService = loteService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<LoteRecebidoResponse> receberArquivos(@RequestParam("arquivos") List<MultipartFile> arquivos) {
        Long loteId = loteService.receberLote(arquivos);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(loteId)
                .toUri();

        return ResponseEntity.accepted()
                .location(location)
                .body(new LoteRecebidoResponse(loteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoteResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.buscarLote(id));
    }

    @GetMapping("/{id}/erros")
    public ResponseEntity<List<LoteResponse.NotaResponse>> buscarErros(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.buscarErros(id));
    }
}
