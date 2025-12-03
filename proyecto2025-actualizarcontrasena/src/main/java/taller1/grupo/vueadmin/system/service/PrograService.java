package taller1.grupo.vueadmin.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import taller1.grupo.vueadmin.system.entity.dto.PrograDto;
import taller1.grupo.vueadmin.system.entity.dto.PrograDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryPrograDto;

public interface PrograService {

    IPage<PrograDto> queryPrograTable(QueryPrograDto queryDto);

    void addProgra(PrograDto2 prograDto);

    void editProgra(PrograDto2 oldProgra, PrograDto2 newProgra);

    void deleteProgra(Integer codpar, Integer codp, String codmat, Integer gestion, Integer ids);

}
