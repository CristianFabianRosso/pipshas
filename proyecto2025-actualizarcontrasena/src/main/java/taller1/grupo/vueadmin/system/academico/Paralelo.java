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
@TableName(value = "paralelo", schema = "academico")
public class Paralelo {
    @TableId(value = "codp", type = IdType.AUTO)
    private Integer codp;

    @TableField(value = "nombre", insertStrategy = FieldStrategy.NOT_NULL)
    private String nombre;

    @TableField(value = "estado", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer estado;
}
