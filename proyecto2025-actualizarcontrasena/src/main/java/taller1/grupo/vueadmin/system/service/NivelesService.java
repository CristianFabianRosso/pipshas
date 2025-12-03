package taller1.grupo.vueadmin.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import taller1.grupo.vueadmin.system.entity.dto.NivelDto;
import taller1.grupo.vueadmin.system.entity.dto.NivelDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryNivelDto;

public interface NivelesService {

    IPage<NivelDto> queryNivelesTable(QueryNivelDto queryDto);

    void addNivel(NivelDto2 nivelDto);

    void editNivel(NivelDto2 nivelDto);

    void deleteNivel(Integer codn);

    void toggleEstadoNivel(Integer codn, Integer nuevoEstado);

}
