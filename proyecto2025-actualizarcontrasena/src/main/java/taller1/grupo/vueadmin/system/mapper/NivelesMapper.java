package taller1.grupo.vueadmin.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;
import taller1.grupo.vueadmin.system.academico.Nivel;
import taller1.grupo.vueadmin.system.entity.dto.NivelDto;
import taller1.grupo.vueadmin.system.entity.dto.QueryNivelDto;

@Repository
public interface NivelesMapper extends BaseMapper<Nivel> {
    @Select({
            "<script>",
            "SELECT codn, nombre, estado",
            " FROM academico.niveles",
            " <where>",
            "<if test='dto.blurry != null and dto.blurry != \"\"'>",
            " nombre ILIKE '%' || #{dto.blurry} || '%'",
            "</if>",
            "<if test='dto.status != null'>",
            "  AND estado = #{dto.status}",
            "</if>",
            "</where>",
            " ORDER BY codn DESC",
            "</script>"
    })
    IPage<NivelDto> queryNivelesTable(Page<?> page, @Param("dto") QueryNivelDto queryDto);
}
