package taller1.grupo.vueadmin.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import taller1.grupo.vueadmin.common.utils.BaseEntity;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

@TableName(value = "usuario", schema = "academico")
public class Usuario extends BaseEntity {
    @TableId(value = "idusuario", type = IdType.AUTO)
    private Long idusuario;

    @TableField("login")
    private String login;

    @TableField("password")
    private String password;
}
