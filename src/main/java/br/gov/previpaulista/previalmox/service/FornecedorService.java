package br.gov.previpaulista.previalmox.service;

import br.gov.previpaulista.previalmox.dto.FornecedorForm;
import br.gov.previpaulista.previalmox.entity.Fornecedor;
import br.gov.previpaulista.previalmox.repository.FornecedorRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository) {
        this.fornecedorRepository = fornecedorRepository;
    }

    @Transactional(readOnly = true)
    public List<Fornecedor> listar() {
        return fornecedorRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Fornecedor buscar(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fornecedor não encontrado."));
    }

    @Transactional
    public Fornecedor salvar(FornecedorForm form) {
        Fornecedor fornecedor = new Fornecedor();
        copiar(form, fornecedor);
        return fornecedorRepository.save(fornecedor);
    }

    @Transactional
    public Fornecedor atualizar(Long id, FornecedorForm form) {
        Fornecedor fornecedor = buscar(id);
        copiar(form, fornecedor);
        return fornecedorRepository.save(fornecedor);
    }

    @Transactional
    public void alternarStatus(Long id) {
        Fornecedor fornecedor = buscar(id);
        fornecedor.setAtivo(!fornecedor.isAtivo());
        fornecedorRepository.save(fornecedor);
    }

    public FornecedorForm paraForm(Fornecedor fornecedor) {
        FornecedorForm form = new FornecedorForm();
        form.setNome(fornecedor.getNome());
        form.setDocumento(fornecedor.getDocumento());
        form.setEmail(fornecedor.getEmail());
        form.setTelefone(fornecedor.getTelefone());
        form.setAtivo(fornecedor.isAtivo());
        return form;
    }

    private void copiar(FornecedorForm form, Fornecedor fornecedor) {
        fornecedor.setNome(form.getNome().trim());
        fornecedor.setDocumento(normalizar(form.getDocumento()));
        fornecedor.setEmail(normalizar(form.getEmail()));
        fornecedor.setTelefone(normalizar(form.getTelefone()));
        fornecedor.setAtivo(form.isAtivo());
    }

    private String normalizar(String valor) {
        return StringUtils.hasText(valor) ? valor.trim() : null;
    }
}
