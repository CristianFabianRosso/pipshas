package taller1.grupo.vueadmin.system.academico;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "materia", schema = "academico")
public class Materia {
    @TableId(value = "codmat")
    private String codmat;

    @TableField(value = "nombre", insertStrategy = FieldStrategy.NOT_NULL)
    private String nombre;

    @TableField(value = "codn", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer codn;

    @TableField(value = "estado", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer estado;
}
