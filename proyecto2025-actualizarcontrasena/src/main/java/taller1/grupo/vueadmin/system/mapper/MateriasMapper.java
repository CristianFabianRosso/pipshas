package taller1.grupo.vueadmin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;
import taller1.grupo.vueadmin.system.academico.Materia;
import taller1.grupo.vueadmin.system.entity.dto.MateriaDto;
import taller1.grupo.vueadmin.system.entity.dto.QueryMateriaDto;
import taller1.grupo.vueadmin.system.entity.dto.MapaDto;

import java.util.List;

@Repository
public interface MateriasMapper extends BaseMapper<Materia> {
    @Select({
            "<script>",
            "SELECT m.codmat, m.nombre, m.codn, n.nombre as nombreNivel, m.estado",
            " FROM academico.materia m",
            " LEFT JOIN academico.niveles n ON m.codn = n.codn",
            " <where>",
            "<if test='dto.blurry != null and dto.blurry != \"\"'>",
            " m.nombre ILIKE '%' || #{dto.blurry} || '%'",
            "</if>",
            "<if test='dto.status != null'>",
            "  AND m.estado = #{dto.status}",
            "</if>",
            "</where>",
            " ORDER BY m.codmat DESC",
            "</script>"
    })
    IPage<MateriaDto> queryMateriasTable(Page<?> page, @Param("dto") QueryMateriaDto queryDto);

    @Select({
            "SELECT ma.codmat, ma.codpar, p.nombre as nombreParalelo, ma.gestion, ma.estado",
            " FROM academico.mapa ma",
            " LEFT JOIN academico.paralelo p ON ma.codpar = p.codp",
            " WHERE ma.codmat = #{codmat}",
            " ORDER BY ma.gestion DESC, ma.codpar"
    })
    List<MapaDto> getParalelosByMateria(@Param("codmat") String codmat);
}
