package taller1.grupo.vueadmin.system.academico;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "dicta", schema = "academico")
public class Dicta {
    @TableField(value = "codpar")
    private Integer codpar;

    @TableField(value = "codp")
    private Integer codp;

    @TableField(value = "codmat")
    private String codmat;

    @TableField(value = "gestion")
    private Integer gestion;

    @TableField(value = "ids")
    private Integer ids;
}
