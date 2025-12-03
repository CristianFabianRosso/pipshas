package taller1.grupo.vueadmin.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import taller1.grupo.vueadmin.system.entity.dto.DictaDto;
import taller1.grupo.vueadmin.system.entity.dto.DictaDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryDictaDto;

public interface DictaService {

    IPage<DictaDto> queryDictaTable(QueryDictaDto queryDto);

    void addDicta(DictaDto2 dictaDto);

    void editDicta(DictaDto2 oldDicta, DictaDto2 newDicta);

    void deleteDicta(Integer codpar, Integer codp, String codmat, Integer gestion);

}
