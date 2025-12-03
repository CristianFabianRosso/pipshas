package taller1.grupo.vueadmin.system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.common.utils.ResultUtil;
import taller1.grupo.vueadmin.logs.annotation.Log;
import taller1.grupo.vueadmin.system.entity.dto.MateriaDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryMateriaDto;
import taller1.grupo.vueadmin.system.service.MateriasService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sys")
public class MateriasController extends ResultUtil {
    private final MateriasService materiasService;

    @Log("Consultar lista de Materias con filtros")
    @GetMapping("/materias/table")
    public ResponseEntity<Object> queryMateriasTable(QueryMateriaDto queryDto) {
        try {
            return success(true, materiasService.queryMateriasTable(queryDto));
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Adicionar Materia")
    @PostMapping("/materias/add")
    public ResponseEntity<Object> addMateria(@RequestBody MateriaDto2 materiaDto) {
        try {
            materiasService.addMateria(materiaDto);
            return success(true, "Materia adicionada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Modificar Materia")
    @PutMapping("/materias/edit")
    public ResponseEntity<Object> editMateria(@RequestBody MateriaDto2 materiaDto) {
        try {
            materiasService.editMateria(materiaDto);
            return success(true, "Materia modificada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Eliminar Materia")
    @DeleteMapping("/materias/delete/{codmat}")
    public ResponseEntity<Object> deleteMateria(@PathVariable String codmat) {
        try {
            materiasService.deleteMateria(codmat);
            return success(true, "Materia eliminada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Habilitar/Deshabilitar Materia")
    @PutMapping("/materias/toggle-estado")
    public ResponseEntity<Object> toggleEstadoMateria(@RequestBody MateriaDto2 materiaDto) {
        try {
            materiasService.toggleEstadoMateria(materiaDto.getCodmat(), materiaDto.getEstado());
            return success(true, "Estado de la materia actualizado exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Obtener paralelos de una materia")
    @GetMapping("/materias/{codmat}/paralelos")
    public ResponseEntity<Object> getParalelosByMateria(@PathVariable String codmat) {
        try {
            return success(true, materiasService.getParalelosByMateria(codmat));
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Adicionar paralelo a materia")
    @PostMapping("/materias/{codmat}/paralelos")
    public ResponseEntity<Object> addParaleloToMateria(
            @PathVariable String codmat,
            @RequestBody Map<String, Object> body) {
        try {
            Integer codpar = (Integer) body.get("codpar");
            Integer gestion = (Integer) body.get("gestion");
            materiasService.addParaleloToMateria(codmat, codpar, gestion);
            return success(true, "Paralelo agregado a la materia exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Eliminar paralelo de materia")
    @DeleteMapping("/materias/{codmat}/paralelos/{codpar}/{gestion}")
    public ResponseEntity<Object> deleteParaleloFromMateria(
            @PathVariable String codmat,
            @PathVariable Integer codpar,
            @PathVariable Integer gestion) {
        try {
            materiasService.deleteParaleloFromMateria(codmat, codpar, gestion);
            return success(true, "Paralelo eliminado de la materia exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }
}
