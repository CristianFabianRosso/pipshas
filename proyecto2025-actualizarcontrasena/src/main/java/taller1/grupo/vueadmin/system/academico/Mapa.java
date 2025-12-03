package taller1.grupo.vueadmin.system.academico;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "mapa", schema = "academico")
public class Mapa {
    @TableField(value = "codmat", insertStrategy = FieldStrategy.NOT_NULL)
    private String codmat;

    @TableField(value = "codpar", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer codpar;

    @TableField(value = "gestion", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer gestion;

    @TableField(value = "estado", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer estado;
}
