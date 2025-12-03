package taller1.grupo.vueadmin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;
import taller1.grupo.vueadmin.system.academico.Progra;
import taller1.grupo.vueadmin.system.entity.dto.PrograDto;
import taller1.grupo.vueadmin.system.entity.dto.QueryPrograDto;

@Repository
public interface PrograMapper extends BaseMapper<Progra> {
    @Select({
            "<script>",
            "SELECT p.codpar, pa.nombre as nombreParalelo, p.codp, p.codmat, ",
            "  m.nombre as nombreMateria, p.gestion, p.ids, ",
            "  CONCAT(per.nombre, ' ', COALESCE(per.ap, ''), ' ', COALESCE(per.am, '')) as nombreAlumno,",
            "  m.codn, n.nombre as nombreNivel, per.estado",
            " FROM academico.progra p",
            " INNER JOIN academico.materia m ON p.codmat = m.codmat",
            " INNER JOIN academico.paralelo pa ON p.codpar = pa.codp",
            " INNER JOIN academico.personal per ON p.ids = per.idusuario",
            " LEFT JOIN academico.niveles n ON m.codn = n.codn",
            " <where>",
            "  1=1",
            "  <if test='dto.blurry != null and dto.blurry != \"\"'>",
            "   AND (m.nombre ILIKE '%' || #{dto.blurry} || '%' ",
            "        OR CONCAT(per.nombre, ' ', COALESCE(per.ap, ''), ' ', COALESCE(per.am, '')) ILIKE '%' || #{dto.blurry} || '%')",
            "  </if>",
            "  <if test='dto.status != null'>",
            "   AND per.estado = #{dto.status}",
            "  </if>",
            "  <if test='dto.codn != null'>",
            "   AND m.codn = #{dto.codn}",
            "  </if>",
            " </where>",
            " ORDER BY m.codn, m.codmat, p.codpar",
            "</script>"
    })
    IPage<PrograDto> queryPrograTable(Page<?> page, @Param("dto") QueryPrograDto queryDto);

    @Delete({
            "DELETE FROM academico.progra",
            " WHERE codpar = #{codpar}",
            "   AND codp = #{codp}",
            "   AND codmat = #{codmat}",
            "   AND gestion = #{gestion}",
            "   AND ids = #{ids}"
    })
    int deleteProgra(@Param("codpar") Integer codpar,
            @Param("codp") Integer codp,
            @Param("codmat") String codmat,
            @Param("gestion") Integer gestion,
            @Param("ids") Integer ids);
}
