package taller1.grupo.vueadmin.system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.common.utils.ResultUtil;
import taller1.grupo.vueadmin.logs.annotation.Log;
import taller1.grupo.vueadmin.system.entity.dto.PrograDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryPrograDto;
import taller1.grupo.vueadmin.system.service.PrograService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sys")
public class PrograController extends ResultUtil {
    private final PrograService prograService;

    @Log("Consultar lista de Inscripciones de Alumnos")
    @GetMapping("/progra/table")
    public ResponseEntity<Object> queryPrograTable(QueryPrograDto queryDto) {
        try {
            return success(true, prograService.queryPrograTable(queryDto));
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Adicionar Inscripción de Alumno")
    @PostMapping("/progra/add")
    public ResponseEntity<Object> addProgra(@RequestBody PrograDto2 prograDto) {
        try {
            prograService.addProgra(prograDto);
            return success(true, "Inscripción adicionada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Modificar Inscripción de Alumno")
    @PutMapping("/progra/edit")
    public ResponseEntity<Object> editProgra(@RequestBody Map<String, PrograDto2> body) {
        try {
            PrograDto2 oldProgra = body.get("oldProgra");
            PrograDto2 newProgra = body.get("newProgra");
            prograService.editProgra(oldProgra, newProgra);
            return success(true, "Inscripción modificada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Eliminar Inscripción de Alumno")
    @DeleteMapping("/progra/delete/{codpar}/{codp}/{codmat}/{gestion}/{ids}")
    public ResponseEntity<Object> deleteProgra(
            @PathVariable Integer codpar,
            @PathVariable Integer codp,
            @PathVariable String codmat,
            @PathVariable Integer gestion,
            @PathVariable Integer ids) {
        try {
            prograService.deleteProgra(codpar, codp, codmat, gestion, ids);
            return success(true, "Inscripción eliminada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }
}
