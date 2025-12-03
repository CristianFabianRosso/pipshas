package taller1.grupo.vueadmin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;
import taller1.grupo.vueadmin.system.academico.Dicta;
import taller1.grupo.vueadmin.system.entity.dto.DictaDto;
import taller1.grupo.vueadmin.system.entity.dto.QueryDictaDto;

@Repository
public interface DictaMapper extends BaseMapper<Dicta> {
    @Select({
            "<script>",
            "SELECT d.codpar, pa.nombre as nombreParalelo, d.codp, d.codmat, ",
            "  m.nombre as nombreMateria, d.gestion, d.ids, ",
            "  CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, '')) as nombreProfesor,",
            "  m.codn, n.nombre as nombreNivel, p.estado",
            " FROM academico.dicta d",
            " INNER JOIN academico.materia m ON d.codmat = m.codmat",
            " INNER JOIN academico.paralelo pa ON d.codpar = pa.codp",
            " INNER JOIN academico.personal p ON d.ids = p.idusuario",
            " LEFT JOIN academico.niveles n ON m.codn = n.codn",
            " <where>",
            "  1=1",
            "  <if test='dto.blurry != null and dto.blurry != \"\"'>",
            "   AND (m.nombre ILIKE '%' || #{dto.blurry} || '%' ",
            "        OR CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, '')) ILIKE '%' || #{dto.blurry} || '%')",
            "  </if>",
            "  <if test='dto.status != null'>",
            "   AND p.estado = #{dto.status}",
            "  </if>",
            "  <if test='dto.codn != null'>",
            "   AND m.codn = #{dto.codn}",
            "  </if>",
            " </where>",
            " ORDER BY m.codn, m.codmat, d.codpar",
            "</script>"
    })
    IPage<DictaDto> queryDictaTable(Page<?> page, @Param("dto") QueryDictaDto queryDto);

    @Delete({
            "DELETE FROM academico.dicta",
            " WHERE codpar = #{codpar}",
            "   AND codp = #{codp}",
            "   AND codmat = #{codmat}",
            "   AND gestion = #{gestion}"
    })
    int deleteDicta(@Param("codpar") Integer codpar,
            @Param("codp") Integer codp,
            @Param("codmat") String codmat,
            @Param("gestion") Integer gestion);
}
