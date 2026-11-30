package br.edu.ifpb.pweb3.javerna.repository;

import br.edu.ifpb.pweb3.javerna.model.entity.Expedicao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpedicaoRepository extends JpaRepository<Expedicao, Long>, BuscaExpedicoes {}
