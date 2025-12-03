package taller1.grupo.vueadmin.system.entity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class QueryPrograDto extends QueryDto {

    private Integer status;
    private Integer codn; // Filtro por nivel

}
