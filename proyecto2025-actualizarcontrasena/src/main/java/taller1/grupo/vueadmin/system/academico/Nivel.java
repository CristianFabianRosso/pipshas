package taller1.grupo.vueadmin.system.academico;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "niveles", schema = "academico")
public class Nivel {
    @TableId(value = "codn", type = IdType.AUTO)
    private Integer codn;

    @TableField(value = "nombre", insertStrategy = FieldStrategy.NOT_NULL)
    private String nombre;

    @TableField(value = "estado", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer estado;
}
