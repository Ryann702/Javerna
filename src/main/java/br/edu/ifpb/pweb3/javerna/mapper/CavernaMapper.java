package br.edu.ifpb.pweb3.javerna.mapper;

import br.edu.ifpb.pweb3.javerna.dto.CavernaEntrada;
import br.edu.ifpb.pweb3.javerna.dto.CavernaSaida;
import br.edu.ifpb.pweb3.javerna.model.embeddable.Localizacao;
import br.edu.ifpb.pweb3.javerna.model.entity.Caverna;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class CavernaMapper {

    public void aplicar(CavernaEntrada entrada, Caverna caverna) {
        BeanUtils.copyProperties(entrada, caverna, "localizacao");
        var local = entrada.localizacao();
        caverna.setLocalizacao(new Localizacao(local.latitude(), local.longitude(), local.datumGeodesico()));
    }

    public CavernaSaida paraSaida(Caverna caverna) {
        var local = caverna.getLocalizacao();
        var localizacao = local == null ? null : new CavernaSaida.LocalizacaoSaida(
                local.getLatitude(), local.getLongitude(), local.getDatumGeodesico());
        return new CavernaSaida(caverna.getId(), caverna.getNomeOficial(), caverna.getCodigoAmbiental(),
                caverna.getMunicipio(), caverna.getUnidadeFederativa(), caverna.getAltitude(),
                caverna.getExtensaoConhecida(), caverna.getDataUltimaInspecao(),
                caverna.isAcessoPermitido(), localizacao);
    }
}
