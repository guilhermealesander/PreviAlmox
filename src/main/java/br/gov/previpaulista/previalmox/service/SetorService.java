package br.gov.previpaulista.previalmox.service;

import br.gov.previpaulista.previalmox.dto.SetorForm;
import br.gov.previpaulista.previalmox.entity.Setor;
import br.gov.previpaulista.previalmox.repository.SetorRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

@Service
public class SetorService {

    private final SetorRepository setorRepository;

    public SetorService(SetorRepository setorRepository) {
        this.setorRepository = setorRepository;
    }

    @Transactional(readOnly = true)
    public List<Setor> listar() {
        return setorRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Setor buscar(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Setor não encontrado."));
    }

    @Transactional
    public Setor criar(SetorForm form, BindingResult bindingResult) {
        validarNomeUnico(null, form, bindingResult);
        if (bindingResult.hasErrors()) {
            return null;
        }
        Setor setor = new Setor();
        copiar(form, setor);
        return setorRepository.save(setor);
    }

    @Transactional
    public Setor atualizar(Long id, SetorForm form, BindingResult bindingResult) {
        validarNomeUnico(id, form, bindingResult);
        Setor setor = buscar(id);
        if (bindingResult.hasErrors()) {
            return setor;
        }
        copiar(form, setor);
        return setorRepository.save(setor);
    }

    @Transactional
    public void alternarStatus(Long id) {
        Setor setor = buscar(id);
        setor.setAtivo(!setor.isAtivo());
        setorRepository.save(setor);
    }

    public SetorForm paraForm(Setor setor) {
        SetorForm form = new SetorForm();
        form.setNome(setor.getNome());
        form.setDescricao(setor.getDescricao());
        form.setAtivo(setor.isAtivo());
        return form;
    }

    private void validarNomeUnico(Long id, SetorForm form, BindingResult bindingResult) {
        if (!StringUtils.hasText(form.getNome())) {
            return;
        }

        String nome = form.getNome().trim();
        boolean existe = id == null
                ? setorRepository.existsByNome(nome)
                : setorRepository.existsByNomeAndIdNot(nome, id);

        if (existe) {
            bindingResult.rejectValue("nome", "nome.duplicado", "Já existe setor com este nome.");
        }
    }

    private void copiar(SetorForm form, Setor setor) {
        setor.setNome(form.getNome().trim());
        setor.setDescricao(StringUtils.hasText(form.getDescricao()) ? form.getDescricao().trim() : null);
        setor.setAtivo(form.isAtivo());
    }
}
