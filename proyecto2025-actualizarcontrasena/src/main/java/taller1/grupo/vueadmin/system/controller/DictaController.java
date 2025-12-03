package taller1.grupo.vueadmin.system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import taller1.grupo.vueadmin.common.exception.BadRequestException;
import taller1.grupo.vueadmin.common.utils.ResultUtil;
import taller1.grupo.vueadmin.logs.annotation.Log;
import taller1.grupo.vueadmin.system.entity.dto.DictaDto2;
import taller1.grupo.vueadmin.system.entity.dto.QueryDictaDto;
import taller1.grupo.vueadmin.system.service.DictaService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sys")
public class DictaController extends ResultUtil {
    private final DictaService dictaService;

    @Log("Consultar lista de Asignaciones Materia-Profesor")
    @GetMapping("/dicta/table")
    public ResponseEntity<Object> queryDictaTable(QueryDictaDto queryDto) {
        try {
            return success(true, dictaService.queryDictaTable(queryDto));
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Adicionar Asignación Materia-Profesor")
    @PostMapping("/dicta/add")
    public ResponseEntity<Object> addDicta(@RequestBody DictaDto2 dictaDto) {
        try {
            dictaService.addDicta(dictaDto);
            return success(true, "Asignación adicionada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Modificar Asignación Materia-Profesor")
    @PutMapping("/dicta/edit")
    public ResponseEntity<Object> editDicta(@RequestBody Map<String, DictaDto2> body) {
        try {
            DictaDto2 oldDicta = body.get("oldDicta");
            DictaDto2 newDicta = body.get("newDicta");
            dictaService.editDicta(oldDicta, newDicta);
            return success(true, "Asignación modificada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }

    @Log("Eliminar Asignación Materia-Profesor")
    @DeleteMapping("/dicta/delete/{codpar}/{codp}/{codmat}/{gestion}")
    public ResponseEntity<Object> deleteDicta(
            @PathVariable Integer codpar,
            @PathVariable Integer codp,
            @PathVariable String codmat,
            @PathVariable Integer gestion) {
        try {
            dictaService.deleteDicta(codpar, codp, codmat, gestion);
            return success(true, "Asignación eliminada exitosamente");
        } catch (BadRequestException e) {
            return fail(false, e.getMsg());
        }
    }
}
