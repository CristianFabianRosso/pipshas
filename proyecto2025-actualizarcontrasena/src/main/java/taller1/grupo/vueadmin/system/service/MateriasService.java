package taller1.grupo.vueadmin.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import taller1.grupo.vueadmin.system.entity.dto.MateriaDto;
import taller1.grupo.vueadmin.system.entity.dto.MateriaDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryMateriaDto;
import taller1.grupo.vueadmin.system.entity.dto.MapaDto;

import java.util.List;

public interface MateriasService {

    IPage<MateriaDto> queryMateriasTable(QueryMateriaDto queryDto);

    void addMateria(MateriaDto2 materiaDto);

    void editMateria(MateriaDto2 materiaDto);

    void deleteMateria(String codmat);

    void toggleEstadoMateria(String codmat, Integer nuevoEstado);

    List<MapaDto> getParalelosByMateria(String codmat);

    void addParaleloToMateria(String codmat, Integer codpar, Integer gestion);

    void deleteParaleloFromMateria(String codmat, Integer codpar, Integer gestion);
}
