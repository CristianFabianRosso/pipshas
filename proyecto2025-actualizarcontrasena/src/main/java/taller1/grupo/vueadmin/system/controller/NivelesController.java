package taller1.grupo.vueadmin.system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.common.utils.ResultUtil;
import taller1.grupo.vueadmin.logs.annotation.Log;
import taller1.grupo.vueadmin.system.entity.dto.NivelDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryNivelDto;
import taller1.grupo.vueadmin.system.service.NivelesService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sys")
public class NivelesController extends ResultUtil {
    private final NivelesService nivelesService;

    @Log("Consultar lista de Niveles con filtros")
    @GetMapping("/niveles/table")
    public ResponseEntity<Object> queryNivelesTable(QueryNivelDto queryDto) {
        try {
            return success(true, nivelesService.queryNivelesTable(queryDto));
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Adicionar Nivel")
    @PostMapping("/niveles/add")
    public ResponseEntity<Object> addNivel(@RequestBody NivelDto2 nivelDto) {
        try {
            nivelesService.addNivel(nivelDto);
            return success(true, "Nivel adicionado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Modificar Nivel")
    @PutMapping("/niveles/edit")
    public ResponseEntity<Object> editNivel(@RequestBody NivelDto2 nivelDto) {
        try {
            nivelesService.editNivel(nivelDto);
            return success(true, "Nivel modificado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Eliminar Nivel")
    @DeleteMapping("/niveles/delete/{codn}")
    public ResponseEntity<Object> deleteNivel(@PathVariable Integer codn) {
        try {
            nivelesService.deleteNivel(codn);
            return success(true, "Nivel eliminado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Habilitar/Deshabilitar Nivel")
    @PutMapping("/niveles/toggle-estado")
    public ResponseEntity<Object> toggleEstadoNivel(@RequestBody NivelDto2 nivelDto) {
        try {
            nivelesService.toggleEstadoNivel(nivelDto.getCodn(), nivelDto.getEstado());
            return success(true, "Estado del nivel actualizado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }
}
