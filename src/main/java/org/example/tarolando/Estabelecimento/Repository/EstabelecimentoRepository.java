package org.example.tarolando.Estabelecimento.Repository;

import org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EstabelecimentoRepository extends JpaRepository<EstabelecimentoEntity, UUID> {


}