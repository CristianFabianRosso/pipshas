package taller1.grupo.vueadmin.system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.common.utils.ResultUtil;
import taller1.grupo.vueadmin.logs.annotation.Log;
import taller1.grupo.vueadmin.system.entity.dto.ParaleloDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryParaleloDto;
import taller1.grupo.vueadmin.system.service.ParalelosService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sys")
public class ParalelosController extends ResultUtil {
    private final ParalelosService paralelosService;

    @Log("Consultar lista de Paralelos con filtros")
    @GetMapping("/paralelos/table")
    public ResponseEntity<Object> queryParalelosTable(QueryParaleloDto queryDto) {
        try {
            return success(true, paralelosService.queryParalelosTable(queryDto));
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Adicionar Paralelo")
    @PostMapping("/paralelos/add")
    public ResponseEntity<Object> addParalelo(@RequestBody ParaleloDto2 paraleloDto) {
        try {
            paralelosService.addParalelo(paraleloDto);
            return success(true, "Paralelo adicionado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Modificar Paralelo")
    @PutMapping("/paralelos/edit")
    public ResponseEntity<Object> editParalelo(@RequestBody ParaleloDto2 paraleloDto) {
        try {
            paralelosService.editParalelo(paraleloDto);
            return success(true, "Paralelo modificado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Eliminar Paralelo")
    @DeleteMapping("/paralelos/delete/{codp}")
    public ResponseEntity<Object> deleteParalelo(@PathVariable Integer codp) {
        try {
            paralelosService.deleteParalelo(codp);
            return success(true, "Paralelo eliminado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Habilitar/Deshabilitar Paralelo")
    @PutMapping("/paralelos/toggle-estado")
    public ResponseEntity<Object> toggleEstadoParalelo(@RequestBody ParaleloDto2 paraleloDto) {
        try {
            paralelosService.toggleEstadoParalelo(paraleloDto.getCodp(), paraleloDto.getEstado());
            return success(true, "Estado del paralelo actualizado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }
}
