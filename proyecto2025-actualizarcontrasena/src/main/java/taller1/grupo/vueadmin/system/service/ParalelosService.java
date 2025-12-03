package taller1.grupo.vueadmin.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import taller1.grupo.vueadmin.system.entity.dto.ParaleloDto;
import taller1.grupo.vueadmin.system.entity.dto.ParaleloDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryParaleloDto;

public interface ParalelosService {

    IPage<ParaleloDto> queryParalelosTable(QueryParaleloDto queryDto);

    void addParalelo(ParaleloDto2 paraleloDto);

    void editParalelo(ParaleloDto2 paraleloDto);

    void deleteParalelo(Integer codp);

    void toggleEstadoParalelo(Integer codp, Integer nuevoEstado);

}